package org.delcom.pam_proyek1_ifs23043.module

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.delcom.pam_proyek1_ifs23043.network.recipes.service.IRecipeAppContainer
import org.delcom.pam_proyek1_ifs23043.network.recipes.service.IRecipeRepository
import org.delcom.pam_proyek1_ifs23043.network.recipes.service.RecipeAppContainer

@Module
@InstallIn(SingletonComponent::class)
object RecipeModule {
    @Provides
    fun provideRecipeContainer(): IRecipeAppContainer {
        return RecipeAppContainer()
    }

    @Provides
    fun provideRecipeRepository(container: IRecipeAppContainer): IRecipeRepository {
        return container.repository
    }
}
