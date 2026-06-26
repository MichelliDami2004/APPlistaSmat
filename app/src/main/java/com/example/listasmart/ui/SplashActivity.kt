package com.example.listasmart.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.listasmart.R
import com.example.listasmart.data.SessionManager

class SplashActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private val navigate = Runnable { goToDestination() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        handler.postDelayed(navigate, SPLASH_DURATION_MS)
    }

    override fun onDestroy() {
        handler.removeCallbacks(navigate)
        super.onDestroy()
    }

    private fun goToDestination() {
        val destination = SplashRouter.destination(SessionManager(this).isLoggedIn())
        val target = when (destination) {
            SplashRouter.Destination.LOGIN -> LoginActivity::class.java
            SplashRouter.Destination.HOME -> HomeActivity::class.java
        }
        startActivity(Intent(this, target))
        finish()
    }

    private companion object {
        const val SPLASH_DURATION_MS = 1600L
    }
}
