package com.snacks

import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.snacks.di.appModule
import com.snacks.presentation.theme.SnackTheme
import com.snacks.presentation.ui.MainScreen
import com.snacks.presentation.viewmodel.ExerciseViewModel
import com.snacks.presentation.viewmodel.SnackViewModel
import com.snacks.util.TrayManager
import org.koin.core.context.startKoin
import org.koin.java.KoinJavaComponent.getKoin

fun main() {
    startKoin { modules(appModule) }

    val snackViewModel: SnackViewModel = getKoin().get()
    val exerciseViewModel: ExerciseViewModel = getKoin().get()
    val trayManager: TrayManager = getKoin().get()

    application {
        val snackState by snackViewModel.state.collectAsState()
        val exerciseState by exerciseViewModel.state.collectAsState()

        var windowVisible by remember { mutableStateOf(true) }

        LaunchedEffect(Unit) {
            trayManager.onShowWindow = { windowVisible = true }
            trayManager.onSnackStart = { snackViewModel.start() }
            trayManager.onSnackPause = { snackViewModel.pause() }
            trayManager.onSnackNow = { snackViewModel.skip() }
            trayManager.onExerciseStart = { exerciseViewModel.start() }
            trayManager.onExercisePause = { exerciseViewModel.pause() }
            trayManager.onExerciseNow = { exerciseViewModel.skip() }
            trayManager.onQuit = {
                trayManager.remove()
                snackViewModel.dispose()
                exerciseViewModel.dispose()
                exitApplication()
            }
            trayManager.install()
        }

        LaunchedEffect(snackState) {
            trayManager.updateSnackState(snackState)
        }

        LaunchedEffect(exerciseState) {
            trayManager.updateExerciseState(exerciseState)
        }

        if (windowVisible) {
            Window(
                onCloseRequest = { windowVisible = false },
                title = "Health Scheduler",
                state = rememberWindowState(width = 980.dp, height = 820.dp),
                resizable = true,
            ) {
                SnackTheme(isDark = snackState.isDarkTheme) {
                    MainScreen(snackViewModel, exerciseViewModel)
                }
            }
        }
    }
}
