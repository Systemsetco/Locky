package com.systemset.applocker

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.systemset.applocker.databinding.ActivityResetPinBinding

class ResetPinActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResetPinBinding
    private lateinit var pinManager: PinManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetPinBinding.inflate(layoutInflater)
        setContentView(binding.root)

        pinManager = PinManager(this)

        binding.tvQuestion1.text = "Q1: What is your first pet's name?"
        binding.tvQuestion2.text = "Q2: What is your first school's name?"

        binding.btnVerify.setOnClickListener {
            val ans1 = binding.etAns1.text.toString()
            val ans2 = binding.etAns2.text.toString()

            if (ans1.isEmpty() || ans2.isEmpty()) {
                Toast.makeText(this, "Please answer both questions", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pinManager.verifySecurityAnswers(ans1, ans2)) {
                // Reset PIN (clear it so user has to setup again)
                pinManager.setPin("") 
                Toast.makeText(this, "Security verified. Please set a new PIN.", Toast.LENGTH_LONG).show()
                // Redirect to setup
                val intent = android.content.Intent(this, PinSetupActivity::class.java)
                intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Incorrect answers", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
