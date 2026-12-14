package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Query("SELECT * FROM food_items ORDER BY expiry ASC, added DESC")
    fun observeAll(): Flow<List<FoodItem>>

    @Query("SELECT * FROM food_items ORDER BY expiry ASC, added DESC")
    suspend fun getAllSnapshot(): List<FoodItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FoodItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<FoodItem>)

    @Update
    suspend fun update(item: FoodItem)

    @Query("UPDATE food_items SET used = :used WHERE id = :id")
    suspend fun setUsed(id: String, used: Boolean)

    @Query("DELETE FROM food_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM food_items")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(items: List<FoodItem>) {
        deleteAll()
        if (items.isNotEmpty()) {
            insertAll(items)
        }
    }
}
