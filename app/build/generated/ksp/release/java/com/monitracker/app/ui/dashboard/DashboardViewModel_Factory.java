package com.monitracker.app.ui.dashboard;

import com.monitracker.app.data.AppPreferences;
import com.monitracker.app.data.repository.PaymentRepository;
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
    "KotlinInternalInJava"
})
public final class DashboardViewModel_Factory implements Factory<DashboardViewModel> {
  private final Provider<PaymentRepository> paymentRepositoryProvider;

  private final Provider<AppPreferences> appPreferencesProvider;

  public DashboardViewModel_Factory(Provider<PaymentRepository> paymentRepositoryProvider,
      Provider<AppPreferences> appPreferencesProvider) {
    this.paymentRepositoryProvider = paymentRepositoryProvider;
    this.appPreferencesProvider = appPreferencesProvider;
  }

  @Override
  public DashboardViewModel get() {
    return newInstance(paymentRepositoryProvider.get(), appPreferencesProvider.get());
  }

  public static DashboardViewModel_Factory create(
      Provider<PaymentRepository> paymentRepositoryProvider,
      Provider<AppPreferences> appPreferencesProvider) {
    return new DashboardViewModel_Factory(paymentRepositoryProvider, appPreferencesProvider);
  }

  public static DashboardViewModel newInstance(PaymentRepository paymentRepository,
      AppPreferences appPreferences) {
    return new DashboardViewModel(paymentRepository, appPreferences);
  }
}
