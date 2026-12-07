package com.example.carecirclechildapp.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.carecirclechildapp.Activities.ManualLockScreen
import com.example.carecirclechildapp.utils.FirestoreUtils
import com.example.carecirclechildapp.utils.PreferenceHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class ManualLockService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private val lockCheckInterval = 100L
    private lateinit var parentId: String
    private lateinit var childName: String
    private var isAlertSent = false
    private var parentIdFetched = false
    private var childNameFetched = false
    private var isLockScreenActive = false
    private var lockListener: ListenerRegistration? = null

    override fun onCreate() {
        super.onCreate()
        Log.d("ManualLockService", "Service started")
        startForegroundService()
        FirestoreUtils.getParent {
            parentId = it
            parentIdFetched = true
            maybeStartObserving()
        }
        FirestoreUtils.getChildName {
            childName = it
            childNameFetched = true
            maybeStartObserving()
        }
    }

    private fun maybeStartObserving() {
        if (parentIdFetched && childNameFetched) {
            observeLockStatus()
        }
    }

    // Periodically bring lock screen to front if still active
    private val lockScreenReloader = object : Runnable {
        override fun run() {
            if (PreferenceHelper.isManualLockScreenVisible()) {
                showLockScreen()
                handler.postDelayed(this, lockCheckInterval)
            }
        }
    }

    private fun sendLockAlert() {
        FirestoreUtils.sendAlertToFirebase(
            parentId,
            FirebaseAuth.getInstance().currentUser!!.uid,
            "Manual Lock Screen",
            "Child's $childName screen has been manually locked",
            ""
        )
    }

    private fun observeLockStatus() {
        val childId = FirebaseAuth.getInstance().currentUser!!.uid
        lockListener = FirebaseFirestore.getInstance()
            .collection("children_data")
            .document(childId)
            .collection("settings")
            .document("device")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("ManualLockService", "Error checking lock status", error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val lockScreen = snapshot.getBoolean("lockScreen") ?: false
                    Log.d("ManualLockService", "lockScreen: $lockScreen")
                    if (lockScreen && !isLockScreenActive) {
                        if (!isAlertSent) {
                            sendLockAlert()
                            isAlertSent = true
                        }
                        showLockScreen()
                        handler.post(lockScreenReloader)
                        isLockScreenActive = true
                    } else if (!lockScreen && isLockScreenActive) {
                        isAlertSent = false
                        dismissLockScreen()
                        handler.removeCallbacks(lockScreenReloader)
                        isLockScreenActive = false
                    }
                }
            }
    }

    private fun showLockScreen() {
        val intent = Intent(this, ManualLockScreen::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
            )
        }
        if (!PreferenceHelper.isManualLockScreenVisible()) {
            PreferenceHelper.setManualLockScreenVisible(true)
        }
        startActivity(intent)
    }

    private fun dismissLockScreen() {
        PreferenceHelper.setManualLockScreenVisible(false)
        val intent = Intent("com.example.carecirclechildapp.ACTION_UNLOCK")
        sendBroadcast(intent)
    }

    private fun startForegroundService() {
        val channelId = "manual_lock_monitor_channel"
        val channelName = "Manual Lock Monitor Service"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_MIN
            )
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Monitoring Manual Lock Status")
            .setContentText("CareCircle manual lock screen is active")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setOngoing(true)
            .build()

        startForeground(106, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        lockListener?.remove()
        handler.removeCallbacks(lockScreenReloader)
        Log.d("ManualLockService", "Service destroyed")
    }

    override fun onBind(intent: Intent?): IBinder? = null
}