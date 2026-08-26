package com.podtvcast.app.data

import android.content.Context
import com.podtvcast.app.data.db.AppDatabase
import com.podtvcast.app.data.db.DownloadEntity
import com.podtvcast.app.data.db.DownloadStatus
import com.podtvcast.app.data.db.EpisodeEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

object EpisodeDownloadManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val client = OkHttpClient()
    private val jobs = ConcurrentHashMap<String, Job>()

    fun enqueue(context: Context, episode: EpisodeEntity) {
        val appContext = context.applicationContext
        if (jobs.containsKey(episode.id)) return
        jobs[episode.id] = scope.launch {
            try {
                download(appContext, episode)
            } finally {
                jobs.remove(episode.id)
            }
        }
    }

    suspend fun localPathFor(context: Context, episodeId: String): String? = withContext(Dispatchers.IO) {
        val download = AppDatabase.getInstance(context).downloadDao().byEpisodeId(episodeId) ?: return@withContext null
        val localPath = download.localPath ?: return@withContext null
        if (download.status == DownloadStatus.DOWNLOADED && File(localPath).isFile) localPath else null
    }

    suspend fun delete(context: Context, episodeId: String) = withContext(Dispatchers.IO) {
        jobs.remove(episodeId)?.cancel()
        val db = AppDatabase.getInstance(context)
        db.downloadDao().byEpisodeId(episodeId)?.localPath?.let { File(it).delete() }
        tempFile(context, episodeId).delete()
        db.downloadDao().deleteByEpisodeId(episodeId)
    }

    suspend fun clearAll(context: Context) = withContext(Dispatchers.IO) {
        jobs.values.forEach { it.cancel() }
        jobs.clear()
        downloadsDir(context).deleteRecursively()
        downloadsDir(context).mkdirs()
        AppDatabase.getInstance(context).downloadDao().clear()
    }

    private suspend fun download(context: Context, episode: EpisodeEntity) {
        val db = AppDatabase.getInstance(context)
        val dao = db.downloadDao()
        val targetFile = downloadFile(context, episode)
        val existing = dao.byEpisodeId(episode.id)
        if (existing?.status == DownloadStatus.DOWNLOADED && targetFile.isFile) return

        targetFile.parentFile?.mkdirs()
        dao.upsert(
            DownloadEntity(
                episodeId = episode.id,
                localPath = targetFile.absolutePath,
                status = DownloadStatus.QUEUED,
                progress = existing?.progress ?: 0f,
                bytesDownloaded = existing?.bytesDownloaded ?: 0L,
                totalBytes = existing?.totalBytes ?: -1L,
                updatedAtMs = System.currentTimeMillis(),
                error = null
            )
        )

        runCatching {
            val request = Request.Builder().url(episode.audioUrl).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) error("HTTP ${response.code}")
                val body = response.body ?: error("Empty response")
                val total = body.contentLength()
                val tmp = tempFile(context, episode.id)
                var downloaded = 0L
                var lastUpdate = 0L

                dao.updateProgress(episode.id, DownloadStatus.DOWNLOADING, 0f, 0L, total, System.currentTimeMillis(), null)
                body.byteStream().use { input ->
                    tmp.outputStream().use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastUpdate > 350L) {
                                dao.updateProgress(
                                    episode.id,
                                    DownloadStatus.DOWNLOADING,
                                    progress(downloaded, total),
                                    downloaded,
                                    total,
                                    now,
                                    null
                                )
                                lastUpdate = now
                            }
                        }
                    }
                }

                if (targetFile.exists()) targetFile.delete()
                if (!tmp.renameTo(targetFile)) error("Could not store download")
                dao.markComplete(
                    episodeId = episode.id,
                    status = DownloadStatus.DOWNLOADED,
                    localPath = targetFile.absolutePath,
                    progress = 1f,
                    bytesDownloaded = downloaded,
                    totalBytes = if (total > 0) total else downloaded,
                    updatedAtMs = System.currentTimeMillis()
                )
            }
        }.onFailure { error ->
            tempFile(context, episode.id).delete()
            dao.updateProgress(
                episode.id,
                DownloadStatus.FAILED,
                0f,
                0L,
                -1L,
                System.currentTimeMillis(),
                error.message ?: error::class.java.simpleName
            )
        }
    }

    private fun progress(downloaded: Long, total: Long): Float =
        if (total > 0) (downloaded.toFloat() / total).coerceIn(0f, 1f) else 0f

    private fun downloadFile(context: Context, episode: EpisodeEntity): File =
        File(downloadsDir(context), "${stableFileName(episode.id)}${extensionFor(episode.audioUrl)}")

    private fun tempFile(context: Context, episodeId: String): File =
        File(downloadsDir(context), "${stableFileName(episodeId)}.part")

    private fun downloadsDir(context: Context): File = File(context.filesDir, "episode-downloads")

    internal fun stableFileName(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return digest.joinToString(separator = "") { byte -> "%02x".format(byte) }
    }

    internal fun extensionFor(url: String): String {
        val path = runCatching { java.net.URI(url).path.orEmpty() }.getOrDefault("")
        val ext = path.substringAfterLast('.', missingDelimiterValue = "").lowercase()
        return if (ext in setOf("mp3", "m4a", "aac", "ogg", "wav", "flac")) ".$ext" else ".mp3"
    }
}
