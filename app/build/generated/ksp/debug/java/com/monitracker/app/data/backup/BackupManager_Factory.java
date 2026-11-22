package com.monitracker.app.data.backup;

import android.content.Context;
import com.monitracker.app.data.AppPreferences;
import com.monitracker.app.data.local.db.MoniTrackerDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class BackupManager_Factory implements Factory<BackupManager> {
  private final Provider<Context> contextProvider;

  private final Provider<MoniTrackerDatabase> databaseProvider;

  private final Provider<AppPreferences> appPreferencesProvider;

  public BackupManager_Factory(Provider<Context> contextProvider,
      Provider<MoniTrackerDatabase> databaseProvider,
      Provider<AppPreferences> appPreferencesProvider) {
    this.contextProvider = contextProvider;
    this.databaseProvider = databaseProvider;
    this.appPreferencesProvider = appPreferencesProvider;
  }

  @Override
  public BackupManager get() {
    return newInstance(contextProvider.get(), databaseProvider.get(), appPreferencesProvider.get());
  }

  public static BackupManager_Factory create(Provider<Context> contextProvider,
      Provider<MoniTrackerDatabase> databaseProvider,
      Provider<AppPreferences> appPreferencesProvider) {
    return new BackupManager_Factory(contextProvider, databaseProvider, appPreferencesProvider);
  }

  public static BackupManager newInstance(Context context, MoniTrackerDatabase database,
      AppPreferences appPreferences) {
    return new BackupManager(context, database, appPreferences);
  }
}
