package com.waka.comic.core.common

import java.util.Locale

object NumberFormatter {
    /** `999` → "999", `1234` → "1.2K", `1000` → "1K", `999_999` → "1M", `1_500_000` → "1.5M". */
    fun formatCompact(value: Int): String = when {
        value < 1_000 -> value.toString()
        value < 1_000_000 -> {
            val k = value / 1000.0
            if (k >= 999.95) {
                "1M"
            } else {
                String.format(Locale.US, "%.1fK", k).let {
                    if (it.endsWith(".0K")) it.dropLast(3) + "K" else it
                }
            }
        }

        else -> {
            val m = value / 1_000_000.0
            String.format(Locale.US, "%.1fM", m).let {
                if (it.endsWith(".0M")) it.dropLast(3) + "M" else it
            }
        }
    }
}