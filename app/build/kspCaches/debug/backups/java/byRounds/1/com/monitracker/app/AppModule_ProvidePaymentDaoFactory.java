package com.monitracker.app;

import com.monitracker.app.data.local.db.MoniTrackerDatabase;
import com.monitracker.app.data.local.db.PaymentDao;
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
public final class AppModule_ProvidePaymentDaoFactory implements Factory<PaymentDao> {
  private final Provider<MoniTrackerDatabase> databaseProvider;

  public AppModule_ProvidePaymentDaoFactory(Provider<MoniTrackerDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public PaymentDao get() {
    return providePaymentDao(databaseProvider.get());
  }

  public static AppModule_ProvidePaymentDaoFactory create(
      Provider<MoniTrackerDatabase> databaseProvider) {
    return new AppModule_ProvidePaymentDaoFactory(databaseProvider);
  }

  public static PaymentDao providePaymentDao(MoniTrackerDatabase database) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.providePaymentDao(database));
  }
}
