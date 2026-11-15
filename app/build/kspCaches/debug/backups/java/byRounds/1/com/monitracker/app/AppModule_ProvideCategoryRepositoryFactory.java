package com.monitracker.app;

import com.monitracker.app.data.local.db.MerchantCategoryDao;
import com.monitracker.app.data.repository.CategoryRepository;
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
public final class AppModule_ProvideCategoryRepositoryFactory implements Factory<CategoryRepository> {
  private final Provider<MerchantCategoryDao> merchantCategoryDaoProvider;

  public AppModule_ProvideCategoryRepositoryFactory(
      Provider<MerchantCategoryDao> merchantCategoryDaoProvider) {
    this.merchantCategoryDaoProvider = merchantCategoryDaoProvider;
  }

  @Override
  public CategoryRepository get() {
    return provideCategoryRepository(merchantCategoryDaoProvider.get());
  }

  public static AppModule_ProvideCategoryRepositoryFactory create(
      Provider<MerchantCategoryDao> merchantCategoryDaoProvider) {
    return new AppModule_ProvideCategoryRepositoryFactory(merchantCategoryDaoProvider);
  }

  public static CategoryRepository provideCategoryRepository(
      MerchantCategoryDao merchantCategoryDao) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideCategoryRepository(merchantCategoryDao));
  }
}
