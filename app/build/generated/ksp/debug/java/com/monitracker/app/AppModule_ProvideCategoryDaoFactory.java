package com.monitracker.app;

import com.monitracker.app.data.local.db.CategoryDao;
import com.monitracker.app.data.local.db.MoniTrackerDatabase;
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
public final class AppModule_ProvideCategoryDaoFactory implements Factory<CategoryDao> {
  private final Provider<MoniTrackerDatabase> databaseProvider;

  public AppModule_ProvideCategoryDaoFactory(Provider<MoniTrackerDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public CategoryDao get() {
    return provideCategoryDao(databaseProvider.get());
  }

  public static AppModule_ProvideCategoryDaoFactory create(
      Provider<MoniTrackerDatabase> databaseProvider) {
    return new AppModule_ProvideCategoryDaoFactory(databaseProvider);
  }

  public static CategoryDao provideCategoryDao(MoniTrackerDatabase database) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideCategoryDao(database));
  }
}
