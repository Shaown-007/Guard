package com.example.tapguard

import android.content.Context
import android.view.View
import android.content.SharedPreferences

/**
 * TapGuard
 * --------
 * Ignores repeated/rapid taps on a View within a configurable time window
 * (0.01s - 0.10s, i.e. 10ms - 100ms).
 *
 * Usage:
 *   button.setGuardedClickListener(this) {
 *       // your normal click code here
 *   }
 *
 * The guard duration is read from SharedPreferences (set via the app's
 * settings slider) every time it is used, so changing the slider updates
 * every guarded button immediately.
 */

private const val PREFS_NAME = "tapguard_prefs"
private const val KEY_DURATION_MS = "ignore_duration_ms"
private const val DEFAULT_DURATION_MS = 30L // 0.03s default

object TapGuardSettings {

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Save duration in milliseconds (valid range: 10ms - 100ms). */
    fun setDurationMs(context: Context, durationMs: Long) {
        val clamped = durationMs.coerceIn(10L, 100L)
        prefs(context).edit().putLong(KEY_DURATION_MS, clamped).apply()
    }

    /** Get the currently configured duration in milliseconds. */
    fun getDurationMs(context: Context): Long =
        prefs(context).getLong(KEY_DURATION_MS, DEFAULT_DURATION_MS)

    /** Convenience: get duration formatted as seconds, e.g. "0.03". */
    fun getDurationSecondsLabel(context: Context): String {
        val ms = getDurationMs(context)
        return String.format("%.2f", ms / 1000.0)
    }
}

/**
 * Attach a click listener that automatically ignores taps which occur
 * before [TapGuardSettings]'s configured duration has passed since the
 * previous accepted tap.
 */
fun View.setGuardedClickListener(context: Context, onClick: (View) -> Unit) {
    var lastAcceptedTime = 0L
    setOnClickListener { view ->
        val now = System.currentTimeMillis()
        val durationMs = TapGuardSettings.getDurationMs(context)
        if (now - lastAcceptedTime >= durationMs) {
            lastAcceptedTime = now
            onClick(view)
        }
        // else: tap arrived too soon after the last one -> ignored
    }
}
