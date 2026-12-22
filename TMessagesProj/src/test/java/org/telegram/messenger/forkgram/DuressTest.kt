package org.telegram.messenger.forkgram

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.nio.file.Files

class DuressTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun exactPinAndUnlockPrefix() {
        assertTrue(HiddenAccountHelper.isPin("000001"))
        for (text in listOf("", "1234", "12345", "1234567", "12345a", " 123456")) {
            assertFalse(HiddenAccountHelper.isPin(text))
        }
        for (pin in listOf("123400", "123409", "123499")) {
            assertTrue(HiddenAccountHelper.conflictsWithDuressPin("1234") { it == pin })
            assertFalse(HiddenAccountHelper.conflictsWithDuressPin("4321") { it == pin })
        }
    }

    @Test fun scheduleBeforeLogoutAndLeaveSelectedLast() {
        val events = mutableListOf<Int>()
        fun run(hidden: List<Int>, selected: Int, enabled: Boolean): List<Int> {
            events.clear()
            HiddenAccountHelper.runDuressLogout(hidden, selected, enabled, { events.add(-1) }, { events.add(it) })
            return events
        }
        assertEquals(listOf(-1, 3, 1), run(listOf(1, 3), 1, true))
        assertEquals(listOf(1, 3), run(listOf(1, 3), 0, false))
        assertTrue(run(emptyList(), 0, true).isEmpty())
    }

    @Test fun onlyRemoveExclusiveCacheFiles() {
        val root = temp.newFolder().canonicalFile
        val now = System.currentTimeMillis()
        fun media(name: String) = File(root, name).apply {
            writeText("test")
            setLastModified(now - 10000)
        }
        val exclusive = media("exclusive.jpg")
        val shared = media("shared.mp4")
        val original = media("local.ogg")
        val outside = temp.newFile().canonicalFile.apply { setLastModified(now - 10000) }
        val recent = media("recent").apply { setLastModified(now + 10000) }
        val link = Files.createSymbolicLink(File(root, "link").toPath(), outside.toPath()).toFile()
        val keep = listOf(shared, original, outside, recent, link, media(".nomedia"))
        val removed = mutableListOf<String>()
        DuressCache.purge((keep + exclusive).map { it.path }.toSet(),
            setOf(shared.path, original.path), setOf(root), now) { removed.add(it) }
        assertEquals(listOf(exclusive.path), removed)
        assertFalse(exclusive.exists())
        assertTrue(keep.all { it.exists() })
    }
}
