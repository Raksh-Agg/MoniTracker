package com.monitracker.app.ui.settings;

import android.content.Context;
import com.monitracker.app.data.AppPreferences;
import com.monitracker.app.data.local.db.CategoryDao;
import com.monitracker.app.data.repository.CategoryRepository;
import com.monitracker.app.data.repository.PaymentRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<PaymentRepository> paymentRepositoryProvider;

  private final Provider<CategoryDao> categoryDaoProvider;

  private final Provider<CategoryRepository> merchantCategoryRepositoryProvider;

  private final Provider<AppPreferences> appPreferencesProvider;

  private final Provider<Context> appContextProvider;

  public SettingsViewModel_Factory(Provider<PaymentRepository> paymentRepositoryProvider,
      Provider<CategoryDao> categoryDaoProvider,
      Provider<CategoryRepository> merchantCategoryRepositoryProvider,
      Provider<AppPreferences> appPreferencesProvider, Provider<Context> appContextProvider) {
    this.paymentRepositoryProvider = paymentRepositoryProvider;
    this.categoryDaoProvider = categoryDaoProvider;
    this.merchantCategoryRepositoryProvider = merchantCategoryRepositoryProvider;
    this.appPreferencesProvider = appPreferencesProvider;
    this.appContextProvider = appContextProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(paymentRepositoryProvider.get(), categoryDaoProvider.get(), merchantCategoryRepositoryProvider.get(), appPreferencesProvider.get(), appContextProvider.get());
  }

  public static SettingsViewModel_Factory create(
      Provider<PaymentRepository> paymentRepositoryProvider,
      Provider<CategoryDao> categoryDaoProvider,
      Provider<CategoryRepository> merchantCategoryRepositoryProvider,
      Provider<AppPreferences> appPreferencesProvider, Provider<Context> appContextProvider) {
    return new SettingsViewModel_Factory(paymentRepositoryProvider, categoryDaoProvider, merchantCategoryRepositoryProvider, appPreferencesProvider, appContextProvider);
  }

  public static SettingsViewModel newInstance(PaymentRepository paymentRepository,
      CategoryDao categoryDao, CategoryRepository merchantCategoryRepository,
      AppPreferences appPreferences, Context appContext) {
    return new SettingsViewModel(paymentRepository, categoryDao, merchantCategoryRepository, appPreferences, appContext);
  }
}
