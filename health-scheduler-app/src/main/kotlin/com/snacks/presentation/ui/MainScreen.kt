package com.snacks.presentation.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.snacks.presentation.viewmodel.ExerciseViewModel
import com.snacks.presentation.viewmodel.SnackViewModel

enum class DashboardPane(val title: String) {
    SNACK_SCHEDULER("Snack Scheduler"),
    EXERCISE_SCHEDULER("Exercise Scheduler"),
}

@Composable
fun MainScreen(
    snackViewModel: SnackViewModel,
    exerciseViewModel: ExerciseViewModel,
) {
    val snackState by snackViewModel.state.collectAsState()
    val exerciseState by exerciseViewModel.state.collectAsState()

    var activePanes by remember {
        mutableStateOf(setOf(DashboardPane.SNACK_SCHEDULER, DashboardPane.EXERCISE_SCHEDULER))
    }
    var showMenu by remember { mutableStateOf(false) }

    val bgColor by animateColorAsState(MaterialTheme.colorScheme.background)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Health Scheduler",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Stay healthy throughout your workday",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledIconToggleButton(
                        checked = snackState.isDarkTheme,
                        onCheckedChange = { snackViewModel.toggleTheme() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(42.dp),
                    ) {
                        Icon(
                            imageVector = if (snackState.isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle theme",
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    Box {
                        FilledIconButton(
                            onClick = { showMenu = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(42.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Manage panels",
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                        ) {
                            DashboardPane.entries.forEach { pane ->
                                val isActive = pane in activePanes
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (isActive) "Remove ${pane.title}" else "Add ${pane.title}",
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    },
                                    onClick = {
                                        activePanes = if (isActive) {
                                            activePanes - pane
                                        } else {
                                            activePanes + pane
                                        }
                                        showMenu = false
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (isActive) Icons.Rounded.RemoveCircleOutline else Icons.Rounded.AddCircleOutline,
                                            contentDescription = null,
                                            tint = if (isActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                if (DashboardPane.SNACK_SCHEDULER in activePanes) {
                    SnackSchedulerPane(snackViewModel, snackState)
                }
                if (DashboardPane.EXERCISE_SCHEDULER in activePanes) {
                    ExerciseSchedulerPane(exerciseViewModel, exerciseState)
                }
                Spacer(Modifier.width(8.dp))
            }
        }
    }
}

@Composable
private fun SnackSchedulerPane(
    viewModel: SnackViewModel,
    state: com.snacks.presentation.viewmodel.SnackUiState,
) {
    Surface(
        modifier = Modifier
            .width(440.dp)
            .fillMaxHeight(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                text = "Snack Scheduler",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            TimerDisplay(
                remainingSeconds = state.remainingSeconds,
                totalSeconds = state.intervalMinutes * 60L,
                isRunning = state.isRunning,
            )

            SnackInstructionCard(instruction = state.currentInstruction)

            if (state.stats.chocolateWarning) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Dark chocolate limit reached for today (3 portions / ~20g)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }

            ControlButtons(
                isRunning = state.isRunning,
                mode = state.mode,
                intervalMinutes = state.intervalMinutes,
                onStart = viewModel::start,
                onPause = viewModel::pause,
                onReset = viewModel::reset,
                onSkip = viewModel::skip,
                onModeChange = viewModel::setMode,
                onIntervalChange = viewModel::setInterval,
            )

            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(1.dp)),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
            )

            DashboardPanel(
                stats = state.stats,
                targetSnacks = state.targetSnacksPerDay,
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ExerciseSchedulerPane(
    viewModel: ExerciseViewModel,
    state: com.snacks.presentation.viewmodel.ExerciseUiState,
) {
    Surface(
        modifier = Modifier
            .width(440.dp)
            .fillMaxHeight(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                text = "Exercise Scheduler",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            TimerDisplay(
                remainingSeconds = state.remainingSeconds,
                totalSeconds = state.intervalMinutes * 60L,
                isRunning = state.isRunning,
            )

            ExerciseInstructionCard(instruction = state.currentInstruction)

            ControlButtons(
                isRunning = state.isRunning,
                mode = state.mode,
                intervalMinutes = state.intervalMinutes,
                onStart = viewModel::start,
                onPause = viewModel::pause,
                onReset = viewModel::reset,
                onSkip = viewModel::skip,
                onModeChange = viewModel::setMode,
                onIntervalChange = viewModel::setInterval,
            )

            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(1.dp)),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
            )

            ExerciseDashboardPanel(
                stats = state.stats,
                targetExercises = state.targetExercisesPerDay,
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}
