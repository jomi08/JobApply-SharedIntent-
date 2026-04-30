package com.example.jobapply

import android.content.Intent
import android.graphics.*
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ShareActivity : AppCompatActivity() {

    private var name    = ""
    private var phone   = ""
    private var email   = ""
    private var role    = ""
    private var message = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_share)

        name    = intent.getStringExtra("NAME")    ?: ""
        phone   = intent.getStringExtra("PHONE")   ?: ""
        email   = intent.getStringExtra("EMAIL")   ?: ""
        role    = intent.getStringExtra("ROLE")    ?: ""
        message = intent.getStringExtra("MESSAGE") ?: ""

        findViewById<TextView>(R.id.tvPreview).text =
            "👤  $name\n" +
                    "📱  $phone\n" +
                    "✉️  $email\n" +
                    "💼  $role\n\n" +
                    message

        findViewById<Button>(R.id.btnShareText).setOnClickListener  { shareAsText()  }
        findViewById<Button>(R.id.btnShareImage).setOnClickListener { shareAsImage() }
    }

    private fun shareAsText() {
        val content = buildString {
            appendLine("👤 $name")
            appendLine("📱 $phone")
            appendLine("✉️ $email")
            appendLine("💼 Applying for: $role")
            appendLine()
            appendLine(message)
            appendLine()
            append("— Sent via JobApply")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, content)
            putExtra(Intent.EXTRA_SUBJECT, "Application — $role")
        }
        startActivity(Intent.createChooser(intent, "Share text via..."))
    }

    private fun shareAsImage() {
        val bitmap = buildBitmap() ?: run {
            Toast.makeText(this, "Could not create image", Toast.LENGTH_SHORT).show()
            return
        }

        // MediaStore saves the bitmap to the gallery and returns a content:// URI
        // that every app on the phone can read — no FileProvider, no file_paths.xml,
        // no permission errors, and the share sheet shows ALL apps.
        @Suppress("DEPRECATION")
        val uriString = MediaStore.Images.Media.insertImage(
            contentResolver,
            bitmap,
            "JobApply_${System.currentTimeMillis()}",
            "Cover letter card"
        )

        if (uriString == null) {
            Toast.makeText(this, "Could not save image", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, Uri.parse(uriString))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "Share image via..."))
    }

    private fun buildBitmap(): Bitmap? {
        return try {
            val W = 1080
            val H = 1350

            val bitmap = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            canvas.drawColor(Color.WHITE)

            canvas.drawRect(0f, 0f, W.toFloat(), 24f,
                Paint().apply { color = Color.parseColor("#2563EB") })

            canvas.drawRoundRect(
                RectF(48f, 80f, (W - 48).toFloat(), (H - 80).toFloat()), 40f, 40f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F0F7FF") })

            canvas.drawText("JobApply", 110f, 175f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#2563EB")
                    textSize = 38f
                    isFakeBoldText = true })

            val div = Paint().apply { color = Color.parseColor("#BFDBFE"); strokeWidth = 2f }
            canvas.drawLine(110f, 200f, (W - 110).toFloat(), 200f, div)

            canvas.drawText(name, 110f, 305f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#1E293B")
                    textSize = 66f
                    isFakeBoldText = true })

            val info = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#475569"); textSize = 38f }
            canvas.drawText("📱  $phone", 110f, 372f, info)
            canvas.drawText("✉️  $email", 110f, 426f, info)

            canvas.drawRoundRect(RectF(110f, 456f, (W - 110).toFloat(), 514f), 14f, 14f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#DBEAFE") })
            canvas.drawText("💼  $role", 130f, 498f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#2563EB")
                    textSize = 34f
                    isFakeBoldText = true })

            canvas.drawLine(110f, 540f, (W - 110).toFloat(), 540f, div)

            val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#334155"); textSize = 35f }
            val maxW = W - 220f
            val lines = mutableListOf<String>()
            var cur = ""
            for (word in message.split(" ")) {
                val test = if (cur.isEmpty()) word else "$cur $word"
                if (body.measureText(test) <= maxW) cur = test
                else { if (cur.isNotEmpty()) lines.add(cur); cur = word }
            }
            if (cur.isNotEmpty()) lines.add(cur)

            var y = 596f
            for ((i, line) in lines.take(13).withIndex()) {
                canvas.drawText(
                    if (i == 12 && lines.size > 13) "$line…" else line,
                    110f, y, body)
                y += 52f
            }

            canvas.drawText("Shared via JobApply", 110f, (H - 110).toFloat(),
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#94A3B8"); textSize = 28f })

            bitmap
        } catch (e: Exception) { e.printStackTrace(); null }
    }
}