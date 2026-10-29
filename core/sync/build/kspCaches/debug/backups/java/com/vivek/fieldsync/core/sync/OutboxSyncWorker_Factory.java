package com.vivek.fieldsync.core.sync;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.vivek.fieldsync.core.sync.local.VisitOutboxDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class OutboxSyncWorker_Factory {
  private final Provider<VisitOutboxDao> outboxDaoProvider;

  private final Provider<VisitUploadGateway> uploadGatewayProvider;

  private OutboxSyncWorker_Factory(Provider<VisitOutboxDao> outboxDaoProvider,
      Provider<VisitUploadGateway> uploadGatewayProvider) {
    this.outboxDaoProvider = outboxDaoProvider;
    this.uploadGatewayProvider = uploadGatewayProvider;
  }

  public OutboxSyncWorker get(Context appContext, WorkerParameters params) {
    return newInstance(appContext, params, outboxDaoProvider.get(), uploadGatewayProvider.get());
  }

  public static OutboxSyncWorker_Factory create(Provider<VisitOutboxDao> outboxDaoProvider,
      Provider<VisitUploadGateway> uploadGatewayProvider) {
    return new OutboxSyncWorker_Factory(outboxDaoProvider, uploadGatewayProvider);
  }

  public static OutboxSyncWorker newInstance(Context appContext, WorkerParameters params,
      VisitOutboxDao outboxDao, VisitUploadGateway uploadGateway) {
    return new OutboxSyncWorker(appContext, params, outboxDao, uploadGateway);
  }
}
