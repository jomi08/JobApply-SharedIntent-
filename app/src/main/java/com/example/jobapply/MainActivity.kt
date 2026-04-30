package com.example.jobapply

// ─────────────────────────────────────────────────────────────────────────────
// MainActivity.kt
// SCREEN 1 — User enters Name, Phone Number and Email.
// Tapping the FAB validates the fields and opens WriteMessageActivity.
// ─────────────────────────────────────────────────────────────────────────────

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var editName:  TextInputEditText
    private lateinit var editPhone: TextInputEditText
    private lateinit var editEmail: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)          // links to activity_main.xml

        editName  = findViewById(R.id.editName)
        editPhone = findViewById(R.id.editPhone)
        editEmail = findViewById(R.id.editEmail)

        val fab = findViewById<ExtendedFloatingActionButton>(R.id.fab)
        fab.setOnClickListener { goToWriteMessage() }
    }

    private fun goToWriteMessage() {
        val name  = editName.text.toString().trim()
        val phone = editPhone.text.toString().trim()
        val email = editEmail.text.toString().trim()

        // Show an error on whichever field is empty and stop
        when {
            name.isEmpty()  -> { editName.error  = "Required"; return }
            phone.isEmpty() -> { editPhone.error = "Required"; return }
            email.isEmpty() -> { editEmail.error = "Required"; return }
        }

        // Pass all three values to the next screen using Intent extras
        val intent = Intent(this, WriteMessageActivity::class.java).apply {
            putExtra("NAME",  name)
            putExtra("PHONE", phone)
            putExtra("EMAIL", email)
        }
        startActivity(intent)
    }
}