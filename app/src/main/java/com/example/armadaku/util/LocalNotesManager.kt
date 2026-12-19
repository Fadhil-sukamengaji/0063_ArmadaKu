package com.example.armadaku.util

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LocalNote(
    val fileName: String,
    val title: String,
    val content: String,
    val lastModified: String
)

class LocalNotesManager(private val context: Context) {
    private val notesDir: File = File(context.filesDir, "catatan_operasional").apply {
        if (!exists()) mkdirs()
    }

    private val dateFormatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))

    fun getAllNotes(): List<LocalNote> {
        val files = notesDir.listFiles { f -> f.isFile && f.extension == "txt" } ?: return emptyList()
        return files
            .sortedByDescending { it.lastModified() }
            .map { file ->
                LocalNote(
                    fileName = file.name,
                    title = file.nameWithoutExtension.replace("_", " "),
                    content = file.readText(Charsets.UTF_8),
                    lastModified = dateFormatter.format(Date(file.lastModified()))
                )
            }
    }

    fun saveNote(title: String, content: String, existingFileName: String? = null): LocalNote {
        val sanitizedTitle = title.trim()
            .replace(Regex("[^a-zA-Z0-9\\s_-]"), "")
            .replace(Regex("\\s+"), "_")
            .ifBlank { "Catatan_${System.currentTimeMillis()}" }

        val newFileName = "$sanitizedTitle.txt"
        val file = File(notesDir, newFileName)

        if (existingFileName != null && existingFileName != newFileName) {
            val oldFile = File(notesDir, existingFileName)
            if (oldFile.exists()) oldFile.delete()
        }

        file.writeText(content.trim(), Charsets.UTF_8)

        return LocalNote(
            fileName = file.name,
            title = file.nameWithoutExtension.replace("_", " "),
            content = file.readText(Charsets.UTF_8),
            lastModified = dateFormatter.format(Date(file.lastModified()))
        )
    }

    fun deleteNote(fileName: String): Boolean {
        val file = File(notesDir, fileName)
        return if (file.exists()) file.delete() else false
    }
}