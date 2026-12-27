package com.nguyenduy.domin.model

enum class Difficulty(
    val displayName: String,
    val rows: Int,
    val cols: Int,
    val mineCount: Int,
    val prefKey: String
) {
    EASY("Dễ (8×8)", 8, 8, 10, "best_time_easy"),
    MEDIUM("Trung bình (10×10)", 10, 10, 18, "best_time_medium"),
    HARD("Khó (12×12)", 12, 12, 30, "best_time_hard")
}
