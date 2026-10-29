package com.vivek.fieldsync.core.sync;

import androidx.work.WorkManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class OutboxSyncScheduler_Factory implements Factory<OutboxSyncScheduler> {
  private final Provider<WorkManager> workManagerProvider;

  private OutboxSyncScheduler_Factory(Provider<WorkManager> workManagerProvider) {
    this.workManagerProvider = workManagerProvider;
  }

  @Override
  public OutboxSyncScheduler get() {
    return newInstance(workManagerProvider.get());
  }

  public static OutboxSyncScheduler_Factory create(Provider<WorkManager> workManagerProvider) {
    return new OutboxSyncScheduler_Factory(workManagerProvider);
  }

  public static OutboxSyncScheduler newInstance(WorkManager workManager) {
    return new OutboxSyncScheduler(workManager);
  }
}
