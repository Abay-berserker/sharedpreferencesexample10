package com.example.sharedpreferencesexample

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

class MainActivity : AppCompatActivity() {

    private lateinit var regularPreferences: SharedPreferences
    private lateinit var encryptedPreferences: SharedPreferences

    private lateinit var editTextName: EditText
    private lateinit var editTextToken: EditText
    private lateinit var textViewName: TextView
    private lateinit var textViewToken: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize SharedPreferences
        initializePreferences()

        // Initialize UI components
        initializeUI()

        // Load saved data
        displaySavedData()
    }

    private fun initializePreferences() {
        // Regular SharedPreferences
        regularPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE)

        // Encrypted SharedPreferences
        try {
            val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
            encryptedPreferences = EncryptedSharedPreferences.create(
                "secure_prefs",
                masterKeyAlias,
                applicationContext,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error initializing encrypted storage", Toast.LENGTH_SHORT).show()
        }
    }

    private fun initializeUI() {
        editTextName = findViewById(R.id.editTextName)
        editTextToken = findViewById(R.id.editTextToken)
        textViewName = findViewById(R.id.textViewName)
        textViewToken = findViewById(R.id.textViewToken)

        val buttonSave: Button = findViewById(R.id.buttonSave)
        val buttonSaveToken: Button = findViewById(R.id.buttonSaveToken)
        val buttonClear: Button = findViewById(R.id.buttonClear)
        val buttonShowAll: Button = findViewById(R.id.buttonShowAll)

        // Button click listeners
        buttonSave.setOnClickListener {
            saveName()
        }

        buttonSaveToken.setOnClickListener {
            saveToken()
        }

        buttonClear.setOnClickListener {
            clearAllData()
        }

        buttonShowAll.setOnClickListener {
            showAllData()
        }
    }

    private fun saveName() {
        val name = editTextName.text.toString().trim()
        if (name.isNotEmpty()) {
            val editor = regularPreferences.edit()
            editor.putString("username", name)
            editor.apply()
            displaySavedName()
            Toast.makeText(this, "Name saved successfully!", Toast.LENGTH_SHORT).show()
            editTextName.text.clear()
        } else {
            Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveToken() {
        val token = editTextToken.text.toString().trim()
        if (token.isNotEmpty()) {
            try {
                val editor = encryptedPreferences.edit()
                editor.putString("auth_token", token)
                editor.apply()
                displaySavedToken()
                Toast.makeText(this, "Token saved securely!", Toast.LENGTH_SHORT).show()
                editTextToken.text.clear()
            } catch (e: Exception) {
                Toast.makeText(this, "Error saving token: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Please enter a token", Toast.LENGTH_SHORT).show()
        }
    }

    private fun displaySavedData() {
        displaySavedName()
        displaySavedToken()
    }

    private fun displaySavedName() {
        val name = regularPreferences.getString("username", "No name saved")
        textViewName.text = "Saved name: $name"
    }

    private fun displaySavedToken() {
        try {
            val token = encryptedPreferences.getString("auth_token", "No token saved")
            // Mask token for security
            val maskedToken = if (token != null && token != "No token saved") {
                "Token: ${token.take(4)}****${token.takeLast(4)}"
            } else {
                "Token: $token"
            }
            textViewToken.text = maskedToken
        } catch (e: Exception) {
            textViewToken.text = "Error loading token"
        }
    }

    private fun clearAllData() {
        // Clear regular preferences
        val regularEditor = regularPreferences.edit()
        regularEditor.clear()
        regularEditor.apply()

        // Clear encrypted preferences
        try {
            val encryptedEditor = encryptedPreferences.edit()
            encryptedEditor.clear()
            encryptedEditor.apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        displaySavedData()
        Toast.makeText(this, "All data cleared!", Toast.LENGTH_SHORT).show()
    }

    private fun showAllData() {
        val regularData = """
            Regular Preferences:
            Username: ${regularPreferences.getString("username", "Not set")}
        """.trimIndent()

        val encryptedData = """
            Encrypted Preferences:
            Token: ${try {
            val token = encryptedPreferences.getString("auth_token", "Not set")
            if (token != null && token != "Not set") "${token.take(4)}****${token.takeLast(4)}" else token
        } catch (e: Exception) { "Error reading" }}
        """.trimIndent()

        val message = "$regularData\n\n$encryptedData"
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}