package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.repository.ShoppingRepository

/**
 * Factory para crear instancias de [ShoppingListViewModel].
 * Necesario ya que nuestro ViewModel tiene un constructor con parámetros 
 * y no estamos utilizando frameworks de Inyección de Dependencias.
 */
class ShoppingListViewModelFactory(
    private val repository: ShoppingRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ShoppingListViewModel::class.java)) {
            return ShoppingListViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
