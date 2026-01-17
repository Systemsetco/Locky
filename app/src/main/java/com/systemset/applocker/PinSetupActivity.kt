package com.systemset.applocker

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.systemset.applocker.databinding.ActivitySecuritySetupBinding

class PinSetupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySecuritySetupBinding
    private lateinit var pinManager: PinManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySecuritySetupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        pinManager = PinManager(this)

        binding.btnSave.setOnClickListener {
            val pin = binding.etPin.text.toString()
            val confirmPin = binding.etConfirmPin.text.toString()
            val ans1 = binding.etAnswer1.text.toString()
            val ans2 = binding.etAnswer2.text.toString()

            if (pin.length != 4) {
                Toast.makeText(this, "PIN must be 4 digits", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pin != confirmPin) {
                Toast.makeText(this, "PINs do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (ans1.isEmpty() || ans2.isEmpty()) {
                Toast.makeText(this, "Please answer all security questions", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Save everything
            pinManager.setPin(pin)
            pinManager.saveSecurityQuestions(
                "What is your first pet's name?", ans1,
                "What is your first school's name?", ans2
            )

            Toast.makeText(this, "Security setup complete", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
