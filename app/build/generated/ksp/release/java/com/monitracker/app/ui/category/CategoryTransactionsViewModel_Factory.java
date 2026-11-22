package com.monitracker.app.ui.category;

import androidx.lifecycle.SavedStateHandle;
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
public final class CategoryTransactionsViewModel_Factory implements Factory<CategoryTransactionsViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<PaymentRepository> paymentRepositoryProvider;

  private final Provider<AppPreferences> appPreferencesProvider;

  public CategoryTransactionsViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<PaymentRepository> paymentRepositoryProvider,
      Provider<AppPreferences> appPreferencesProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.paymentRepositoryProvider = paymentRepositoryProvider;
    this.appPreferencesProvider = appPreferencesProvider;
  }

  @Override
  public CategoryTransactionsViewModel get() {
    return newInstance(savedStateHandleProvider.get(), paymentRepositoryProvider.get(), appPreferencesProvider.get());
  }

  public static CategoryTransactionsViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<PaymentRepository> paymentRepositoryProvider,
      Provider<AppPreferences> appPreferencesProvider) {
    return new CategoryTransactionsViewModel_Factory(savedStateHandleProvider, paymentRepositoryProvider, appPreferencesProvider);
  }

  public static CategoryTransactionsViewModel newInstance(SavedStateHandle savedStateHandle,
      PaymentRepository paymentRepository, AppPreferences appPreferences) {
    return new CategoryTransactionsViewModel(savedStateHandle, paymentRepository, appPreferences);
  }
}
