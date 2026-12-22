package com.example.nadiarecipes.data.db.converters

import androidx.room.TypeConverter
import com.example.nadiarecipes.data.model.Ingredient
import com.example.nadiarecipes.data.model.Step
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

class Converters {
    @TypeConverter
    fun fromIngredientList(value: String?): List<Ingredient> {
        return value?.let { json.decodeFromString<List<Ingredient>>(it) } ?: emptyList()
    }

    @TypeConverter
    fun toIngredientList(list: List<Ingredient>): String {
        return json.encodeToString(list)
    }

    @TypeConverter
    fun fromStepList(value: String?): List<Step> {
        return value?.let { json.decodeFromString<List<Step>>(it) } ?: emptyList()
    }

    @TypeConverter
    fun toStepList(list: List<Step>): String {
        return json.encodeToString(list)
    }
}