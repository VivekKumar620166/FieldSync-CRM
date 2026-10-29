package com.vivek.fieldsync.di

import android.content.Context
import androidx.room.Room
import androidx.work.WorkManager
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.vivek.fieldsync.BuildConfig
import com.vivek.fieldsync.core.network.MockApiInterceptor
import com.vivek.fieldsync.core.network.RetrofitVisitUploadGateway
import com.vivek.fieldsync.core.network.VisitApiService
import com.vivek.fieldsync.core.sync.VisitUploadGateway
import com.vivek.fieldsync.core.sync.local.FieldSyncDatabase
import com.vivek.fieldsync.core.sync.local.VisitOutboxDao
import com.vivek.fieldsync.features.sync_health.data.datasource.RoomSyncHealthLocalDataSource
import com.vivek.fieldsync.features.sync_health.data.datasource.SyncHealthLocalDataSource
import com.vivek.fieldsync.features.sync_health.data.repository.SyncHealthRepositoryImpl
import com.vivek.fieldsync.features.sync_health.domain.repository.SyncHealthRepository
import com.vivek.fieldsync.features.visits.data.datasource.RoomVisitLocalDataSource
import com.vivek.fieldsync.features.visits.data.datasource.VisitLocalDataSource
import com.vivek.fieldsync.features.visits.data.datasource.VisitRemoteDataSource
import com.vivek.fieldsync.features.visits.data.datasource.WorkManagerVisitRemoteDataSource
import com.vivek.fieldsync.features.visits.data.repository.VisitRepositoryImpl
import com.vivek.fieldsync.features.visits.domain.repository.VisitRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FieldSyncBindingsModule {

    @Binds
    @Singleton
    abstract fun bindVisitLocalDataSource(impl: RoomVisitLocalDataSource): VisitLocalDataSource

    @Binds
    @Singleton
    abstract fun bindVisitRemoteDataSource(impl: WorkManagerVisitRemoteDataSource): VisitRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindVisitRepository(impl: VisitRepositoryImpl): VisitRepository

    @Binds
    @Singleton
    abstract fun bindUploadGateway(impl: RetrofitVisitUploadGateway): VisitUploadGateway

    @Binds
    @Singleton
    abstract fun bindSyncHealthLocalDataSource(impl: RoomSyncHealthLocalDataSource): SyncHealthLocalDataSource

    @Binds
    @Singleton
    abstract fun bindSyncHealthRepository(impl: SyncHealthRepositoryImpl): SyncHealthRepository
}

@Module
@InstallIn(SingletonComponent::class)
object FieldSyncProvidersModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FieldSyncDatabase =
        Room.databaseBuilder(context, FieldSyncDatabase::class.java, "fieldsync_outbox.db").build()

    @Provides
    fun provideOutboxDao(db: FieldSyncDatabase): VisitOutboxDao = db.outboxDao()

    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager =
        WorkManager.getInstance(context)

    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context,
        mockInterceptor: MockApiInterceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(ChuckerInterceptor.Builder(context).build())
        .addInterceptor(mockInterceptor)
        .build()

    @Provides
    @Singleton
    fun provideVisitApi(client: OkHttpClient, json: Json): VisitApiService =
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(VisitApiService::class.java)
}
