package com.maheshgkraj.homelog.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.maheshgkraj.homelog.data.UtilityCategory
import com.maheshgkraj.homelog.data.UtilityEntry
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {
    fun shareEntriesCsv(
        context: Context,
        entries: List<UtilityEntry>,
        deltasByEntryId: Map<Long, Double> = emptyMap()
    ): Result<Unit> {
        return runCatching {
            val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(exportsDir, "homelog_entries.csv")
            val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

            val sb = StringBuilder()
            sb.appendLine("id,category,amount_inr,reading,usage_delta,unit,date,note")
            entries.forEach { e ->
                val cat = runCatching { UtilityCategory.valueOf(e.category) }.getOrDefault(UtilityCategory.OTHER)
                val dateStr = df.format(Date(e.dateMillis))
                val deltaStr = deltasByEntryId[e.id]?.let { "%.2f".format(Locale.US, it) } ?: ""
                sb.appendLine(
                    listOf(
                        e.id.toString(),
                        escapeCsv(cat.label),
                        "%.2f".format(Locale.US, e.amount),
                        e.reading?.toString() ?: "",
                        deltaStr,
                        escapeCsv(cat.unit),
                        escapeCsv(dateStr),
                        escapeCsv(e.note)
                    ).joinToString(",")
                )
            }
            outFile.writeText(sb.toString(), Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "HomeLog Utility Entries CSV")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Export HomeLog CSV").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }

    private fun escapeCsv(value: String): String {
        val safe = value.replace("\"", "\"\"")
        return "\"$safe\""
    }
}
