package com.nguyenduy.domin.model

data class Cell(
    val row: Int,
    val col: Int,
    var isMine: Boolean = false,
    var isRevealed: Boolean = false,
    var isFlagged: Boolean = false,
    var isExploded: Boolean = false,
    var adjacentMines: Int = 0
)
