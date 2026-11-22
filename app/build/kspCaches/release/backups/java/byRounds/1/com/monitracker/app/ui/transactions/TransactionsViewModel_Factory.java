package com.monitracker.app.ui.transactions;

import com.monitracker.app.data.AppPreferences;
import com.monitracker.app.data.local.db.CategoryDao;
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
public final class TransactionsViewModel_Factory implements Factory<TransactionsViewModel> {
  private final Provider<PaymentRepository> paymentRepositoryProvider;

  private final Provider<CategoryDao> categoryDaoProvider;

  private final Provider<AppPreferences> appPreferencesProvider;

  public TransactionsViewModel_Factory(Provider<PaymentRepository> paymentRepositoryProvider,
      Provider<CategoryDao> categoryDaoProvider, Provider<AppPreferences> appPreferencesProvider) {
    this.paymentRepositoryProvider = paymentRepositoryProvider;
    this.categoryDaoProvider = categoryDaoProvider;
    this.appPreferencesProvider = appPreferencesProvider;
  }

  @Override
  public TransactionsViewModel get() {
    return newInstance(paymentRepositoryProvider.get(), categoryDaoProvider.get(), appPreferencesProvider.get());
  }

  public static TransactionsViewModel_Factory create(
      Provider<PaymentRepository> paymentRepositoryProvider,
      Provider<CategoryDao> categoryDaoProvider, Provider<AppPreferences> appPreferencesProvider) {
    return new TransactionsViewModel_Factory(paymentRepositoryProvider, categoryDaoProvider, appPreferencesProvider);
  }

  public static TransactionsViewModel newInstance(PaymentRepository paymentRepository,
      CategoryDao categoryDao, AppPreferences appPreferences) {
    return new TransactionsViewModel(paymentRepository, categoryDao, appPreferences);
  }
}
