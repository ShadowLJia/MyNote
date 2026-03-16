package com.example.notepad.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.notepad.ui.screens.NoteEditScreen
import com.example.notepad.ui.screens.NoteListScreen
import com.example.notepad.ui.screens.SettingsScreen

/**
 * 导航路由
 */
sealed class Screen(val route: String) {
    object NoteList : Screen("notes")
    object NoteEdit : Screen("note_edit") {
        const val ARG_NOTE_ID = "noteId"
        const val ROUTE_WITH_ARGS = "note_edit?$ARG_NOTE_ID={$ARG_NOTE_ID}"
        
        fun createRoute(noteId: String? = null): String {
            return if (noteId != null) {
                "note_edit?$ARG_NOTE_ID=$noteId"
            } else {
                "note_edit"
            }
        }
    }
    object Settings : Screen("settings")
}

/**
 * 应用导航图
 */
@Composable
fun NotePadNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.NoteList.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 笔记列表页
        composable(route = Screen.NoteList.route) {
            NoteListScreen(
                onNoteClick = { noteId ->
                    navController.navigate(Screen.NoteEdit.createRoute(noteId))
                },
                onAddNoteClick = {
                    navController.navigate(Screen.NoteEdit.createRoute())
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        // 笔记编辑页
        composable(
            route = Screen.NoteEdit.ROUTE_WITH_ARGS,
            arguments = listOf(
                navArgument(Screen.NoteEdit.ARG_NOTE_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString(Screen.NoteEdit.ARG_NOTE_ID)
            NoteEditScreen(
                noteId = noteId,
                onBackClick = {
                    navController.popBackStack()
                },
                onSaved = {
                    navController.popBackStack()
                }
            )
        }

        // 设置页
        composable(route = Screen.Settings.route) {
            SettingsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
