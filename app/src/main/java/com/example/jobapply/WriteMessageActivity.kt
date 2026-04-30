package com.example.jobapply

// ─────────────────────────────────────────────────────────────────────────────
// WriteMessageActivity.kt
// SCREEN 2 — User writes the role and cover letter.
// Tapping the FAB opens ShareActivity with all collected data.
// ─────────────────────────────────────────────────────────────────────────────

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class WriteMessageActivity : AppCompatActivity() {

    private lateinit var editRole:    TextInputEditText
    private lateinit var editMessage: TextInputEditText

    private var name  = ""
    private var phone = ""
    private var email = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_write_message)  // links to activity_write_message.xml

        // Read data sent by MainActivity
        name  = intent.getStringExtra("NAME")  ?: ""
        phone = intent.getStringExtra("PHONE") ?: ""
        email = intent.getStringExtra("EMAIL") ?: ""

        // Show greeting with the user's name
        findViewById<TextView>(R.id.tvGreeting).text = "Hi, $name 👋"

        editRole    = findViewById(R.id.editRole)
        editMessage = findViewById(R.id.editMessage)

        val fab = findViewById<ExtendedFloatingActionButton>(R.id.fab)
        fab.setOnClickListener { goToShare() }
    }

    private fun goToShare() {
        val role    = editRole.text.toString().trim()
        val message = editMessage.text.toString().trim()

        when {
            role.isEmpty()    -> { editRole.error    = "Required"; return }
            message.isEmpty() -> { editMessage.error = "Required"; return }
        }

        // Forward everything to ShareActivity
        val intent = Intent(this, ShareActivity::class.java).apply {
            putExtra("NAME",    name)
            putExtra("PHONE",   phone)
            putExtra("EMAIL",   email)
            putExtra("ROLE",    role)
            putExtra("MESSAGE", message)
        }
        startActivity(intent)
    }
}