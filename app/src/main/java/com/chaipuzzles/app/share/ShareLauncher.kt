package com.chaipuzzles.app.share

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast

object ShareLauncher {
    private const val WHATSAPP_PACKAGE = "com.whatsapp"
    private const val WHATSAPP_BUSINESS_PACKAGE = "com.whatsapp.w4b"

    fun shareToWhatsApp(context: Context, text: String) {
        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }

        val targetPackage = listOf(WHATSAPP_PACKAGE, WHATSAPP_BUSINESS_PACKAGE).firstOrNull { pkg ->
            isPackageAvailable(context, baseIntent, pkg)
        }

        try {
            if (targetPackage != null) {
                val direct = Intent(baseIntent).apply { `package` = targetPackage }
                context.startActivity(direct)
            } else {
                val chooser = Intent.createChooser(baseIntent, "Share puzzle result")
                context.startActivity(chooser)
            }
        } catch (_: ActivityNotFoundException) {
            copyToClipboard(context, text)
            Toast.makeText(context, "Copied result to clipboard", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyToClipboard(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Chai Puzzles Result", text))
        Toast.makeText(context, "Copied! Paste in WhatsApp", Toast.LENGTH_SHORT).show()
    }

    private fun isPackageAvailable(context: Context, baseIntent: Intent, pkg: String): Boolean {
        val check = Intent(baseIntent).apply { `package` = pkg }
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(
                check,
                PackageManager.ResolveInfoFlags.of(0L)
            ) != null
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveActivity(check, 0) != null
        }
    }
}
