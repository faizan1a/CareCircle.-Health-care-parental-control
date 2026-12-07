package com.example.carecircleparentapp.Activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.carecircleparentapp.R
import com.example.carecircleparentapp.databinding.ActivityChildDownloadBinding
import androidx.core.net.toUri

class ChildDownloadActivity : AppCompatActivity() {
    private val childLink = "https://github.com/Usamaa-AD/CareCircleChildApp/releases/tag/v1.0"
    private lateinit var binding: ActivityChildDownloadBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityChildDownloadBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.downloadButton.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, childLink.toUri())
            startActivity(intent)
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
            }
        })
    }
}
