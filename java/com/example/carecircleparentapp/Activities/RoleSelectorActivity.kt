package com.example.carecircleparentapp.Activities

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.carecircleparentapp.R
import com.example.carecircleparentapp.databinding.ActivityRoleSelectorBinding
import com.example.carecircleparentapp.utils.PreferenceHelper



class RoleSelectorActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRoleSelectorBinding

    private val childAppName = "CareCircleChildApp"
    private val childAppPackageName = "com.example.carecirclechildapp"

    private lateinit var preferenceHelper: PreferenceHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preferenceHelper = PreferenceHelper(this)
        val selectedRole = preferenceHelper.getRole()

        if (selectedRole != null) {
            when (selectedRole) {
                "parent" -> {
                    startActivity(Intent(this, SplashScreenActivity::class.java))
                    finish()
                    return
                }
                "child" -> {
                    if (isAppInstalled(this, childAppPackageName)) {
                        val launchIntent = packageManager.getLaunchIntentForPackage(childAppPackageName)
                        Log.d("AppCheck", "onCreate: $launchIntent")
                        if (launchIntent != null) {
                            startActivity(launchIntent)
                            finish()
                            return
                        } else {
                            // fallback: open LoginActivity explicitly
                            try {
                                val explicitIntent = Intent()
                                explicitIntent.setClassName(
                                    childAppPackageName,
                                    "com.example.carecirclechildapp.Activities.LoginActivity"
                                )
                                startActivity(explicitIntent)
                                finish()
                                return
                            } catch (ex: Exception) {
                                Toast.makeText(this, "Unable to open Child App", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Log.d("AppCheck", "onCreate: ${isAppInstalled(this,childAppPackageName)}")
                        startActivity(Intent(this, ChildDownloadActivity::class.java))
                        finish()
                        return
                    }
                }
            }
        }


        // If no role is selected, show the role selector UI
        enableEdgeToEdge()
        binding = ActivityRoleSelectorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.parentTv.setOnClickListener {

            preferenceHelper.saveRole("parent")
            startActivity(Intent(this, SplashScreenActivity::class.java))
            finish()
        }

        binding.parentImage.setOnClickListener {

            preferenceHelper.saveRole("parent")
            startActivity(Intent(this, SplashScreenActivity::class.java))
            finish()
        }

        binding.childImage.setOnClickListener {

            preferenceHelper.saveRole("child")
            if (isAppInstalled(this, childAppPackageName)) {
                val launchIntent = packageManager.getLaunchIntentForPackage(childAppPackageName)
                if (launchIntent != null) {
                    startActivity(launchIntent)
                } else {
                    // fallback – launch LoginActivity explicitly
                    try {
                        val explicitIntent = Intent()
                        explicitIntent.setClassName(
                            childAppPackageName,
                            "com.example.carecirclechildapp.Activities.LoginActivity"
                        )
                        startActivity(explicitIntent)
                    } catch (ex: Exception) {
                        Toast.makeText(this, "Unable to open Child App", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                startActivity(Intent(this, ChildDownloadActivity::class.java))
            }

            finish()
        }

        binding.childrenTv.setOnClickListener {

            preferenceHelper.saveRole("child")
            if (isAppInstalled(this, childAppPackageName)) {

                val launchIntent = packageManager.getLaunchIntentForPackage(childAppPackageName)
                if (launchIntent != null) {
                    startActivity(launchIntent)
                } else {
                    // fallback – launch LoginActivity explicitly
                    try {
                        val explicitIntent = Intent()
                        explicitIntent.setClassName(
                            childAppPackageName,
                            "com.example.carecirclechildapp.Activities.LoginActivity"
                        )
                        startActivity(explicitIntent)
                    } catch (ex: Exception) {
                        Toast.makeText(this, "Unable to open Child App", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                startActivity(Intent(this, ChildDownloadActivity::class.java))
            }

            finish()
        }
    }

    private fun isAppInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getApplicationInfo(packageName, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            Log.d("AppCheck", "isAppInstalled: $e")
            false
        }
    }



}