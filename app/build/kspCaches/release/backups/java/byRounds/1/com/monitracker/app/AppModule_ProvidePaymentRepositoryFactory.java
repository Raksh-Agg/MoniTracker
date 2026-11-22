package com.monitracker.app;

import com.monitracker.app.data.local.db.PaymentDao;
import com.monitracker.app.data.repository.PaymentRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
    "KotlinInternalInJava"
})
public final class AppModule_ProvidePaymentRepositoryFactory implements Factory<PaymentRepository> {
  private final Provider<PaymentDao> paymentDaoProvider;

  public AppModule_ProvidePaymentRepositoryFactory(Provider<PaymentDao> paymentDaoProvider) {
    this.paymentDaoProvider = paymentDaoProvider;
  }

  @Override
  public PaymentRepository get() {
    return providePaymentRepository(paymentDaoProvider.get());
  }

  public static AppModule_ProvidePaymentRepositoryFactory create(
      Provider<PaymentDao> paymentDaoProvider) {
    return new AppModule_ProvidePaymentRepositoryFactory(paymentDaoProvider);
  }

  public static PaymentRepository providePaymentRepository(PaymentDao paymentDao) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.providePaymentRepository(paymentDao));
  }
}
