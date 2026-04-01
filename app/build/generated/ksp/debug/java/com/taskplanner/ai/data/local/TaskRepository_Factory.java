package com.taskplanner.ai.data.local;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
    "cast"
})
public final class TaskRepository_Factory implements Factory<TaskRepository> {
  private final Provider<AppDatabase> dbProvider;

  public TaskRepository_Factory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public TaskRepository get() {
    return newInstance(dbProvider.get());
  }

  public static TaskRepository_Factory create(Provider<AppDatabase> dbProvider) {
    return new TaskRepository_Factory(dbProvider);
  }

  public static TaskRepository newInstance(AppDatabase db) {
    return new TaskRepository(db);
  }
}
