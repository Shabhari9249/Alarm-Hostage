package com.example.alarmhostage

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.core.content.FileProvider
import java.io.File

class ShareSelfieActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val raw = intent.getStringExtra("selfieUri")
        if (raw.isNullOrBlank()) {
            finish()
            return
        }
        val uri = Uri.parse(raw)
        // The user chooses the destination and confirms sharing in Android's Sharesheet.
        val share = Intent(Intent.ACTION_SEND).apply {
            type = contentResolver.getType(uri) ?: "image/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "I snoozed my Alarm Hostage alarm. You have permission to roast me 😅")
            clipData = android.content.ClipData.newUri(contentResolver, "Approved selfie", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(share, "Choose your friends' group"))
        finish()
    }
}
