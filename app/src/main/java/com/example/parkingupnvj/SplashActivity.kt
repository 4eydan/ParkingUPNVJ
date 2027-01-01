package com.example.parkingupnvj

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    companion object {
        private const val SPLASH_DELAY_MS = 900L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        findViewById<android.view.View>(R.id.brandLogo).reveal(dy = 0, scale = 0.74f)

        // Siapkan notification channel sejak awal aplikasi dibuka
        NotificationHelper.createNotificationChannel(this)

        lifecycleScope.launch {
            delay(SPLASH_DELAY_MS)
            if (!isFinishing && !isDestroyed) navigateToMain()
        }
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
