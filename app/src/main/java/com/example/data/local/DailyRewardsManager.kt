package com.example.data.local

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DailyRewardTier(
    val day: Int,
    val coins: Int,
    val playMinutes: Int
)

data class DailyRewardState(
    val totalCoins: Int,
    val playTimeMinutes: Int,
    val streakDay: Int, // 1..7
    val canClaimToday: Boolean,
    val lastClaimDate: String
)

/**
 * Local persisted 7-day Daily Sign-In Rewards tracker (coins & demo cloud play time).
 * Uses device calendar dates so each daily reward can be claimed once per day.
 */
object DailyRewardsManager {
    private const val PREFS_NAME = "play_verse_daily_rewards"
    private const val KEY_COINS = "total_coins"
    private const val KEY_PLAY_MINUTES = "play_minutes"
    private const val KEY_STREAK_DAY = "streak_day"
    private const val KEY_LAST_CLAIM = "last_claim_date"

    val tiers: List<DailyRewardTier> = listOf(
        DailyRewardTier(1, 100, 30),
        DailyRewardTier(2, 150, 45),
        DailyRewardTier(3, 200, 60),
        DailyRewardTier(4, 250, 60),
        DailyRewardTier(5, 350, 90),
        DailyRewardTier(6, 500, 120),
        DailyRewardTier(7, 1000, 180)
    )

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun load(context: Context): DailyRewardState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = todayKey()
        val last = prefs.getString(KEY_LAST_CLAIM, "").orEmpty()
        val rawStreak = prefs.getInt(KEY_STREAK_DAY, 0)
        val effectiveStreak = when {
            last == today -> rawStreak.coerceIn(1, 7)
            last == yesterdayKey() -> ((rawStreak % 7) + 1).coerceIn(1, 7)
            else -> 1
        }
        return DailyRewardState(
            totalCoins = prefs.getInt(KEY_COINS, 0),
            playTimeMinutes = prefs.getInt(KEY_PLAY_MINUTES, 0),
            streakDay = effectiveStreak,
            canClaimToday = last != today,
            lastClaimDate = last
        )
    }

    fun claimToday(context: Context): Pair<DailyRewardState, DailyRewardTier?> {
        val current = load(context)
        if (!current.canClaimToday) return current to null
        val tier = tiers[(current.streakDay - 1).coerceIn(0, tiers.lastIndex)]
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val newCoins = current.totalCoins + tier.coins
        val newMinutes = current.playTimeMinutes + tier.playMinutes
        val today = todayKey()
        prefs.edit()
            .putInt(KEY_COINS, newCoins)
            .putInt(KEY_PLAY_MINUTES, newMinutes)
            .putInt(KEY_STREAK_DAY, current.streakDay)
            .putString(KEY_LAST_CLAIM, today)
            .apply()
        return DailyRewardState(
            totalCoins = newCoins,
            playTimeMinutes = newMinutes,
            streakDay = current.streakDay,
            canClaimToday = false,
            lastClaimDate = today
        ) to tier
    }

    fun formatPlayTime(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return if (h > 0) "${h}h ${m}m" else "${m}m"
    }
}
