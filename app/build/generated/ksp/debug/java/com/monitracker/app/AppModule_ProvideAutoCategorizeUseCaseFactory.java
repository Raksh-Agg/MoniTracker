package com.monitracker.app;

import com.monitracker.app.data.local.db.MerchantCategoryDao;
import com.monitracker.app.domain.usecase.AutoCategorizeUseCase;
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
public final class AppModule_ProvideAutoCategorizeUseCaseFactory implements Factory<AutoCategorizeUseCase> {
  private final Provider<MerchantCategoryDao> merchantCategoryDaoProvider;

  public AppModule_ProvideAutoCategorizeUseCaseFactory(
      Provider<MerchantCategoryDao> merchantCategoryDaoProvider) {
    this.merchantCategoryDaoProvider = merchantCategoryDaoProvider;
  }

  @Override
  public AutoCategorizeUseCase get() {
    return provideAutoCategorizeUseCase(merchantCategoryDaoProvider.get());
  }

  public static AppModule_ProvideAutoCategorizeUseCaseFactory create(
      Provider<MerchantCategoryDao> merchantCategoryDaoProvider) {
    return new AppModule_ProvideAutoCategorizeUseCaseFactory(merchantCategoryDaoProvider);
  }

  public static AutoCategorizeUseCase provideAutoCategorizeUseCase(
      MerchantCategoryDao merchantCategoryDao) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideAutoCategorizeUseCase(merchantCategoryDao));
  }
}
