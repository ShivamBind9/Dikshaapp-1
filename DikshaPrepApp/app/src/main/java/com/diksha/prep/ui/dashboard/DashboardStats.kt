package com.diksha.prep.ui.dashboard

data class DashboardStats(
    val currentStreak: Int,
    val bestStreak: Int,
    val totalDays: Int,
    val thisMonthFull: Int,
    val thisMonthPartial: Int,
    val thisMonthLow: Int,
    val overallFullPercent: Int   // % of days that were 100% complete
)
