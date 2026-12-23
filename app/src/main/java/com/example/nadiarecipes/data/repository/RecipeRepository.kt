package com.example.nadiarecipes.data.repository

import com.example.nadiarecipes.data.db.RecipeDao
import com.example.nadiarecipes.data.db.RecipeDatabase
import com.example.nadiarecipes.data.model.Recipe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class RecipeRepository private constructor(
    private val dao: RecipeDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    companion object {
        @Volatile private var INSTANCE: RecipeRepository? = null

        fun getInstance(database: RecipeDatabase, ioDispatcher: CoroutineDispatcher = Dispatchers.IO): RecipeRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = RecipeRepository(database.recipeDao(), ioDispatcher)
                INSTANCE = instance
                instance
            }
        }
    }

    suspend fun insertRecipe(recipe: Recipe) = withContext(ioDispatcher) {
        dao.insert(recipe)
    }

    suspend fun updateRecipe(recipe: Recipe) = withContext(ioDispatcher) {
        dao.update(recipe)
    }

    suspend fun deleteRecipe(recipe: Recipe) = withContext(ioDispatcher) {
        dao.delete(recipe)
    }

    suspend fun deleteRecipeById(id: String) = withContext(ioDispatcher) {
        dao.deleteById(id)
    }

    suspend fun deleteAllRecipes() = withContext(ioDispatcher) {
        dao.deleteAll()
    }

    suspend fun migrateFamilyCode(oldCode: String, newCode: String) = withContext(ioDispatcher) {
        dao.migrateFamilyCode(oldCode, newCode)
    }

    fun getAllRecipes(familyCode: String): Flow<List<Recipe>> = dao.getAllRecipes(familyCode)

    fun getFavoriteRecipes(familyCode: String): Flow<List<Recipe>> = dao.getFavoriteRecipes(familyCode)

    suspend fun getRecipeById(id: String) = withContext(ioDispatcher) {
        dao.getRecipeById(id)
    }

    fun searchRecipes(familyCode: String, query: String): Flow<List<Recipe>> = dao.searchRecipes(familyCode, query)
}