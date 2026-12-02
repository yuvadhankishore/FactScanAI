package com.simats.factscanai.ui.components

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.simats.factscanai.model.AnalysisItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object HistoryExportHelper {

    private fun escapeCsv(value: String): String {
        val cleaned = value.replace("\r", " ").replace("\n", " ").replace("\"", "\"\"")
        return "\"$cleaned\""
    }

    suspend fun exportToCsvAndShare(context: Context, records: List<AnalysisItem>): Result<Int> {
        return try {
            val file = withContext(Dispatchers.IO) {
                val exportDir = File(context.cacheDir, "exports")
                exportDir.mkdirs()
                val outFile = File(exportDir, "factscan_history_${System.currentTimeMillis()}.csv")

                val sb = StringBuilder()
                // UTF-8 BOM for clean Excel / Google Sheets opening
                sb.append('\uFEFF')
                sb.append("ID,Headline,Publisher,Verdict,Confidence,ViralSpread,Timestamp,Summary\r\n")
                for (r in records) {
                    sb.append(escapeCsv(r.id)).append(',')
                        .append(escapeCsv(r.headline)).append(',')
                        .append(escapeCsv(r.publisher)).append(',')
                        .append(escapeCsv(r.verdict)).append(',')
                        .append(r.confidence).append(',')
                        .append(r.viralSpreadCount).append(',')
                        .append(escapeCsv(r.timestamp)).append(',')
                        .append(escapeCsv(r.summary)).append("\r\n")
                }
                outFile.writeText(sb.toString(), Charsets.UTF_8)
                outFile
            }

            withContext(Dispatchers.Main) {
                launchShareChooser(
                    context = context,
                    file = file,
                    mimeType = "text/csv",
                    subject = "FactScan AI Verification History (${records.size} records)",
                    chooserTitle = "Export Verification History (CSV)"
                )
            }
            Result.success(records.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun exportToJsonAndShare(context: Context, records: List<AnalysisItem>): Result<Int> {
        return try {
            val file = withContext(Dispatchers.IO) {
                val exportDir = File(context.cacheDir, "exports")
                exportDir.mkdirs()
                val outFile = File(exportDir, "factscan_history_${System.currentTimeMillis()}.json")
                val json = com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(records)
                outFile.writeText(json, Charsets.UTF_8)
                outFile
            }

            withContext(Dispatchers.Main) {
                launchShareChooser(
                    context = context,
                    file = file,
                    mimeType = "application/json",
                    subject = "FactScan AI Backup (${records.size} records)",
                    chooserTitle = "Export Verification History (JSON)"
                )
            }
            Result.success(records.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun launchShareChooser(
        context: Context,
        file: File,
        mimeType: String,
        subject: String,
        chooserTitle: String
    ) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            clipData = ClipData.newRawUri(subject, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(chooser)
    }
}
