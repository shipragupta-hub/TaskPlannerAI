package com.taskplanner.ai.ui.onboarding;

import com.taskplanner.ai.data.ai.GeminiRepository;
import com.taskplanner.ai.data.calendar.CalendarRepository;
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
public final class OnboardingViewModel_Factory implements Factory<OnboardingViewModel> {
  private final Provider<GeminiRepository> geminiRepositoryProvider;

  private final Provider<TaskRepository> taskRepositoryProvider;

  private final Provider<CalendarRepository> calendarRepositoryProvider;

  public OnboardingViewModel_Factory(Provider<GeminiRepository> geminiRepositoryProvider,
      Provider<TaskRepository> taskRepositoryProvider,
      Provider<CalendarRepository> calendarRepositoryProvider) {
    this.geminiRepositoryProvider = geminiRepositoryProvider;
    this.taskRepositoryProvider = taskRepositoryProvider;
    this.calendarRepositoryProvider = calendarRepositoryProvider;
  }

  @Override
  public OnboardingViewModel get() {
    return newInstance(geminiRepositoryProvider.get(), taskRepositoryProvider.get(), calendarRepositoryProvider.get());
  }

  public static OnboardingViewModel_Factory create(
      Provider<GeminiRepository> geminiRepositoryProvider,
      Provider<TaskRepository> taskRepositoryProvider,
      Provider<CalendarRepository> calendarRepositoryProvider) {
    return new OnboardingViewModel_Factory(geminiRepositoryProvider, taskRepositoryProvider, calendarRepositoryProvider);
  }

  public static OnboardingViewModel newInstance(GeminiRepository geminiRepository,
      TaskRepository taskRepository, CalendarRepository calendarRepository) {
    return new OnboardingViewModel(geminiRepository, taskRepository, calendarRepository);
  }
}
