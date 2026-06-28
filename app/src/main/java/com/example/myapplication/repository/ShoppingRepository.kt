package com.example.myapplication.repository

import com.example.myapplication.data.local.dao.ShoppingListDao
import com.example.myapplication.data.local.entities.ShoppingList
import kotlinx.coroutines.flow.Flow

/**
 * Repository class that abstracts the data source from the rest of the application.
 * It encapsulates the ShoppingListDao and provides a clean API for the ViewModel.
 */
class ShoppingRepository(
    private val shoppingListDao: ShoppingListDao
) {

    enum class SortOrder {
        DATE_DESC,
        NAME_ASC
    }

    /**
     * Returns a Flow containing the list of all shopping lists, ordered by creation date.
     * Flow provides real-time updates whenever the database changes.
     */
    fun getAllLists(sortOrder: SortOrder, query: String): Flow<List<ShoppingList>> {
        val normalizedQuery = "%${query.trim()}%"
        val hasQuery = query.isNotBlank()

        return when {
            hasQuery && sortOrder == SortOrder.NAME_ASC -> shoppingListDao.searchListsByName(normalizedQuery)
            hasQuery && sortOrder == SortOrder.DATE_DESC -> shoppingListDao.searchListsByDate(normalizedQuery)
            !hasQuery && sortOrder == SortOrder.NAME_ASC -> shoppingListDao.getAllListsByName()
            else -> shoppingListDao.getAllListsByDate()
        }
    }

    /**
     * Inserts a new shopping list with the given name.
     * 
     * @param name The name of the new list.
     */
    suspend fun insertList(name: String, note: String, createdAt: Long = System.currentTimeMillis()) {
        val newList = ShoppingList(name = name, note = note, createdAt = createdAt)
        shoppingListDao.insertList(newList)
    }

    /**
     * Updates an existing shopping list.
     *
     * @param shoppingList The updated entity.
     */
    suspend fun updateList(shoppingList: ShoppingList) {
        shoppingListDao.updateList(shoppingList)
    }

    /**
     * Deletes an existing shopping list.
     * 
     * @param shoppingList The entity to be deleted.
     */
    suspend fun deleteList(shoppingList: ShoppingList) {
        shoppingListDao.deleteList(shoppingList)
    }
}
