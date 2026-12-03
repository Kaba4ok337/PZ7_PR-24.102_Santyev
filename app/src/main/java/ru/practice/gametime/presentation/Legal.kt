package ru.practice.gametime.presentation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.File

private val PrivacyText = listOf(
    "Privacy Policy",
    "GaameTime teaching demo",
    "",
    "The demo server stores the account name, username,",
    "email address and phone number provided at registration.",
    "Passwords are stored as salted hashes in the demo database.",
    "",
    "Scheduled games and their details are stored on the server.",
    "The app stores the session key and the last open screen",
    "on the device to restore the previous session.",
    "",
    "Use sample details in this classroom demo.",
    "Contact the operator of the demo server to remove its records.",
)

@Composable
internal fun LegalScreen(privacy: Boolean, onBack: () -> Unit) {
    PageWidth {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
            TextButton(onBack) { Text("← Back") }
            if (privacy) {
                val context = LocalContext.current
                val rendered = remember(context) { runCatching { renderPrivacyPdf(context) }.getOrNull() }
                if (rendered != null) {
                    Image(
                        rendered.asImageBitmap(),
                        "Privacy Policy PDF. " + PrivacyText.joinToString(" "),
                        Modifier.fillMaxWidth(),
                    )
                } else {
                    PrivacyText.filter(String::isNotBlank).forEach { line ->
                        Text(line, Modifier.padding(vertical = 3.dp))
                    }
                }
            } else {
                Text("User Agreement", color = Pink, style = MaterialTheme.typography.headlineSmall)
                Text(
                    "GaameTime is a classroom demo for scheduling games. Use sample account details. " +
                        "Publish only event information that you have permission to share. " +
                        "The demo does not process payments or award prizes.",
                    Modifier.padding(top = 16.dp),
                )
            }
        }
    }
}

private fun renderPrivacyPdf(context: Context): Bitmap {
    val file = File(context.cacheDir, "privacy-policy.pdf")
    val document = PdfDocument()
    try {
        val page = document.startPage(PdfDocument.PageInfo.Builder(595, 400, 1).create())
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 15f }
        PrivacyText.forEachIndexed { index, line ->
            paint.textSize = if (index == 0) 24f else 15f
            page.canvas.drawText(line, 36f, 42f + index * 23f, paint)
        }
        document.finishPage(page)
        file.outputStream().use(document::writeTo)
    } finally {
        document.close()
    }
    return PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)).use { renderer ->
        renderer.openPage(0).use { page ->
            Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888).apply {
                eraseColor(android.graphics.Color.WHITE)
                page.render(this, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            }
        }
    }
}
