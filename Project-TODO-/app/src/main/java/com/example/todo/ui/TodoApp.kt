package com.example.todo.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.todo.ui.theme.*
import com.example.todo.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    var selectedTab by remember { mutableStateOf(0) }
    val showAddTask by viewModel.showAddTaskScreen.collectAsState()
    val currentFolder by viewModel.currentFolder.collectAsState()

    val tabs = listOf(
        "Сегодня" to Icons.Default.Today,
        "Планер" to Icons.Default.CalendarToday,
        "Календарь" to Icons.Default.DateRange,
        "Папки" to Icons.Default.Folder
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (currentFolder != null && selectedTab == 3)
                            currentFolder!!.name
                        else "TODO Planner",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.W500,
                        color = TextDark
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = TextDark
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 0.dp
            ) {
                tabs.forEachIndexed { index, (title, icon) ->
                    NavigationBarItem(
                        icon = { Icon(icon, contentDescription = title) },
                        label = { Text(title, fontSize = 12.sp) },
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            viewModel.clearCurrentFolder()
                            when (index) {
                                0 -> navController.navigate("today") {
                                    popUpTo("today") { inclusive = true }
                                }
                                1 -> navController.navigate("weekly") {
                                    popUpTo("weekly") { inclusive = true }
                                }
                                2 -> navController.navigate("calendar") {
                                    popUpTo("calendar") { inclusive = true }
                                }
                                3 -> navController.navigate("folders") {
                                    popUpTo("folders") { inclusive = true }
                                }
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Purple,
                            selectedTextColor = Purple,
                            unselectedIconColor = TextGray,
                            unselectedTextColor = TextGray,
                            indicatorColor = PurpleSoft
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "today",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("today") { TodayScreen(viewModel = viewModel) }
            composable("weekly") { WeeklyPlannerScreen(viewModel = viewModel) }
            composable("calendar") { CalendarScreen(viewModel = viewModel) }
            composable("folders") {
                FoldersScreen(
                    viewModel = viewModel,
                    onFolderClick = { folder -> viewModel.selectFolder(folder) }
                )
            }
        }
    }

    currentFolder?.let { folder ->
        ModalBottomSheet(
            onDismissRequest = { viewModel.clearCurrentFolder() },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            FolderContentScreen(
                folder = folder,
                viewModel = viewModel,
                onBackClick = { viewModel.clearCurrentFolder() }
            )
            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    if (showAddTask) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.closeAddTaskScreen() },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            AddTaskScreen(
                viewModel = viewModel,
                onDismiss = { viewModel.closeAddTaskScreen() }
            )
        }
    }
}