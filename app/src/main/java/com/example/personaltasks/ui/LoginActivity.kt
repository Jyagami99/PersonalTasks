package com.example.personaltasks.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.personaltasks.R
import com.example.personaltasks.auth.AuthManager

class LoginActivity : AppCompatActivity() {
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var registerButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        emailInput = findViewById(R.id.inputEmail)
        passwordInput = findViewById(R.id.inputPassword)
        loginButton = findViewById(R.id.btnLogin)
        registerButton = findViewById(R.id.btnRegister)

        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()
            if (email.isBlank() || password.isBlank()) {
                Toast.makeText(this, R.string.credentials_required, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            setButtonsEnabled(false)
            AuthManager.login(email, password) { success, error ->
                setButtonsEnabled(true)
                if (success) openMainScreen()
                else Toast.makeText(this, error ?: getString(R.string.error), Toast.LENGTH_LONG).show()
            }
        }

        registerButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()
            if (email.isBlank() || password.isBlank()) {
                Toast.makeText(this, R.string.credentials_required, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            setButtonsEnabled(false)
            AuthManager.register(email, password) { success, error ->
                setButtonsEnabled(true)
                if (success) {
                    Toast.makeText(this, R.string.user_registered, Toast.LENGTH_SHORT).show()
                    openMainScreen()
                } else {
                    Toast.makeText(this, error ?: getString(R.string.error), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (AuthManager.isUserLoggedIn()) openMainScreen()
    }

    private fun setButtonsEnabled(enabled: Boolean) {
        loginButton.isEnabled = enabled
        registerButton.isEnabled = enabled
    }

    private fun openMainScreen() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
