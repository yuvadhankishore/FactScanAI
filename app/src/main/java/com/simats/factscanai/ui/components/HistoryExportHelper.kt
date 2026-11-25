package com.simats.factscanai.ui.components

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

    suspend fun exportToCsvAndShare(context: Context, records: List<AnalysisItem>): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val exportDir = File(context.cacheDir, "exports")
            exportDir.mkdirs()
            val file = File(exportDir, "factscan_history_${System.currentTimeMillis()}.csv")

            val sb = StringBuilder()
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

            file.writeText(sb.toString(), Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "FactScan AI Verification History (${records.size} records)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Export Verification History (CSV)").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(records.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun exportToJsonAndShare(context: Context, records: List<AnalysisItem>): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val exportDir = File(context.cacheDir, "exports")
            exportDir.mkdirs()
            val file = File(exportDir, "factscan_history_${System.currentTimeMillis()}.json")
            val json = com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(records)
            file.writeText(json, Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "FactScan AI Backup (${records.size} records)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Export Verification History (JSON)").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(records.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
