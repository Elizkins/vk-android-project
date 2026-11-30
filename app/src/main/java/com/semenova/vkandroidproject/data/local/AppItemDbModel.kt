package com.semenova.vkandroidproject.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.semenova.vkandroidproject.domain.AppCategory

@Entity(tableName = "apps")
@TypeConverters(AppConverters::class)
data class AppItemDbModel(
        @PrimaryKey
        val id: String,
        val name: String,
        val developer: String,
        val category: AppCategory,
        val ageRating: Int,
        val size: Float,
        val iconUrl: String,
        val screenshotUrlList: List<String> = emptyList(),
        val description: String,
        val isInWishlist: Boolean
)