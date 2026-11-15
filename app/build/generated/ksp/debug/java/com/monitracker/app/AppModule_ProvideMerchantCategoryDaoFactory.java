package com.monitracker.app;

import com.monitracker.app.data.local.db.MerchantCategoryDao;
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
public final class AppModule_ProvideMerchantCategoryDaoFactory implements Factory<MerchantCategoryDao> {
  private final Provider<MoniTrackerDatabase> databaseProvider;

  public AppModule_ProvideMerchantCategoryDaoFactory(
      Provider<MoniTrackerDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public MerchantCategoryDao get() {
    return provideMerchantCategoryDao(databaseProvider.get());
  }

  public static AppModule_ProvideMerchantCategoryDaoFactory create(
      Provider<MoniTrackerDatabase> databaseProvider) {
    return new AppModule_ProvideMerchantCategoryDaoFactory(databaseProvider);
  }

  public static MerchantCategoryDao provideMerchantCategoryDao(MoniTrackerDatabase database) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideMerchantCategoryDao(database));
  }
}
