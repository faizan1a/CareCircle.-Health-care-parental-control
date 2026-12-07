package com.example.carecirclechildapp.Activities

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.TextView
import android.window.OnBackInvokedDispatcher
import androidx.activity.OnBackPressedCallback
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.example.carecirclechildapp.databinding.ActivityLockScreenBinding
import com.example.carecirclechildapp.utils.PreferenceHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.Calendar

class LockScreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLockScreenBinding
    private lateinit var minutesLeft : TextView
    private lateinit var secondsLeft : TextView
    private var countDownTimer : CountDownTimer? =null
    private val childId by lazy { FirebaseAuth.getInstance().currentUser!!.uid }
    private var scheduleListener: ListenerRegistration? = null

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PreferenceHelper.setLockScreenVisible(true)

        binding = ActivityLockScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // Make activity full screen
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            ,
            WindowManager.LayoutParams.FLAG_FULLSCREEN or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )


        hideSystemUI()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Do nothing
            }
        })

        setDisableBackGesture(true)
         minutesLeft = binding.minutesLeft
         secondsLeft = binding.secondsLeft

        listenForScheduleChanges()

        val unlockReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                finish()
            }
        }
        registerReceiver(unlockReceiver, IntentFilter("com.carecircle.UNLOCK_SCREEN"),RECEIVER_EXPORTED)



    }

    private fun listenForScheduleChanges() {
        val docRef = FirebaseFirestore.getInstance()
            .collection("children_data")
            .document(childId)
            .collection("settings")
            .document("device")

        scheduleListener = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("LockScreenActivity", "Schedule listen failed", error)
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                val schedule = snapshot.get("schedule") as? Map<*, *>
                val startTimeStr = schedule?.get("start")?.toString()
                val endTimeStr = schedule?.get("end")?.toString()

                if (!startTimeStr.isNullOrEmpty() && !endTimeStr.isNullOrEmpty()) {
                    val unlockTime = calculateNextUnlockTime(startTimeStr, endTimeStr)
                    startCountdown(unlockTime)
                }
            }
        }
    }

    private fun calculateNextUnlockTime(startTimeStr: String, endTimeStr: String): Long {
        val now = System.currentTimeMillis()
        val startMillis = getTodayMillisFromTime(startTimeStr)
        val endMillis = getTodayMillisFromTime(endTimeStr)

        return when {
            now < startMillis -> startMillis // Before today's allowed start
            now >= endMillis -> startMillis + 24 * 60 * 60 * 1000 // After today's allowed end
            else -> now // Inside allowed time (shouldn't be locked, but fallback)
        }
    }

    private fun getTodayMillisFromTime(timeStr: String): Long {
        val parts = timeStr.split(":")
        val hour = parts[0].toIntOrNull() ?: 0
        val minute = parts[1].toIntOrNull() ?: 0

        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)

        return cal.timeInMillis
    }

    private fun startCountdown(unlockTimeMillis: Long) {
        val remainingMillis = unlockTimeMillis - System.currentTimeMillis()
        countDownTimer?.cancel()

        if (remainingMillis > 0) {
            countDownTimer = object : CountDownTimer(remainingMillis, 1000) {
                @SuppressLint("DefaultLocale")
                override fun onTick(millisUntilFinished: Long) {
                    val hours = millisUntilFinished/ (1000*60*60)
                    val minutes = (millisUntilFinished % (1000*60*60))/ (1000*60)
                    val seconds = (millisUntilFinished % (1000*60))/1000
                    binding.hoursLeft.text = String.format("%02d",hours)
                    minutesLeft.text = String.format("%02d", minutes)
                    secondsLeft.text = String.format("%02d", seconds)
                }

                override fun onFinish() {
                    finish() // Close when time arrives
                }
            }.start()
        } else {
            finish()
        }
    }
    private fun hideSystemUI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                    WindowManager.LayoutParams.FLAG_FULLSCREEN
                            or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                            or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                    )
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        moveToFront()
    }

    override fun onPause() {
        super.onPause()
        // If still locked, immediately relaunch lock screen
        if (PreferenceHelper.isLockScreenVisible()) {
            bringBackLockScreen()
        }
    }

    private fun bringBackLockScreen() {
        val intent = Intent(this, LockScreenActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
            )
        }

        // Use slight delay to prevent rapid-fire relaunch
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(intent)
        }, 100)
    }

    private fun moveToFront() {
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        activityManager.appTasks?.forEach { it.moveToFront() }
    }

    override fun onDestroy() {
        super.onDestroy()
        PreferenceHelper.setLockScreenVisible(false)
    }

    // For Android 13+ (API 33+) to disable predictive back gesture
    private fun setDisableBackGesture(disable: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val dispatcher = onBackInvokedDispatcher
            dispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT
            ) { /* Do nothing */ }
        }
    }


}
