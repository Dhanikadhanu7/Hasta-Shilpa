package com.example.hastashilpa

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            val startDestination = if (FirebaseAuth.getInstance().currentUser != null) {
                R.id.homeFragment
            } else {
                R.id.loginFragment
            }
            startActivity(
                Intent(this, MainActivity::class.java)
                    .putExtra(MainActivity.EXTRA_START_DESTINATION_ID, startDestination),
            )
            finish()
        }, 2000)
    }
}