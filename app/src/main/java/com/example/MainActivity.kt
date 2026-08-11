package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.NoteViewModel
import com.example.ui.screens.GlassWidgetStudioScreen
import com.example.ui.screens.NoteEditorScreen
import com.example.ui.screens.NotesListScreen
import com.example.ui.screens.TrashScreen
import com.example.ui.theme.GlassNotepadTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GlassNotepadApp()
        }
    }
}

@Composable
fun GlassNotepadApp() {
    val viewModel: NoteViewModel = viewModel()
    val navController = rememberNavController()
    val notes by viewModel.activeNotesList.collectAsState()

    GlassNotepadTheme {
        NavHost(
            navController = navController,
            startDestination = "notes_list"
        ) {
            composable("notes_list") {
                NotesListScreen(
                    viewModel = viewModel,
                    notes = notes,
                    onNoteClick = { noteId ->
                        navController.navigate("note_editor/$noteId")
                    },
                    onCreateNewNoteClick = {
                        navController.navigate("note_editor/0")
                    },
                    onOpenWidgetStudioClick = {
                        navController.navigate("glass_widget_studio")
                    },
                    onOpenTrashClick = {
                        navController.navigate("trash")
                    }
                )
            }

            composable(
                route = "note_editor/{noteId}",
                arguments = listOf(navArgument("noteId") { type = NavType.LongType })
            ) { backStackEntry ->
                val noteId = backStackEntry.arguments?.getLong("noteId") ?: 0L
                NoteEditorScreen(
                    noteId = noteId,
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("glass_widget_studio") {
                GlassWidgetStudioScreen(
                    viewModel = viewModel,
                    notes = notes,
                    onBackClick = { navController.popBackStack() },
                    onCreateNewNoteClick = {
                        navController.navigate("note_editor/0")
                    }
                )
            }

            composable("trash") {
                TrashScreen(
                    viewModel = viewModel,
                    notes = notes,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
