package com.example.autoreply.service

import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.autoreply.MainActivity
import java.util.concurrent.ConcurrentHashMap

class AutoReplyListenerService : NotificationListenerService() {

    companion object {
        private const val TAG = "AutoReplyService"
        private const val REPLY_COOLDOWN_MS = 60_000L

        private val SUPPORTED_PACKAGES = setOf(
            "com.whatsapp",
            "com.whatsapp.w4b",
            "org.telegram.messenger",
            "com.facebook.orca",
            "com.google.android.apps.messaging"
        )
    }

    private val lastRepliedMap = ConcurrentHashMap<String, Long>()

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName !in SUPPORTED_PACKAGES) return
        if (sbn.isOngoing) return

        val notification = sbn.notification ?: return
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        val prefs = getSharedPreferences("auto_reply_settings", MODE_PRIVATE)
        if (!prefs.getBoolean("enabled", false)) return

        val replyText = prefs.getString("reply_text", null)?.trim()
            ?.takeIf { it.isNotEmpty() } ?: return

        val extras = notification.extras ?: return
        val sender = extras.getCharSequence(Notification.EXTRA_TITLE)
            ?.toString()?.trim().orEmpty()
        val incoming = extras.getCharSequence(Notification.EXTRA_TEXT)
            ?.toString()?.trim().orEmpty()

        if (sender.isBlank() || incoming.isBlank()) return
        if (sbn.packageName == packageName) return

        val key = "${sbn.packageName}:$sender"
        val now = System.currentTimeMillis()
        val last = lastRepliedMap[key] ?: 0L
        if (now - last < REPLY_COOLDOWN_MS) return

        val target = findReplyAction(notification) ?: return
        if (sendReply(target.action, target.remoteInput, replyText)) {
            lastRepliedMap[key] = now
            Log.i(TAG, "Reply submitted for $sender in ${sbn.packageName}")
        }
    }

    private data class ReplyTarget(
        val action: Notification.Action,
        val remoteInput: RemoteInput
    )

    private fun findReplyAction(notification: Notification): ReplyTarget? {
        val actions = notification.actions ?: return null
        for (action in actions) {
            val inputs = action.remoteInputs ?: continue
            for (input in inputs) {
                if (input.allowFreeFormInput) return ReplyTarget(action, input)
            }
        }
        return null
    }

    private fun sendReply(
        action: Notification.Action,
        remoteInput: RemoteInput,
        replyText: String
    ): Boolean {
        return try {
            val fillInIntent = Intent()
            val results = Bundle().apply {
                putCharSequence(remoteInput.resultKey, replyText)
            }
            RemoteInput.addResultsToIntent(arrayOf(remoteInput), fillInIntent, results)
            action.actionIntent.send(this, 0, fillInIntent)
            true
        } catch (e: PendingIntent.CanceledException) {
            Log.e(TAG, "Reply action was cancelled", e)
            false
        } catch (e: Exception) {
            Log.e(TAG, "Could not submit reply", e)
            false
        }
    }
}
