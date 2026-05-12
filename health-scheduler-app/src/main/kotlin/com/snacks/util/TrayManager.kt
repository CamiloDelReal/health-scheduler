package com.snacks.util

import com.snacks.presentation.viewmodel.ExerciseUiState
import com.snacks.presentation.viewmodel.SnackUiState
import java.awt.*
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.awt.image.BufferedImage

class TrayManager {

    private var trayIcon: TrayIcon? = null
    private var popupMenu: PopupMenu? = null

    private var snackStartItem: MenuItem? = null
    private var snackPauseItem: MenuItem? = null
    private var snackNowItem: MenuItem? = null

    private var exerciseStartItem: MenuItem? = null
    private var exercisePauseItem: MenuItem? = null
    private var exerciseNowItem: MenuItem? = null

    var onShowWindow: (() -> Unit)? = null

    var onSnackStart: (() -> Unit)? = null
    var onSnackPause: (() -> Unit)? = null
    var onSnackNow: (() -> Unit)? = null

    var onExerciseStart: (() -> Unit)? = null
    var onExercisePause: (() -> Unit)? = null
    var onExerciseNow: (() -> Unit)? = null

    var onQuit: (() -> Unit)? = null

    fun install() {
        if (!SystemTray.isSupported()) return

        val tray = SystemTray.getSystemTray()
        val image = createTrayImage(tray.trayIconSize)

        popupMenu = PopupMenu().apply {
            val openItem = MenuItem("Open Health Scheduler")
            openItem.addActionListener { onShowWindow?.invoke() }
            add(openItem)

            addSeparator()

            val snackMenu = Menu("Snack Scheduler")
            snackStartItem = MenuItem("Start")
            snackStartItem!!.addActionListener { onSnackStart?.invoke() }
            snackMenu.add(snackStartItem)
            snackPauseItem = MenuItem("Pause")
            snackPauseItem!!.isEnabled = false
            snackPauseItem!!.addActionListener { onSnackPause?.invoke() }
            snackMenu.add(snackPauseItem)
            snackMenu.addSeparator()
            snackNowItem = MenuItem("Snack Now")
            snackNowItem!!.addActionListener { onSnackNow?.invoke() }
            snackMenu.add(snackNowItem)
            add(snackMenu)

            val exerciseMenu = Menu("Exercise Scheduler")
            exerciseStartItem = MenuItem("Start")
            exerciseStartItem!!.addActionListener { onExerciseStart?.invoke() }
            exerciseMenu.add(exerciseStartItem)
            exercisePauseItem = MenuItem("Pause")
            exercisePauseItem!!.isEnabled = false
            exercisePauseItem!!.addActionListener { onExercisePause?.invoke() }
            exerciseMenu.add(exercisePauseItem)
            exerciseMenu.addSeparator()
            exerciseNowItem = MenuItem("Exercise Now")
            exerciseNowItem!!.addActionListener { onExerciseNow?.invoke() }
            exerciseMenu.add(exerciseNowItem)
            add(exerciseMenu)

            addSeparator()

            val quitItem = MenuItem("Quit")
            quitItem.addActionListener { onQuit?.invoke() }
            add(quitItem)
        }

        trayIcon = TrayIcon(image, "Health Scheduler", popupMenu).apply {
            isImageAutoSize = true
            addMouseListener(object : MouseAdapter() {
                override fun mouseClicked(e: MouseEvent) {
                    if (e.clickCount == 2) onShowWindow?.invoke()
                }
            })
        }

        try {
            tray.add(trayIcon)
        } catch (_: AWTException) {
        }
    }

    fun updateSnackState(state: SnackUiState) {
        if (state.isRunning) {
            snackStartItem?.label = "Resume"
            snackStartItem?.isEnabled = false
            snackPauseItem?.isEnabled = true
        } else {
            val hasStarted = state.currentStep > 0
            snackStartItem?.label = if (hasStarted) "Resume" else "Start"
            snackStartItem?.isEnabled = true
            snackPauseItem?.isEnabled = false
        }
        rebuildTooltip(state, lastExerciseState)
    }

    fun updateExerciseState(state: ExerciseUiState) {
        if (state.isRunning) {
            exerciseStartItem?.label = "Resume"
            exerciseStartItem?.isEnabled = false
            exercisePauseItem?.isEnabled = true
        } else {
            val hasStarted = state.currentStep > 0
            exerciseStartItem?.label = if (hasStarted) "Resume" else "Start"
            exerciseStartItem?.isEnabled = true
            exercisePauseItem?.isEnabled = false
        }
        rebuildTooltip(lastSnackState, state)
    }

    private var lastSnackState: SnackUiState? = null
    private var lastExerciseState: ExerciseUiState? = null

    private fun rebuildTooltip(snack: SnackUiState?, exercise: ExerciseUiState?) {
        lastSnackState = snack ?: lastSnackState
        lastExerciseState = exercise ?: lastExerciseState

        val parts = mutableListOf<String>()
        lastSnackState?.let { s ->
            val timer = "%02d:%02d".format(s.remainingSeconds / 60, s.remainingSeconds % 60)
            val status = if (s.isRunning) "running" else "paused"
            parts += "Snacks $timer ($status)"
        }
        lastExerciseState?.let { e ->
            val timer = "%02d:%02d".format(e.remainingSeconds / 60, e.remainingSeconds % 60)
            val status = if (e.isRunning) "running" else "paused"
            parts += "Exercises $timer ($status)"
        }

        trayIcon?.toolTip = "Health Scheduler — ${parts.joinToString(" | ")}"
    }

    fun remove() {
        trayIcon?.let { icon ->
            if (SystemTray.isSupported()) {
                SystemTray.getSystemTray().remove(icon)
            }
        }
        trayIcon = null
    }

    private fun createTrayImage(traySize: Dimension): Image {
        val size = traySize.width.coerceAtLeast(16)
        val img = BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)

        g.color = Color(107, 144, 128)
        g.fillOval(2, 2, size - 4, size - 4)

        g.color = Color.WHITE
        val fontSize = (size * 0.55f).toInt().coerceAtLeast(8)
        g.font = Font(Font.SANS_SERIF, Font.BOLD, fontSize)
        val fm = g.fontMetrics
        val text = "H"
        val tx = (size - fm.stringWidth(text)) / 2
        val ty = (size - fm.height) / 2 + fm.ascent
        g.drawString(text, tx, ty)

        g.dispose()
        return img
    }
}
