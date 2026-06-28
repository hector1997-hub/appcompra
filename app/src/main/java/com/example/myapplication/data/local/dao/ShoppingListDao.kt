package com.example.myapplication.data.local.dao

import androidx.room.*
import com.example.myapplication.data.local.entities.ShoppingList
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for ShoppingList entities.
 * Provides methods for CRUD operations using Flow for real-time updates.
 */
@Dao
interface ShoppingListDao {

    @Query("SELECT * FROM shopping_lists ORDER BY createdAt DESC")
    fun getAllListsByDate(): Flow<List<ShoppingList>>

    @Query("SELECT * FROM shopping_lists ORDER BY name COLLATE NOCASE ASC")
    fun getAllListsByName(): Flow<List<ShoppingList>>

    @Query("SELECT * FROM shopping_lists WHERE name LIKE :query ORDER BY createdAt DESC")
    fun searchListsByDate(query: String): Flow<List<ShoppingList>>

    @Query("SELECT * FROM shopping_lists WHERE name LIKE :query ORDER BY name COLLATE NOCASE ASC")
    fun searchListsByName(query: String): Flow<List<ShoppingList>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(shoppingList: ShoppingList)

    @Update
    suspend fun updateList(shoppingList: ShoppingList)

    @Delete
    suspend fun deleteList(shoppingList: ShoppingList)

    @Query("SELECT * FROM shopping_lists WHERE id = :id")
    suspend fun getListById(id: Int): ShoppingList?
}
