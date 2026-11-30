package com.semenova.vkandroidproject.data.local

import androidx.room.TypeConverter
import com.semenova.vkandroidproject.data.remote.AppCategoryDto
import kotlinx.serialization.json.Json

class AppConverters {
    
    @TypeConverter
    fun fromList(list: List<String>): String = Json.encodeToString(list)
    
    @TypeConverter
    fun toList(value: String): List<String> = Json.decodeFromString(value)
    
    @TypeConverter
    fun fromCategory(c: AppCategoryDto): String = c.name
    
    @TypeConverter
    fun toCategory(value: String): AppCategoryDto = AppCategoryDto.valueOf(value)
}