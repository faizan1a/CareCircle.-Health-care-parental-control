package com.example.carecirclechildapp.services

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.example.carecirclechildapp.utils.FirestoreUtils.getParent
import com.example.carecirclechildapp.utils.FirestoreUtils.getChildName
import com.example.carecirclechildapp.utils.FirestoreUtils.sendAlertToFirebase
import com.example.carecirclechildapp.utils.FirestoreUtils.getChildId

class UninstallDetectService : AccessibilityService() {

    private val TAG = "UninstallDetectService"
    private val childPackageName = "com.example.carecirclechildapp"
    private val appName = "CareCircleChildApp"

    companion object {
        var isServiceRunning: Boolean = false
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        isServiceRunning = true
        val info = AccessibilityServiceInfo().apply {
            eventTypes =
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            notificationTimeout = 100
            flags =
                AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        }
        serviceInfo = info
        Log.d(TAG, "Accessibility Service Connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val packageName = event.packageName?.toString() ?: return
        val text = event.text.joinToString(" ").lowercase()

        // Step 1: Detect uninstall screen
        val uninstallRelated =
            text.contains("uninstall") || text.contains("remove") || text.contains("app info")

        if (uninstallRelated) {
            Log.d(TAG, "Potential uninstall detected from $packageName text=$text")

            // Step 2: Restrict only to our app uninstall
            if (text.contains(childPackageName) || text.contains(appName.lowercase())) {
                Log.d(TAG, "Confirmed uninstall attempt for CareCircle Child App")
                handleUninstallAttempt()
            }
        }
    }

    override fun onInterrupt() {
        Log.d(TAG, "Accessibility Service Interrupted")
    }

    override fun onUnbind(intent: Intent?): Boolean {
        isServiceRunning = false
        return super.onUnbind(intent)
    }

    private fun handleUninstallAttempt() {
        val childId = getChildId() ?: return

        getParent { parentId ->
            getChildName { childName ->

                val uninstallMessage = "$childName tried to uninstall $appName"

                sendAlertToFirebase(
                    parentId = parentId,
                    childId = childId,
                    alertType = "Uninstall Attempt",
                    content = uninstallMessage,
                    packageName = childPackageName
                )

                Log.d(TAG, "Alert sent: $uninstallMessage")
            }
        }
    }
}
