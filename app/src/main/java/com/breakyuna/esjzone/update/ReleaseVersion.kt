package com.breakyuna.esjzone.update

import java.math.BigInteger

/** Compare stable Release tags against the installed APK, never lexicographically. */
internal object ReleaseVersion {
    private val pattern = Regex(
        """^(?:beta[-_.]?)?[vV]?(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)(?:-([0-9A-Za-z-]+(?:\.[0-9A-Za-z-]+)*))?(?:\+[0-9A-Za-z-]+(?:\.[0-9A-Za-z-]+)*)?$""",
        RegexOption.IGNORE_CASE
    )

    fun isNewerStableRelease(tag: String, installed: String): Boolean {
        val latest = pattern.matchEntire(tag.trim()) ?: return false
        val current = pattern.matchEntire(installed.trim()) ?: return false
        if (latest.groupValues[4].isNotEmpty() || tag.contains("beta", ignoreCase = true)) return false
        for (index in 1..3) {
            val order = BigInteger(latest.groupValues[index])
                .compareTo(BigInteger(current.groupValues[index]))
            if (order != 0) return order > 0
        }
        return current.groupValues[4].isNotEmpty() || installed.contains("beta", ignoreCase = true)
    }

    fun isNewerForInstalledChannel(tag: String, installed: String): Boolean {
        val latest = pattern.matchEntire(tag.trim()) ?: return false
        val current = pattern.matchEntire(installed.trim()) ?: return false
        for (index in 1..3) {
            val order = BigInteger(latest.groupValues[index])
                .compareTo(BigInteger(current.groupValues[index]))
            if (order != 0) return order > 0
        }
        val next = latest.groupValues[4].split('.')
        val previous = current.groupValues[4].split('.')
        if (next.first().isEmpty() || previous.first().isEmpty()) return false
        for (index in 0 until minOf(next.size, previous.size)) {
            val left = next[index]
            val right = previous[index]
            val order = when {
                left.all(Char::isDigit) && right.all(Char::isDigit) -> BigInteger(left).compareTo(BigInteger(right))
                left.all(Char::isDigit) -> -1
                right.all(Char::isDigit) -> 1
                else -> left.compareTo(right)
            }
            if (order != 0) return order > 0
        }
        return next.size > previous.size
    }
}
