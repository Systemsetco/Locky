package com.systemset.applocker

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.systemset.applocker.databinding.ActivityLockBinding

class LockActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLockBinding
    private lateinit var pinManager: PinManager
    private var targetPackage: String? = null
    private var inputPin = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        pinManager = PinManager(this)
        targetPackage = intent.getStringExtra("TARGET_PACKAGE")

        setupKeypad()
    }

    private fun setupKeypad() {
        val listener = View.OnClickListener { v ->
            val digit = v.tag.toString()
            if (inputPin.length < 4) {
                inputPin += digit
                updatePinView()
                if (inputPin.length == 4) {
                    verifyPin()
                }
            }
        }

        binding.btn0.setOnClickListener(listener)
        binding.btn1.setOnClickListener(listener)
        binding.btn2.setOnClickListener(listener)
        binding.btn3.setOnClickListener(listener)
        binding.btn4.setOnClickListener(listener)
        binding.btn5.setOnClickListener(listener)
        binding.btn6.setOnClickListener(listener)
        binding.btn7.setOnClickListener(listener)
        binding.btn8.setOnClickListener(listener)
        binding.btn9.setOnClickListener(listener)

        binding.btnDelete.setOnClickListener {
            if (inputPin.isNotEmpty()) {
                inputPin = inputPin.dropLast(1)
                updatePinView()
            }
        }

        binding.btnForgot.setOnClickListener {
            val intent = Intent(this, ResetPinActivity::class.java)
            startActivity(intent)
        }
    }

    private fun updatePinView() {
        val dots = listOf(binding.dot1, binding.dot2, binding.dot3, binding.dot4)
        dots.forEachIndexed { index, view ->
            if (index < inputPin.length) {
                view.alpha = 1.0f
                view.scaleX = 1.2f
                view.scaleY = 1.2f
            } else {
                view.alpha = 0.3f
                view.scaleX = 1.0f
                view.scaleY = 1.0f
            }
        }
    }

    private fun verifyPin() {
        if (pinManager.verifyPin(inputPin)) {
            finish()
        } else {
            Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show()
            inputPin = ""
            updatePinView()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Prevent dismissal via back button
        // Move to home instead to stop access to the locked app
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        finish()
    }
}
