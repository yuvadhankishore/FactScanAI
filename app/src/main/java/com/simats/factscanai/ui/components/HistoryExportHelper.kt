package com.simats.factscanai.ui.components

import android.app.Activity
import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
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

    fun buildCsvContent(records: List<AnalysisItem>): String {
        val sb = StringBuilder()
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
        return sb.toString()
    }

    suspend fun exportToCsvAndShare(context: Context, records: List<AnalysisItem>): Result<String> {
        return try {
            val fileName = "FactScan_History_${System.currentTimeMillis()}.csv"
            val csvText = withContext(Dispatchers.Default) { buildCsvContent(records) }

            val savedPair = withContext(Dispatchers.IO) {
                val downloadsUri = saveToDownloads(context, fileName, "text/csv", csvText)
                val cacheFile = saveToCache(context, fileName, csvText)
                downloadsUri to cacheFile
            }

            withContext(Dispatchers.Main) {
                val msg = if (savedPair.first != null) {
                    "Saved $fileName to Downloads (${records.size} records)"
                } else {
                    "Exported $fileName (${records.size} records)"
                }
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                launchShareChooser(
                    context = context,
                    cacheFile = savedPair.second,
                    downloadsUri = savedPair.first,
                    mimeType = "text/*",
                    subject = "FactScan AI Verification History (${records.size} records)",
                    chooserTitle = "Export Verification History (CSV)"
                )
            }
            Result.success(fileName)
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Export error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
            Result.failure(e)
        }
    }

    suspend fun exportToJsonAndShare(context: Context, records: List<AnalysisItem>): Result<String> {
        return try {
            val fileName = "FactScan_History_${System.currentTimeMillis()}.json"
            val jsonText = withContext(Dispatchers.Default) {
                com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(records)
            }

            val savedPair = withContext(Dispatchers.IO) {
                val downloadsUri = saveToDownloads(context, fileName, "application/json", jsonText)
                val cacheFile = saveToCache(context, fileName, jsonText)
                downloadsUri to cacheFile
            }

            withContext(Dispatchers.Main) {
                val msg = if (savedPair.first != null) {
                    "Saved $fileName to Downloads (${records.size} records)"
                } else {
                    "Exported $fileName (${records.size} records)"
                }
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                launchShareChooser(
                    context = context,
                    cacheFile = savedPair.second,
                    downloadsUri = savedPair.first,
                    mimeType = "*/*",
                    subject = "FactScan AI Backup (${records.size} records)",
                    chooserTitle = "Export Verification History (JSON)"
                )
            }
            Result.success(fileName)
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Export error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
            Result.failure(e)
        }
    }

    private fun saveToCache(context: Context, fileName: String, content: String): File {
        val exportDir = File(context.cacheDir, "exports")
        exportDir.mkdirs()
        val outFile = File(exportDir, fileName)
        outFile.writeText(content, Charsets.UTF_8)
        return outFile
    }

    private fun saveToDownloads(context: Context, fileName: String, mimeType: String, content: String): Uri? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
                resolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                    out.flush()
                }
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                uri
            } else {
                val docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: return null
                docsDir.mkdirs()
                val outFile = File(docsDir, fileName)
                outFile.writeText(content, Charsets.UTF_8)
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun launchShareChooser(
        context: Context,
        cacheFile: File,
        downloadsUri: Uri?,
        mimeType: String,
        subject: String,
        chooserTitle: String
    ) {
        try {
            val uri = try {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cacheFile)
            } catch (_: Exception) {
                downloadsUri
            } ?: return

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
        } catch (_: Exception) {
            // File is already saved to Downloads; ignore if no share target exists
        }
    }
}
