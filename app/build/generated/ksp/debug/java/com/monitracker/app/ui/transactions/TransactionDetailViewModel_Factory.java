package com.monitracker.app.ui.transactions;

import androidx.lifecycle.SavedStateHandle;
import com.monitracker.app.data.local.db.CategoryDao;
import com.monitracker.app.data.repository.PaymentRepository;
import com.monitracker.app.domain.usecase.AutoCategorizeUseCase;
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

  private final Provider<AutoCategorizeUseCase> autoCategorizeUseCaseProvider;

  public TransactionDetailViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<PaymentRepository> paymentRepositoryProvider,
      Provider<CategoryDao> categoryDaoProvider,
      Provider<AutoCategorizeUseCase> autoCategorizeUseCaseProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.paymentRepositoryProvider = paymentRepositoryProvider;
    this.categoryDaoProvider = categoryDaoProvider;
    this.autoCategorizeUseCaseProvider = autoCategorizeUseCaseProvider;
  }

  @Override
  public TransactionDetailViewModel get() {
    return newInstance(savedStateHandleProvider.get(), paymentRepositoryProvider.get(), categoryDaoProvider.get(), autoCategorizeUseCaseProvider.get());
  }

  public static TransactionDetailViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<PaymentRepository> paymentRepositoryProvider,
      Provider<CategoryDao> categoryDaoProvider,
      Provider<AutoCategorizeUseCase> autoCategorizeUseCaseProvider) {
    return new TransactionDetailViewModel_Factory(savedStateHandleProvider, paymentRepositoryProvider, categoryDaoProvider, autoCategorizeUseCaseProvider);
  }

  public static TransactionDetailViewModel newInstance(SavedStateHandle savedStateHandle,
      PaymentRepository paymentRepository, CategoryDao categoryDao,
      AutoCategorizeUseCase autoCategorizeUseCase) {
    return new TransactionDetailViewModel(savedStateHandle, paymentRepository, categoryDao, autoCategorizeUseCase);
  }
}
