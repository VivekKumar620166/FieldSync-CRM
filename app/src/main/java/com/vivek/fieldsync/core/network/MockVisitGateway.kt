package com.vivek.fieldsync.core.network

import com.vivek.fieldsync.core.sync.VisitUploadGateway
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.http.Body
import retrofit2.http.POST
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class VisitUploadRequest(
    val id: String,
    val clientName: String,
    val summary: String,
    val payloadHashSha256: String,
)

@Serializable
data class VisitUploadResponse(
    val status: String,
)

interface VisitApiService {
    @POST("visits/sync")
    suspend fun uploadVisit(@Body body: VisitUploadRequest): VisitUploadResponse
}

@Singleton
class MockApiInterceptor @Inject constructor() : Interceptor {

    private val _simulateOutage = MutableStateFlow(false)
    val simulateOutage: StateFlow<Boolean> = _simulateOutage.asStateFlow()

    fun setSimulateOutage(enabled: Boolean) {
        _simulateOutage.value = enabled
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val failing = _simulateOutage.value
        val code = if (failing) 503 else 200
        val bodyJson = if (failing) """{"status":"unavailable"}""" else """{"status":"synced"}"""
        return Response.Builder()
            .code(code)
            .message(if (failing) "Service Unavailable" else "OK")
            .protocol(Protocol.HTTP_1_1)
            .request(chain.request())
            .body(bodyJson.toResponseBody("application/json".toMediaType()))
            .build()
    }
}

@Singleton
class RetrofitVisitUploadGateway @Inject constructor(
    private val apiService: VisitApiService,
) : VisitUploadGateway {

    override suspend fun uploadVisit(
        id: String,
        clientName: String,
        summary: String,
        payloadHashSha256: String,
    ): Boolean = runCatching {
        val resp = apiService.uploadVisit(VisitUploadRequest(id, clientName, summary, payloadHashSha256))
        resp.status == "synced"
    }.getOrDefault(false)
}
