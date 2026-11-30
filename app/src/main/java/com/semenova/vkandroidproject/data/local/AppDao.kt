package com.semenova.vkandroidproject.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao{
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(items: List<AppItemDbModel>)
    
    @Query("SELECT * FROM apps WHERE id = :id")
    fun observeById(id: String): Flow<AppItemDbModel?>
    
    @Query("UPDATE apps SET isInWishlist = :value WHERE id = :id")
    suspend fun setWishlist(id: String, value: Boolean)
    
    @Query("SELECT * FROM apps")
    fun getAll(): Flow<List<AppItemDbModel>>
    
    @Query("SELECT COUNT(*) FROM apps")
    suspend fun count(): Int
    
    @Query("SELECT * FROM apps WHERE id = :id")
    suspend fun getById(id: String): AppItemDbModel?
}
