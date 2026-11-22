package com.monitracker.app.ui.settings;

import android.content.Context;
import com.monitracker.app.data.AppPreferences;
import com.monitracker.app.data.backup.BackupManager;
import com.monitracker.app.data.local.db.CategoryDao;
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

  private final Provider<AppPreferences> appPreferencesProvider;

  private final Provider<BackupManager> backupManagerProvider;

  private final Provider<Context> appContextProvider;

  public SettingsViewModel_Factory(Provider<PaymentRepository> paymentRepositoryProvider,
      Provider<CategoryDao> categoryDaoProvider, Provider<AppPreferences> appPreferencesProvider,
      Provider<BackupManager> backupManagerProvider, Provider<Context> appContextProvider) {
    this.paymentRepositoryProvider = paymentRepositoryProvider;
    this.categoryDaoProvider = categoryDaoProvider;
    this.appPreferencesProvider = appPreferencesProvider;
    this.backupManagerProvider = backupManagerProvider;
    this.appContextProvider = appContextProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(paymentRepositoryProvider.get(), categoryDaoProvider.get(), appPreferencesProvider.get(), backupManagerProvider.get(), appContextProvider.get());
  }

  public static SettingsViewModel_Factory create(
      Provider<PaymentRepository> paymentRepositoryProvider,
      Provider<CategoryDao> categoryDaoProvider, Provider<AppPreferences> appPreferencesProvider,
      Provider<BackupManager> backupManagerProvider, Provider<Context> appContextProvider) {
    return new SettingsViewModel_Factory(paymentRepositoryProvider, categoryDaoProvider, appPreferencesProvider, backupManagerProvider, appContextProvider);
  }

  public static SettingsViewModel newInstance(PaymentRepository paymentRepository,
      CategoryDao categoryDao, AppPreferences appPreferences, BackupManager backupManager,
      Context appContext) {
    return new SettingsViewModel(paymentRepository, categoryDao, appPreferences, backupManager, appContext);
  }
}
