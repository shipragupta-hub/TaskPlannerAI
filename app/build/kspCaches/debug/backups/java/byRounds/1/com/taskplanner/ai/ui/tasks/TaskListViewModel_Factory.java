package com.taskplanner.ai.ui.tasks;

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
public final class TaskListViewModel_Factory implements Factory<TaskListViewModel> {
  private final Provider<TaskRepository> repoProvider;

  public TaskListViewModel_Factory(Provider<TaskRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public TaskListViewModel get() {
    return newInstance(repoProvider.get());
  }

  public static TaskListViewModel_Factory create(Provider<TaskRepository> repoProvider) {
    return new TaskListViewModel_Factory(repoProvider);
  }

  public static TaskListViewModel newInstance(TaskRepository repo) {
    return new TaskListViewModel(repo);
  }
}
