package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.entities.ShoppingList
import com.example.myapplication.repository.ShoppingRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for managing the UI state and business logic of the Shopping List screen.
 * 
 * It communicates with the [ShoppingRepository] to perform data operations
 * and exposes the data to the UI through a [StateFlow].
 *
 * @property repository The repository instance used for data access.
 */
class ShoppingListViewModel(
    private val repository: ShoppingRepository
) : ViewModel() {

    sealed class ShoppingListUiState {
        data object Loading : ShoppingListUiState()
        data object Empty : ShoppingListUiState()
        data class Content(val lists: List<ShoppingList>) : ShoppingListUiState()
        data class Error(val message: String) : ShoppingListUiState()
    }

    private val messageChannel = Channel<String>(Channel.BUFFERED)
    val messages = messageChannel.receiveAsFlow()

    private val sortOrder = MutableStateFlow(ShoppingRepository.SortOrder.DATE_DESC)
    private val searchQuery = MutableStateFlow("")
    private var lastDeleted: ShoppingList? = null

    /**
     * A [StateFlow] that emits the current list of shopping lists.
     * 
     * It converts the [Flow] from the repository into a [StateFlow] using `stateIn`.
     * `SharingStarted.WhileSubscribed(5000)` ensures that the flow is only active 
     * while there are active collectors (e.g., the UI is visible) and handles 
     * configuration changes (like rotation) gracefully.
     */
    val uiState: StateFlow<ShoppingListUiState> = combine(sortOrder, searchQuery) { order, query ->
        order to query
    }
        .flatMapLatest { (order, query) ->
            repository.getAllLists(order, query)
        }
        .map { lists ->
            if (lists.isEmpty()) {
                ShoppingListUiState.Empty
            } else {
                ShoppingListUiState.Content(lists)
            }
        }
        .catch { exception ->
            messageChannel.trySend("Error al cargar listas")
            emit(ShoppingListUiState.Error(exception.message ?: "Error inesperado"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ShoppingListUiState.Loading
        )

    /**
     * Adds a new shopping list with the specified [name].
     * 
     * @param name The name of the new list to create.
     */
    fun addList(name: String, note: String) {
        if (name.isBlank()) return

        viewModelScope.launch {
            try {
                repository.insertList(name, note)
            } catch (e: Exception) {
                messageChannel.trySend("No se pudo agregar la lista")
            }
        }
    }

    /**
     * Actualiza una lista existente.
     */
    fun updateList(list: ShoppingList) {
        if (list.name.isBlank()) return

        viewModelScope.launch {
            try {
                repository.updateList(list)
            } catch (e: Exception) {
                messageChannel.trySend("No se pudo actualizar la lista")
            }
        }
    }

    /**
     * Deletes an existing shopping list.
     * 
     * @param shoppingList The list entity to be removed from the database.
     */
    fun deleteList(shoppingList: ShoppingList) {
        viewModelScope.launch {
            try {
                lastDeleted = shoppingList
                repository.deleteList(shoppingList)
            } catch (e: Exception) {
                messageChannel.trySend("No se pudo eliminar la lista")
            }
        }
    }

    /**
     * Restaura la ultima lista eliminada.
     */
    fun undoDelete() {
        val deleted = lastDeleted ?: return
        lastDeleted = null

        viewModelScope.launch {
            try {
                repository.insertList(deleted.name, deleted.note, deleted.createdAt)
            } catch (e: Exception) {
                messageChannel.trySend("No se pudo restaurar la lista")
            }
        }
    }

    fun setSortOrder(order: ShoppingRepository.SortOrder) {
        sortOrder.value = order
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }
}
