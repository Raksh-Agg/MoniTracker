package com.monitracker.app.ui.transactions;

import androidx.lifecycle.SavedStateHandle;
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
public final class TransactionDetailViewModel_Factory implements Factory<TransactionDetailViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<PaymentRepository> paymentRepositoryProvider;

  private final Provider<CategoryDao> categoryDaoProvider;

  public TransactionDetailViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<PaymentRepository> paymentRepositoryProvider,
      Provider<CategoryDao> categoryDaoProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.paymentRepositoryProvider = paymentRepositoryProvider;
    this.categoryDaoProvider = categoryDaoProvider;
  }

  @Override
  public TransactionDetailViewModel get() {
    return newInstance(savedStateHandleProvider.get(), paymentRepositoryProvider.get(), categoryDaoProvider.get());
  }

  public static TransactionDetailViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<PaymentRepository> paymentRepositoryProvider,
      Provider<CategoryDao> categoryDaoProvider) {
    return new TransactionDetailViewModel_Factory(savedStateHandleProvider, paymentRepositoryProvider, categoryDaoProvider);
  }

  public static TransactionDetailViewModel newInstance(SavedStateHandle savedStateHandle,
      PaymentRepository paymentRepository, CategoryDao categoryDao) {
    return new TransactionDetailViewModel(savedStateHandle, paymentRepository, categoryDao);
  }
}
