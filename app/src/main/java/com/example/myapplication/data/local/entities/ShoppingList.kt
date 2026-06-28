package com.example.myapplication.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a shopping list in the Room database.
 *
 * @property id The unique identifier for the list.
 * @property name The name/title of the shopping list.
 * @property note Optional short note for the list.
 * @property createdAt The timestamp when the list was created.
 */
@Entity(tableName = "shopping_lists")
data class ShoppingList(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
