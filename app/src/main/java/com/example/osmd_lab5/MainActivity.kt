package com.example.osmd_lab5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.osmd_lab5.data.TodoDatabase
import com.example.osmd_lab5.data.TodoItem
import com.example.osmd_lab5.ui.theme.OSMD_lab5Theme

class MainActivity : ComponentActivity() {
    private val todoViewModel by viewModels<TodoViewModel> {
        TodoViewModelFactory(
            TodoDatabase.getDatabase(applicationContext).todoDao()
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OSMD_lab5Theme {
                TodoApp(todoViewModel)
            }
        }
    }
}

@Composable
fun TodoApp(viewModel: TodoViewModel) {
    val tasks by viewModel.tasks.collectAsState(initial = emptyList())
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.List.route,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Screen.List.route) {
            TodoListScreen(
                tasks = tasks,
                onToggleChecked = { item, checked ->
                    viewModel.toggleChecked(item, checked)
                },
                onDelete = { item ->
                    viewModel.deleteItem(item)
                },
                onOpenDetails = { item ->
                    navController.navigate(Screen.Details.createRoute(item.id))
                },
                onOpenAddItem = {
                    navController.navigate(Screen.Add.route)
                }
            )
        }

        composable(Screen.Add.route) {
            AddItemScreen(
                onBack = { navController.popBackStack() },
                onAddItem = { title, details ->
                    viewModel.addItem(title, details)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.Details.route,
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getInt("itemId")
            val item = tasks.firstOrNull { it.id == itemId }

            item?.let {
                ItemDetailsScreen(
                    item = it,
                    onBack = { navController.popBackStack() }
                )
            } ?: LaunchedEffect(itemId, tasks.size) {
                navController.popBackStack()
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TodoListScreen(
    tasks: List<TodoItem>,
    onToggleChecked: (TodoItem, Boolean) -> Unit,
    onDelete: (TodoItem) -> Unit,
    onOpenDetails: (TodoItem) -> Unit,
    onOpenAddItem: () -> Unit
) {
    val checkedCount = tasks.count { it.isChecked }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Todo list") },
                actions = {
                    Text(
                        text = "Done: $checkedCount/${tasks.size}",
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(8.dp),
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(tasks, key = { item -> item.id }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenDetails(item) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = item.isChecked,
                                onCheckedChange = { checked ->
                                    onToggleChecked(item, checked)
                                }
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 8.dp)
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = if (item.isChecked) "Completed" else "In progress",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            IconButton(
                                onClick = { onDelete(item) }
                            ) {
                                Text(
                                    text = "DEL",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
                Button(
                    onClick = onOpenAddItem,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("ADD")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TodoScreenPreview() {
    OSMD_lab5Theme {
        TodoListScreen(
            tasks = listOf(
                TodoItem(1, "Preview task", "Details", false),
                TodoItem(2, "Done task", "Details", true)
            ),
            onToggleChecked = { _, _ -> },
            onDelete = {},
            onOpenDetails = {},
            onOpenAddItem = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AddItemScreenPreview() {
    OSMD_lab5Theme {
        AddItemScreen(
            onBack = {},
            onAddItem = { _, _ -> }
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AddItemScreen(
    onBack: () -> Unit,
    onAddItem: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add new item") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = details,
                onValueChange = { details = it },
                label = { Text("Details") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    onAddItem(title.trim(), details.trim())
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save item")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ItemDetailsScreenPreview() {
    OSMD_lab5Theme {
        ItemDetailsScreen(
            item = TodoItem(
                id = 1,
                title = "Sample task",
                details = "Sample details for preview.",
                isChecked = false
            ),
            onBack = {}
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ItemDetailsScreen(
    item: TodoItem,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Item details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors()
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Status: ${if (item.isChecked) "Completed" else "In progress"}",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "Detailed info",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = if (item.details.isBlank()) "No details provided." else item.details,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

sealed class Screen(val route: String) {
    data object List : Screen("todo_list")
    data object Add : Screen("add_item")
    data object Details : Screen("item_details/{itemId}") {
        fun createRoute(itemId: Int): String = "item_details/$itemId"
    }
}
