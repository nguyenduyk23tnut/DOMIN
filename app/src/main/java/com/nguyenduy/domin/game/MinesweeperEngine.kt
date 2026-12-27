package com.nguyenduy.domin.game

import com.nguyenduy.domin.model.Cell
import com.nguyenduy.domin.model.Difficulty
import java.util.ArrayDeque
import kotlin.random.Random

enum class GameState {
    READY,
    PLAYING,
    WON,
    LOST
}

class MinesweeperEngine(private var difficulty: Difficulty) {

    var board: Array<Array<Cell>> = emptyBoard(difficulty)
        private set

    var state: GameState = GameState.READY
        private set

    var flaggedCount: Int = 0
        private set

    private var revealedSafeCount: Int = 0

    val remainingMines: Int
        get() = difficulty.mineCount - flaggedCount

    fun reset(newDifficulty: Difficulty = difficulty) {
        difficulty = newDifficulty
        board = emptyBoard(difficulty)
        state = GameState.READY
        flaggedCount = 0
        revealedSafeCount = 0
    }

    fun getDifficulty(): Difficulty = difficulty

    fun toggleFlag(row: Int, col: Int): Boolean {
        if (state == GameState.WON || state == GameState.LOST) return false
        val cell = board[row][col]
        if (cell.isRevealed) return false

        cell.isFlagged = !cell.isFlagged
        flaggedCount += if (cell.isFlagged) 1 else -1
        return true
    }

    fun reveal(row: Int, col: Int): Boolean {
        if (state == GameState.WON || state == GameState.LOST) return false
        val target = board[row][col]
        if (target.isRevealed || target.isFlagged) return false

        if (state == GameState.READY) {
            placeMinesSafely(row, col)
            state = GameState.PLAYING
        }

        if (target.isMine) {
            target.isRevealed = true
            target.isExploded = true
            revealAllMines()
            state = GameState.LOST
            return true
        }

        floodFillReveal(row, col)

        val totalSafeCells = difficulty.rows * difficulty.cols - difficulty.mineCount
        if (revealedSafeCount >= totalSafeCells) {
            state = GameState.WON
            flagAllRemainingMines()
        }
        return true
    }

    private fun emptyBoard(diff: Difficulty): Array<Array<Cell>> {
        return Array(diff.rows) { r ->
            Array(diff.cols) { c -> Cell(r, c) }
        }
    }

    private fun placeMinesSafely(safeRow: Int, safeCol: Int) {
        val candidates = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until difficulty.rows) {
            for (c in 0 until difficulty.cols) {
                val isNearFirstTap = kotlin.math.abs(r - safeRow) <= 1 && kotlin.math.abs(c - safeCol) <= 1
                if (!isNearFirstTap) {
                    candidates.add(r to c)
                }
            }
        }
        candidates.shuffle(Random.Default)
        val minesToPlace = minOf(difficulty.mineCount, candidates.size)
        for (i in 0 until minesToPlace) {
            val (r, c) = candidates[i]
            board[r][c].isMine = true
        }

        for (r in 0 until difficulty.rows) {
            for (c in 0 until difficulty.cols) {
                if (!board[r][c].isMine) {
                    board[r][c].adjacentMines = countAdjacentMines(r, c)
                }
            }
        }
    }

    private fun countAdjacentMines(row: Int, col: Int): Int {
        var count = 0
        forEachNeighbor(row, col) { nr, nc ->
            if (board[nr][nc].isMine) count++
        }
        return count
    }

    private fun floodFillReveal(startRow: Int, startCol: Int) {
        val queue = ArrayDeque<Pair<Int, Int>>()
        queue.add(startRow to startCol)

        while (queue.isNotEmpty()) {
            val (r, c) = queue.removeFirst()
            val cell = board[r][c]
            if (cell.isRevealed || cell.isFlagged || cell.isMine) continue

            cell.isRevealed = true
            revealedSafeCount++

            if (cell.adjacentMines == 0) {
                forEachNeighbor(r, c) { nr, nc ->
                    val neighbor = board[nr][nc]
                    if (!neighbor.isRevealed && !neighbor.isFlagged && !neighbor.isMine) {
                        queue.add(nr to nc)
                    }
                }
            }
        }
    }

    private fun revealAllMines() {
        for (r in 0 until difficulty.rows) {
            for (c in 0 until difficulty.cols) {
                if (board[r][c].isMine) {
                    board[r][c].isRevealed = true
                }
            }
        }
    }

    private fun flagAllRemainingMines() {
        for (r in 0 until difficulty.rows) {
            for (c in 0 until difficulty.cols) {
                val cell = board[r][c]
                if (cell.isMine && !cell.isFlagged) {
                    cell.isFlagged = true
                    flaggedCount++
                }
            }
        }
    }

    private inline fun forEachNeighbor(row: Int, col: Int, action: (Int, Int) -> Unit) {
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = row + dr
                val nc = col + dc
                if (nr in 0 until difficulty.rows && nc in 0 until difficulty.cols) {
                    action(nr, nc)
                }
            }
        }
    }
}
