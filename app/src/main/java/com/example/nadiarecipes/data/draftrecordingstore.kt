package com.example.nadiarecipes.data

import android.content.Context
import android.media.MediaMetadataRetriever
import java.io.File

object DraftRecordingStore {

    fun draftDir(context: Context): File =
        File(context.filesDir, "recording_draft").apply { mkdirs() }

    fun parts(context: Context): List<File> =
        draftDir(context)
            .listFiles { file -> file.isFile && file.extension.equals("m4a", ignoreCase = true) }
            ?.sortedBy { it.name }
            ?: emptyList()

    fun newPartFile(context: Context): File {
        val dir = draftDir(context)
        val existingNumbers = parts(context).mapNotNull { file ->
            Regex("""part_(\d+)\.m4a""", RegexOption.IGNORE_CASE)
                .matchEntire(file.name)
                ?.groupValues
                ?.getOrNull(1)
                ?.toIntOrNull()
        }
        val nextNum = (existingNumbers.maxOrNull() ?: 0) + 1
        return File(dir, "part_%03d.m4a".format(nextNum))
    }

    fun hasDraft(context: Context): Boolean =
        parts(context).any { it.exists() && it.length() > 0L }

    fun clearDraft(context: Context) {
        draftDir(context).listFiles()?.forEach { file ->
            try {
                file.delete()
            } catch (_: Exception) {
            }
        }
    }

    fun fileDurationMs(file: File): Long {
        if (!file.exists() || file.length() <= 0L) return 0L
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?.coerceAtLeast(0L)
                ?: 0L
        } catch (_: Exception) {
            0L
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    fun totalSeconds(context: Context): Int {
        val totalMs = parts(context).sumOf { fileDurationMs(it) }
        return (totalMs / 1000L).toInt()
    }
}