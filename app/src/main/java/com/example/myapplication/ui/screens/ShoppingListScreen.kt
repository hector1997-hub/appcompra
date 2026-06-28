package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.entities.ShoppingList
import com.example.myapplication.repository.ShoppingRepository
import com.example.myapplication.ui.components.AddListDialog
import com.example.myapplication.ui.components.EmptyState
import com.example.myapplication.ui.components.ShoppingListItem
import com.example.myapplication.viewmodel.ShoppingListViewModel
import kotlinx.coroutines.launch

/**
 * Pantalla principal que muestra las listas de compras.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(
    viewModel: ShoppingListViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDialog by rememberSaveable { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<ShoppingList?>(null) }
    var searchText by rememberSaveable { mutableStateOf("") }
    var showSortMenu by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (showDialog || editTarget != null) {
        val initialName = editTarget?.name ?: ""
        val initialNote = editTarget?.note ?: ""
        AddListDialog(
            initialName = initialName,
            initialNote = initialNote,
            isEdit = editTarget != null,
            onDismiss = {
                showDialog = false
                editTarget = null
            },
            onConfirm = { name, note ->
                if (editTarget != null) {
                    val updated = editTarget!!.copy(name = name, note = note)
                    viewModel.updateList(updated)
                } else {
                    viewModel.addList(name, note)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Mis listas") },
                actions = {
                    IconButtonWithMenu(
                        expanded = showSortMenu,
                        onExpandChange = { showSortMenu = it },
                        onSelectOrder = { order ->
                            viewModel.setSortOrder(order)
                            showSortMenu = false
                        }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar lista"
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                TextField(
                    value = searchText,
                    onValueChange = {
                        searchText = it
                        viewModel.setSearchQuery(it)
                    },
                    label = { Text("Buscar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                when (val state = uiState) {
                    ShoppingListViewModel.ShoppingListUiState.Loading -> {
                        Text(text = "Cargando...", style = MaterialTheme.typography.bodyMedium)
                    }
                    ShoppingListViewModel.ShoppingListUiState.Empty -> {
                        EmptyState()
                    }
                    is ShoppingListViewModel.ShoppingListUiState.Content -> {
                        LazyColumn {
                            items(state.lists) { list ->
                                ShoppingListItem(
                                    shoppingList = list,
                                    onEdit = { editTarget = list },
                                    onDelete = {
                                        viewModel.deleteList(list)
                                        scope.launch {
                                            val result = snackbarHostState.showSnackbar(
                                                message = "Lista eliminada",
                                                actionLabel = "Deshacer"
                                            )
                                            if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                                                viewModel.undoDelete()
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                    is ShoppingListViewModel.ShoppingListUiState.Error -> {
                        Text(text = state.message, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun IconButtonWithMenu(
    expanded: Boolean,
    onExpandChange: (Boolean) -> Unit,
    onSelectOrder: (ShoppingRepository.SortOrder) -> Unit
) {
    androidx.compose.material3.IconButton(onClick = { onExpandChange(!expanded) }) {
        Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Ordenar")
    }
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = { onExpandChange(false) }
    ) {
        DropdownMenuItem(
            text = { Text("Recientes") },
            onClick = { onSelectOrder(ShoppingRepository.SortOrder.DATE_DESC) }
        )
        DropdownMenuItem(
            text = { Text("Nombre") },
            onClick = { onSelectOrder(ShoppingRepository.SortOrder.NAME_ASC) }
        )
    }
}
