package com.taskplanner.ai.ui.insights;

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
public final class InsightsViewModel_Factory implements Factory<InsightsViewModel> {
  private final Provider<TaskRepository> repoProvider;

  public InsightsViewModel_Factory(Provider<TaskRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public InsightsViewModel get() {
    return newInstance(repoProvider.get());
  }

  public static InsightsViewModel_Factory create(Provider<TaskRepository> repoProvider) {
    return new InsightsViewModel_Factory(repoProvider);
  }

  public static InsightsViewModel newInstance(TaskRepository repo) {
    return new InsightsViewModel(repo);
  }
}
