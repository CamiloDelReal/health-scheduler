package com.snacks.presentation.viewmodel

import com.snacks.domain.model.*
import com.snacks.domain.usecase.GetNextPlannedSnackUseCase
import com.snacks.domain.usecase.GetNextRandomSnackUseCase
import com.snacks.domain.usecase.TrackConsumptionUseCase
import com.snacks.util.SystemNotifier
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SnackUiState(
    val mode: ScheduleMode = ScheduleMode.PLANNED,
    val intervalMinutes: Int = 30,
    val remainingSeconds: Long = 30 * 60L,
    val isRunning: Boolean = false,
    val currentInstruction: SnackInstruction? = null,
    val stats: DailyStats = DailyStats(),
    val currentStep: Int = 0,
    val isDarkTheme: Boolean = false,
    val showNotification: Boolean = false,
    val lastSnacks: List<Snack> = emptyList(),
    val targetSnacksPerDay: Int = 8,
)

class SnackViewModel(
    private val getNextPlanned: GetNextPlannedSnackUseCase,
    private val getNextRandom: GetNextRandomSnackUseCase,
    private val trackConsumption: TrackConsumptionUseCase,
    private val systemNotifier: SystemNotifier,
) {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var timerJob: Job? = null

    private val _state = MutableStateFlow(SnackUiState())
    val state: StateFlow<SnackUiState> = _state.asStateFlow()

    fun start() {
        if (_state.value.isRunning) return
        _state.value = _state.value.copy(isRunning = true, showNotification = false)
        startTimer()
    }

    fun pause() {
        timerJob?.cancel()
        _state.value = _state.value.copy(isRunning = false)
    }

    fun reset() {
        timerJob?.cancel()
        _state.value = _state.value.copy(
            isRunning = false,
            remainingSeconds = _state.value.intervalMinutes * 60L,
            currentInstruction = null,
            showNotification = false,
        )
    }

    fun setInterval(minutes: Int) {
        val wasRunning = _state.value.isRunning
        timerJob?.cancel()
        _state.value = _state.value.copy(
            intervalMinutes = minutes,
            remainingSeconds = minutes * 60L,
            isRunning = false,
        )
        if (wasRunning) start()
    }

    fun setMode(mode: ScheduleMode) {
        _state.value = _state.value.copy(mode = mode, currentStep = 0)
    }

    fun toggleTheme() {
        _state.value = _state.value.copy(isDarkTheme = !_state.value.isDarkTheme)
    }

    fun skip() {
        advanceToNextSnack()
    }

    fun dismissNotification() {
        _state.value = _state.value.copy(showNotification = false)
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = scope.launch {
            while (_state.value.remainingSeconds > 0 && isActive) {
                delay(1000L)
                _state.value = _state.value.copy(
                    remainingSeconds = _state.value.remainingSeconds - 1
                )
            }
            if (isActive) {
                advanceToNextSnack()
            }
        }
    }

    private fun advanceToNextSnack() {
        val current = _state.value
        val instruction = when (current.mode) {
            ScheduleMode.PLANNED -> getNextPlanned(current.currentStep)
            ScheduleMode.RANDOM -> getNextRandom(
                current.currentStep,
                current.stats,
                current.lastSnacks,
            )
        }

        val updatedStats = trackConsumption(instruction)

        _state.value = current.copy(
            currentInstruction = instruction,
            stats = updatedStats,
            currentStep = current.currentStep + 1,
            remainingSeconds = current.intervalMinutes * 60L,
            showNotification = true,
            lastSnacks = instruction.items,
        )

        systemNotifier.notify(
            title = "Snack Time!",
            message = instruction.displayText,
        )

        if (_state.value.isRunning) {
            startTimer()
        }
    }

    fun dispose() {
        scope.cancel()
    }
}
