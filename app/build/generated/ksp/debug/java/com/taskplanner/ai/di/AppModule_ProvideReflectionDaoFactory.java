package com.taskplanner.ai.di;

import com.taskplanner.ai.data.local.AppDatabase;
import com.taskplanner.ai.data.local.ReflectionDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
    "cast"
})
public final class AppModule_ProvideReflectionDaoFactory implements Factory<ReflectionDao> {
  private final Provider<AppDatabase> dbProvider;

  public AppModule_ProvideReflectionDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public ReflectionDao get() {
    return provideReflectionDao(dbProvider.get());
  }

  public static AppModule_ProvideReflectionDaoFactory create(Provider<AppDatabase> dbProvider) {
    return new AppModule_ProvideReflectionDaoFactory(dbProvider);
  }

  public static ReflectionDao provideReflectionDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideReflectionDao(db));
  }
}
