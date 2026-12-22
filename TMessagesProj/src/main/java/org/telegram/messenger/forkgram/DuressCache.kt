package org.telegram.messenger.forkgram

import org.telegram.messenger.FileLoader
import org.telegram.messenger.FileLog
import org.telegram.messenger.FilePathDatabase
import org.telegram.messenger.Utilities
import java.io.File
import java.io.IOException
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

internal object DuressCache {
    fun schedule(active: List<Int>, hidden: List<Int>) {
        val started = System.currentTimeMillis()
        val remaining = AtomicInteger(active.size)
        val candidates = Collections.newSetFromMap(ConcurrentHashMap<String, Boolean>())
        val preserved = Collections.newSetFromMap(ConcurrentHashMap<String, Boolean>())
        try {
            for (account in active) {
                val target = account in hidden
                FileLoader.getInstance(account).fileDatabase.snapshotCachePaths(object : FilePathDatabase.CacheSnapshot {
                    override fun onPath(path: String, locallyCreated: Boolean) {
                        if (target && !locallyCreated) candidates.add(path) else preserved.add(path)
                    }

                    override fun onComplete(success: Boolean) {
                        // A missing index makes it unsafe to infer exclusive ownership.
                        if (success && remaining.decrementAndGet() == 0) {
                            Utilities.globalQueue.postRunnable {
                                try {
                                    val roots = (FileLoader.MEDIA_DIR_IMAGE..FileLoader.MEDIA_DIR_STORIES)
                                        .mapNotNull { FileLoader.checkDirectory(it)?.canonicalFile }.toSet()
                                    val publicDirs = listOf(FileLoader.MEDIA_DIR_IMAGE_PUBLIC, FileLoader.MEDIA_DIR_VIDEO_PUBLIC)
                                        .mapNotNull { FileLoader.checkDirectory(it)?.canonicalFile }.toSet()
                                    purge(candidates, preserved, roots - publicDirs, started) {
                                        FilePathDatabase.invalidateDirCache(it)
                                    }
                                } catch (e: Exception) {
                                    FileLog.e(e)
                                }
                            }
                        }
                    }
                })
            }
        } catch (e: Exception) {
            FileLog.e(e)
        }
    }

    fun purge(paths: Set<String>, preserved: Set<String>, roots: Set<File>, started: Long, deleted: (String) -> Unit) {
        for (path in paths) {
            if (path in preserved) continue
            val file = File(path)
            val parent = file.parentFile ?: continue
            if (parent !in roots || file.name.startsWith(".")) continue
            try {
                // Never follow symlinks, recurse, or remove files written after the snapshot began.
                if (file.canonicalFile == file && file.isFile && file.lastModified() in 1L until started && file.delete()) {
                    deleted(path)
                }
            } catch (_: IOException) {
                // Storage may have been unmounted during logout.
            }
        }
    }
}
