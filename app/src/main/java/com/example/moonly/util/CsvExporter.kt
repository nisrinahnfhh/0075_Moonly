
package com.example.moonly.util

import android.content.Context
import com.example.moonly.model.Cycle
import com.example.moonly.model.DailyLog
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {

    private const val BOM = "\uFEFF"
    private const val FOLDER = "exports"

    // Membuat identitas folder berdasarkan email akun.
    private fun accountFolderName(email: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(email.trim().lowercase().toByteArray())

        return bytes.joinToString("") { "%02x".format(it) }
    }

    // Folder ekspor terpisah untuk setiap akun.
    private fun exportDir(context: Context, email: String): File {
        val base = context.getExternalFilesDir(FOLDER)
            ?: File(context.filesDir, FOLDER)

        val accountDir = File(base, accountFolderName(email))

        if (!accountDir.exists()) {
            accountDir.mkdirs()
        }

        return accountDir
    }

    // Ekspor data siklus dan log harian.
    fun export(
        context: Context,
        email: String,
        cycles: List<Cycle>,
        logs: List<DailyLog>
    ): File {
        val now = Date()

        val fileName = "moonly_laporan_" +
                SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(now) +
                ".csv"

        val file = File(exportDir(context, email), fileName)

        val sb = StringBuilder()
        sb.append(BOM)
        sb.appendLine("Laporan Moonly")
        sb.appendLine(
            "Dibuat," +
                    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(now)
        )
        sb.appendLine()

        sb.appendLine("SIKLUS")
        sb.appendLine(
            row(
                "Tanggal Mulai",
                "Tanggal Selesai",
                "Durasi Haid (hari)",
                "Panjang Siklus (hari)",
                "Intensitas Aliran",
                "Catatan"
            )
        )

        cycles.sortedBy { it.startDate }.forEach { c ->
            sb.appendLine(
                row(
                    c.startDate,
                    c.endDate,
                    c.periodDuration?.toString() ?: "",
                    c.cycleLength?.toString() ?: "",
                    c.flowIntensity ?: "",
                    c.notes ?: ""
                )
            )
        }

        sb.appendLine()
        sb.appendLine("LOG HARIAN")
        sb.appendLine(
            row(
                "Tanggal",
                "Mood",
                "Tingkat Nyeri",
                "Kram",
                "Gejala",
                "Catatan"
            )
        )

        logs.sortedBy { it.logDate }.forEach { l ->
            sb.appendLine(
                row(
                    l.logDate,
                    l.mood ?: "",
                    l.painLevel?.toString() ?: "",
                    when (l.cramp) {
                        true -> "Ya"
                        false -> "Tidak"
                        null -> ""
                    },
                    l.symptoms?.joinToString("; ") { it.name } ?: "",
                    l.notes ?: ""
                )
            )
        }

        file.writeText(sb.toString(), Charsets.UTF_8)

        return file
    }

    // Daftar file hanya dari folder akun yang sedang login.
    fun listFiles(
        context: Context,
        email: String,
        query: String = ""
    ): List<File> {
        if (email.isBlank()) return emptyList()

        val files = exportDir(context, email).listFiles { file ->
            file.isFile && file.name.endsWith(".csv", ignoreCase = true)
        } ?: return emptyList()

        return files
            .filter {
                query.isBlank() ||
                        it.name.contains(query.trim(), ignoreCase = true)
            }
            .sortedByDescending { it.lastModified() }
    }

    fun readText(file: File): String =
        file.readText(Charsets.UTF_8).removePrefix(BOM)

    private fun row(vararg fields: String): String =
        fields.joinToString(",") { escape(it) }

    private fun escape(value: String): String {
        val needsQuote = value.contains(',') ||
                value.contains('"') ||
                value.contains('\n') ||
                value.contains('\r')

        val safe = value.replace("\"", "\"\"")

        return if (needsQuote) "\"$safe\"" else safe
    }
}
