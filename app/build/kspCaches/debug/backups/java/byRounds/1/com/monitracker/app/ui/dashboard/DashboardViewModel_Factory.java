package com.monitracker.app.ui.dashboard;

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

  public DashboardViewModel_Factory(Provider<PaymentRepository> paymentRepositoryProvider) {
    this.paymentRepositoryProvider = paymentRepositoryProvider;
  }

  @Override
  public DashboardViewModel get() {
    return newInstance(paymentRepositoryProvider.get());
  }

  public static DashboardViewModel_Factory create(
      Provider<PaymentRepository> paymentRepositoryProvider) {
    return new DashboardViewModel_Factory(paymentRepositoryProvider);
  }

  public static DashboardViewModel newInstance(PaymentRepository paymentRepository) {
    return new DashboardViewModel(paymentRepository);
  }
}
