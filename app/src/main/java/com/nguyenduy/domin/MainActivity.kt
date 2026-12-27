package com.nguyenduy.domin

import android.app.Dialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.nguyenduy.domin.data.RecordManager
import com.nguyenduy.domin.databinding.ActivityMainBinding
import com.nguyenduy.domin.databinding.DialogAuthorBinding
import com.nguyenduy.domin.game.GameState
import com.nguyenduy.domin.game.MinesweeperEngine
import com.nguyenduy.domin.model.Difficulty

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var recordManager: RecordManager
    private val engine = MinesweeperEngine(Difficulty.EASY)

    private var cellViews: Array<Array<TextView>> = emptyArray()
    private var isFlagMode: Boolean = false
    private var elapsedSeconds: Int = 0
    private var isTimerRunning: Boolean = false

    private val timerHandler = Handler(Looper.getMainLooper())
    private val timerRunnable = object : Runnable {
        override fun run() {
            if (isTimerRunning) {
                elapsedSeconds++
                updateHeaderStats()
                timerHandler.postDelayed(this, 1000L)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        recordManager = RecordManager(this)
        setupControls()
        startNewGame(Difficulty.EASY)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopTimer()
    }

    private fun setupControls() {
        binding.btnInfo.setOnClickListener { showAuthorDialog() }
        binding.btnReset.setOnClickListener { startNewGame(engine.getDifficulty()) }

        binding.chipEasy.setOnClickListener { startNewGame(Difficulty.EASY) }
        binding.chipMedium.setOnClickListener { startNewGame(Difficulty.MEDIUM) }
        binding.chipHard.setOnClickListener { startNewGame(Difficulty.HARD) }

        binding.btnModeToggle.setOnClickListener {
            isFlagMode = !isFlagMode
            updateModeButton()
        }
        updateModeButton()
    }

    private fun startNewGame(difficulty: Difficulty) {
        stopTimer()
        elapsedSeconds = 0
        engine.reset(difficulty)
        updateDifficultyChips(difficulty)
        updateHeaderStats()
        updateBestRecordLabel()
        binding.tvStatusBanner.text = getString(R.string.status_ready)
        binding.gridBoard.post { buildBoardViews() }
    }

    private fun buildBoardViews() {
        val diff = engine.getDifficulty()
        val grid = binding.gridBoard
        grid.removeAllViews()
        grid.rowCount = diff.rows
        grid.columnCount = diff.cols

        val availableWidth = (grid.parent as ViewGroup).width -
            (grid.parent as ViewGroup).paddingLeft -
            (grid.parent as ViewGroup).paddingRight
        val marginPx = dpToPx(2)
        val cellSize = maxOf(dpToPx(22), (availableWidth / diff.cols) - (marginPx * 2))
        val textSizeSp = when (diff) {
            Difficulty.EASY -> 16f
            Difficulty.MEDIUM -> 14f
            Difficulty.HARD -> 12f
        }

        cellViews = Array(diff.rows) { r ->
            Array(diff.cols) { c ->
                TextView(this).apply {
                    gravity = Gravity.CENTER
                    typeface = Typeface.DEFAULT_BOLD
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp)
                    layoutParams = GridLayout.LayoutParams(
                        GridLayout.spec(r),
                        GridLayout.spec(c)
                    ).apply {
                        width = cellSize
                        height = cellSize
                        setMargins(marginPx, marginPx, marginPx, marginPx)
                    }
                    setOnClickListener { onCellClicked(r, c) }
                    setOnLongClickListener {
                        onCellLongClicked(r, c)
                        true
                    }
                    grid.addView(this)
                }
            }
        }
        renderBoard()
    }

    private fun onCellClicked(row: Int, col: Int) {
        if (engine.state == GameState.WON || engine.state == GameState.LOST) return

        val changed = if (isFlagMode) {
            engine.toggleFlag(row, col)
        } else {
            val wasReady = engine.state == GameState.READY
            val revealed = engine.reveal(row, col)
            if (revealed && wasReady && engine.state == GameState.PLAYING) {
                startTimer()
            }
            revealed
        }

        if (changed) {
            renderBoard()
            updateHeaderStats()
            checkGameEnd()
        }
    }

    private fun onCellLongClicked(row: Int, col: Int) {
        if (engine.state == GameState.WON || engine.state == GameState.LOST) return
        if (engine.toggleFlag(row, col)) {
            renderBoard()
            updateHeaderStats()
        }
    }

    private fun renderBoard() {
        val diff = engine.getDifficulty()
        for (r in 0 until diff.rows) {
            for (c in 0 until diff.cols) {
                val cell = engine.board[r][c]
                val view = cellViews[r][c]

                when {
                    cell.isExploded -> {
                        view.setBackgroundResource(R.drawable.bg_cell_mine_exploded)
                        view.text = "💣"
                        view.setTextColor(Color.BLACK)
                    }
                    cell.isRevealed && cell.isMine -> {
                        view.setBackgroundResource(R.drawable.bg_cell_revealed)
                        view.text = "💣"
                        view.setTextColor(Color.BLACK)
                    }
                    cell.isRevealed -> {
                        view.setBackgroundResource(R.drawable.bg_cell_revealed)
                        if (cell.adjacentMines > 0) {
                            view.text = cell.adjacentMines.toString()
                            view.setTextColor(getNumberColor(cell.adjacentMines))
                        } else {
                            view.text = ""
                        }
                    }
                    cell.isFlagged -> {
                        view.setBackgroundResource(R.drawable.bg_cell_unrevealed)
                        view.text = "🚩"
                        view.setTextColor(Color.RED)
                    }
                    else -> {
                        view.setBackgroundResource(R.drawable.bg_cell_unrevealed)
                        view.text = ""
                    }
                }
            }
        }
    }

    private fun checkGameEnd() {
        when (engine.state) {
            GameState.PLAYING -> {
                binding.tvStatusBanner.text = getString(R.string.status_playing)
            }
            GameState.LOST -> {
                stopTimer()
                binding.tvStatusBanner.text = getString(R.string.status_lost)
                AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_lost_title)
                    .setMessage(getString(R.string.dialog_lost_message, elapsedSeconds))
                    .setPositiveButton(R.string.btn_play_again) { _, _ ->
                        startNewGame(engine.getDifficulty())
                    }
                    .setNegativeButton(R.string.btn_close, null)
                    .show()
            }
            GameState.WON -> {
                stopTimer()
                val diff = engine.getDifficulty()
                val isNewRecord = recordManager.updateBestTimeIfFaster(diff, elapsedSeconds)
                updateBestRecordLabel()
                binding.tvStatusBanner.text = getString(R.string.status_won, elapsedSeconds)

                val msg = if (isNewRecord) {
                    getString(R.string.dialog_won_new_record, diff.displayName, elapsedSeconds)
                } else {
                    getString(R.string.dialog_won_message, diff.displayName, elapsedSeconds)
                }
                AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_won_title)
                    .setMessage(msg)
                    .setPositiveButton(R.string.btn_play_again) { _, _ ->
                        startNewGame(diff)
                    }
                    .setNegativeButton(R.string.btn_close, null)
                    .show()
            }
            GameState.READY -> Unit
        }
    }

    private fun showAuthorDialog() {
        val dialog = Dialog(this)
        val dialogBinding = DialogAuthorBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialogBinding.btnCloseDialog.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun updateHeaderStats() {
        binding.tvMinesLeft.text = engine.remainingMines.toString()
        binding.tvTimer.text = getString(R.string.timer_format, elapsedSeconds)
    }

    private fun updateBestRecordLabel() {
        val best = recordManager.getBestTime(engine.getDifficulty())
        binding.tvBestRecord.text = if (best != null) {
            getString(R.string.best_record_value, best)
        } else {
            getString(R.string.best_record_none)
        }
    }

    private fun updateDifficultyChips(difficulty: Difficulty) {
        binding.chipEasy.isChecked = difficulty == Difficulty.EASY
        binding.chipMedium.isChecked = difficulty == Difficulty.MEDIUM
        binding.chipHard.isChecked = difficulty == Difficulty.HARD
    }

    private fun updateModeButton() {
        if (isFlagMode) {
            binding.btnModeToggle.text = getString(R.string.mode_flag)
            binding.btnModeToggle.setIconResource(R.drawable.ic_flag)
        } else {
            binding.btnModeToggle.text = getString(R.string.mode_reveal)
            binding.btnModeToggle.setIconResource(R.drawable.ic_mine_logo)
        }
    }

    private fun startTimer() {
        if (isTimerRunning) return
        isTimerRunning = true
        timerHandler.postDelayed(timerRunnable, 1000L)
    }

    private fun stopTimer() {
        isTimerRunning = false
        timerHandler.removeCallbacks(timerRunnable)
    }

    private fun getNumberColor(num: Int): Int {
        val colorRes = when (num) {
            1 -> R.color.num_1
            2 -> R.color.num_2
            3 -> R.color.num_3
            4 -> R.color.num_4
            5 -> R.color.num_5
            6 -> R.color.num_6
            7 -> R.color.num_7
            else -> R.color.num_8
        }
        return ContextCompat.getColor(this, colorRes)
    }

    private fun dpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
