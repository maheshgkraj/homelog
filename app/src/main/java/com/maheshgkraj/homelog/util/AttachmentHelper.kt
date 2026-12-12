package com.maheshgkraj.homelog.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

object AttachmentHelper {
    private const val DIR_NAME = "receipts"
    private const val MAX_IMAGE_DIM = 1280

    fun saveAttachment(context: Context, uri: Uri): Result<String> {
        return runCatching {
            val mime = context.contentResolver.getType(uri) ?: ""
            val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
            val isPdf = mime.equals("application/pdf", ignoreCase = true) ||
                uri.toString().lowercase().endsWith(".pdf")
            val ext = if (isPdf) "pdf" else "jpg"
            val outFile = File(dir, "rec_${System.currentTimeMillis()}.$ext")

            if (isPdf) {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: error("Cannot open selected PDF")
            } else {
                val decoded = context.contentResolver.openInputStream(uri)?.use { input ->
                    BitmapFactory.decodeStream(input)
                } ?: error("Cannot decode selected image")

                val scaled = scaleDown(decoded, MAX_IMAGE_DIM)
                FileOutputStream(outFile).use { output ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 80, output)
                }
                if (scaled !== decoded) {
                    scaled.recycle()
                }
                decoded.recycle()
            }
            outFile.name
        }
    }

    fun openAttachment(context: Context, fileName: String): Result<Unit> {
        return runCatching {
            val file = File(File(context.filesDir, DIR_NAME), fileName)
            require(file.exists()) { "Attachment file not found" }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val mime = if (fileName.endsWith(".pdf", ignoreCase = true)) {
                "application/pdf"
            } else {
                "image/jpeg"
            }
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun deleteAttachment(context: Context, fileName: String?) {
        if (fileName.isNullOrBlank()) return
        runCatching {
            val file = File(File(context.filesDir, DIR_NAME), fileName)
            if (file.exists()) file.delete()
        }
    }

    private fun scaleDown(src: Bitmap, maxDim: Int): Bitmap {
        val longest = max(src.width, src.height)
        if (longest <= maxDim) return src
        val ratio = maxDim.toFloat() / longest.toFloat()
        val w = (src.width * ratio).toInt().coerceAtLeast(1)
        val h = (src.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, w, h, true)
    }
}
