package com.example.nadiarecipes.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.example.nadiarecipes.data.model.Recipe
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recipe: Recipe)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(recipes: List<Recipe>)

    @Update
    suspend fun update(recipe: Recipe)

    @Delete
    suspend fun delete(recipe: Recipe)

    @Query("DELETE FROM recipes WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM recipes")
    suspend fun deleteAll()

    @Query("UPDATE recipes SET familyCode = :newCode WHERE familyCode = :oldCode")
    suspend fun migrateFamilyCode(oldCode: String, newCode: String)

    @Query("SELECT * FROM recipes WHERE familyCode = :familyCode ORDER BY createdAt DESC")
    fun getAllRecipes(familyCode: String): Flow<List<Recipe>>

    @Query("SELECT * FROM recipes WHERE familyCode = :familyCode AND isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavoriteRecipes(familyCode: String): Flow<List<Recipe>>

    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getRecipeById(id: String): Recipe?

    @Query("SELECT * FROM recipes WHERE familyCode = :familyCode AND title LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchRecipes(familyCode: String, query: String): Flow<List<Recipe>>
}