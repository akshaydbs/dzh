package com.example.dzh

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.TextView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        updateAuthCode()
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        updateAuthCode()
    }

    private fun updateAuthCode() {
        val decryptedTextView = findViewById<TextView>(R.id.decryptedTextView)
        val statusTextView = findViewById<TextView>(R.id.statusTextView)
        val challengeTextView = findViewById<TextView>(R.id.challengeTextView)
        val encryptedTextView = findViewById<TextView>(R.id.encryptedTextView)

        val challenge = ChallengeService.currentChallenge
        val authCode = ChallengeService.decryptedAuthCode
        val encryptedCode = ChallengeService.lastEncryptedAuthCode
        
        challengeTextView?.text = challenge ?: getString(R.string.waiting_challenge)
        encryptedTextView?.text = encryptedCode ?: getString(R.string.na)

        if (authCode == null) {
            decryptedTextView?.text = getString(R.string.waiting_handshake)
            statusTextView?.text = getString(R.string.status_locked)
            return
        }

        decryptedTextView?.text = authCode
        statusTextView?.text = getString(R.string.status_ready_backend)
        android.util.Log.d("DZH_Main", "Ready to login with Challenge: $challenge and AuthCode: $authCode")
    }
}
