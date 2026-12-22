package com.example.nadiarecipes.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.nadiarecipes.data.db.converters.Converters
import kotlinx.serialization.Serializable
import java.util.*

@Serializable
@Entity(tableName = "recipes")
@TypeConverters(Converters::class)
data class Recipe(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val ingredients: List<Ingredient>,
    val steps: List<Step>,
    val transcript: String = "",
    val notes: String = "",
    val audioFilePath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val familyCode: String = "NADIA-123",
    val createdByRole: String = "mom",
    val isRecipe: Boolean = true,
    val reason: String? = null
)

@Serializable
data class Ingredient(
    val name: String,
    val amount: String = "غير محدد",
    val unit: String = "غير محدد",
    val grams: Int? = null
)

@Serializable
data class Step(
    val order: Int,
    val description: String
)