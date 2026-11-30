package com.challenge.timer

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.os.SystemClock
import java.time.LocalDateTime

/**
 * Best-effort screen guard. It only presses Back when a Shorts/Reels tab is
 * explicitly exposed as selected by the target app's accessibility tree.
 * App UI changes can make these labels unavailable; this is not tamper-proof.
 */
class DistractionShieldService : AccessibilityService() {
    private var lastBackAt = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !isChallengeWindow()) return
        val pkg = event.packageName?.toString() ?: return
        val root = rootInActiveWindow ?: return

        val blockShorts = pkg == "com.google.android.youtube" && hasSelectedLabel(root, setOf("shorts"))
        val blockReels = pkg == "com.instagram.android" && hasSelectedLabel(root, setOf("reels"))
        val blockWebsite = isBrowser(pkg) && containsBlockedDomain(root)

        if (blockShorts || blockReels || blockWebsite) {
            val now = SystemClock.elapsedRealtime()
            if (now - lastBackAt > 1800) {
                lastBackAt = now
                performGlobalAction(GLOBAL_ACTION_BACK)
            }
        }
    }

    private fun isChallengeWindow(): Boolean {
        val now = LocalDateTime.now()
        val start = LocalDateTime.of(now.year, 12, 1, 0, 0)
        val end = LocalDateTime.of(now.year, 12, 31, 23, 59, 59)
        return !now.isBefore(start) && !now.isAfter(end)
    }

    private fun hasSelectedLabel(root: AccessibilityNodeInfo, labels: Set<String>): Boolean {
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        var visited = 0
        while (queue.isNotEmpty() && visited < 500) {
            val node = queue.removeFirst()
            visited++
            val text = node.text?.toString()?.trim()?.lowercase()
            val desc = node.contentDescription?.toString()?.trim()?.lowercase()
            if ((text in labels || desc in labels) && node.isSelected) return true
            for (i in 0 until node.childCount) node.getChild(i)?.let { queue.add(it) }
        }
        return false
    }

    private fun isBrowser(pkg: String): Boolean = pkg in setOf(
        "com.android.chrome",
        "com.opera.browser",
        "com.sec.android.app.sbrowser",
        "com.microsoft.emmx",
        "org.mozilla.firefox"
    )

    private fun containsBlockedDomain(root: AccessibilityNodeInfo): Boolean {
        val raw = getSharedPreferences("shield", MODE_PRIVATE).getString("domains", "") ?: return false
        val domains = raw.split(',', '\n').map { it.trim().lowercase().removePrefix("https://").removePrefix("http://").removePrefix("www.") }.filter { it.isNotBlank() }
        if (domains.isEmpty()) return false
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        var visited = 0
        while (queue.isNotEmpty() && visited < 500) {
            val node = queue.removeFirst()
            visited++
            val value = (node.text?.toString() ?: node.contentDescription?.toString() ?: "").lowercase()
            if (domains.any { domain -> value.contains(domain) }) return true
            for (i in 0 until node.childCount) node.getChild(i)?.let { queue.add(it) }
        }
        return false
    }

    override fun onInterrupt() = Unit
}