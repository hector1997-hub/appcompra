package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.data.local.database.AppDatabase
import com.example.myapplication.repository.ShoppingRepository
import com.example.myapplication.ui.screens.ShoppingListScreen
import com.example.myapplication.viewmodel.ShoppingListViewModel
import com.example.myapplication.viewmodel.ShoppingListViewModelFactory

class MainActivity : ComponentActivity() {
    private val viewModel: ShoppingListViewModel by viewModels {
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = ShoppingRepository(database.shoppingListDao())
        ShoppingListViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                ShoppingListScreen(viewModel = viewModel)
            }
        }
    }
}
