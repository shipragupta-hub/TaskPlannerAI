package com.taskplanner.ai.ui.reflection;

import com.taskplanner.ai.data.local.TaskRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class ReflectionViewModel_Factory implements Factory<ReflectionViewModel> {
  private final Provider<TaskRepository> repoProvider;

  public ReflectionViewModel_Factory(Provider<TaskRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public ReflectionViewModel get() {
    return newInstance(repoProvider.get());
  }

  public static ReflectionViewModel_Factory create(Provider<TaskRepository> repoProvider) {
    return new ReflectionViewModel_Factory(repoProvider);
  }

  public static ReflectionViewModel newInstance(TaskRepository repo) {
    return new ReflectionViewModel(repo);
  }
}
