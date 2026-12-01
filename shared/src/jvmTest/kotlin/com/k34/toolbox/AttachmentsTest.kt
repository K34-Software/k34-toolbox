package com.k34.toolbox

import com.k34.toolbox.core.attachments.AttachmentStorageImpl
import com.k34.toolbox.core.attachments.AttachmentsRepositoryImpl
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/// [I-6]: dos adjuntos con el mismo nombre no se pisan, y borrar uno no
/// afecta al otro.
class AttachmentsTest {
    private val folder = TestDataFolder()
    private val storage = AttachmentStorageImpl(folder.dir.absolutePath)
    private val repo = AttachmentsRepositoryImpl(folder.database, storage)
    private val sources = File(folder.dir, "origen").apply { mkdirs() }

    @AfterTest
    fun tearDown() = folder.cleanup()

    private fun source(subdir: String, content: String): File =
        File(sources, "$subdir/logo.png").apply { parentFile.mkdirs(); writeText(content) }

    @Test
    fun `two notes attaching logo png keep separate copies and deleting one keeps the other`() = runBlocking {
        val a = repo.addAttachment("note", 1, source("a", "AAA").absolutePath, "copy")
        val b = repo.addAttachment("note", 2, source("b", "BBB").absolutePath, "copy")

        assertNotEquals(a.filePath, b.filePath)
        assertEquals("AAA", File(a.filePath).readText())
        assertEquals("BBB", File(b.filePath).readText())

        repo.deleteAttachment(a.id)

        assertFalse(File(a.filePath).exists())
        assertTrue(File(b.filePath).exists())
        assertEquals("BBB", File(b.filePath).readText())
    }

    @Test
    fun `copies are stored relative to the data folder`() = runBlocking {
        val a = repo.addAttachment("note", 7, source("c", "CCC").absolutePath, "copy")
        val stored = folder.database.k34Database.attachmentsQueries.selectAttachmentById(a.id).executeAsOne().file_path

        assertTrue(stored.startsWith("attachments/note/7/"), stored)
        assertTrue(File(a.filePath).isAbsolute)
    }

    @Test
    fun `deleting a copy whose file is shared with another record keeps the file`() = runBlocking {
        val a = repo.addAttachment("note", 1, source("d", "DDD").absolutePath, "copy")
        val stored = folder.database.k34Database.attachmentsQueries.selectAttachmentById(a.id).executeAsOne()
        // Segundo registro apuntando a la misma ruta (p. ej. datos antiguos).
        folder.database.k34Database.attachmentsQueries.insertAttachment(
            "note", 3, stored.file_name, stored.file_path, "copy", null, 3, 0,
        )

        repo.deleteAttachment(a.id)

        assertTrue(File(a.filePath).exists())
    }

    @Test
    fun `deleting a link never touches the user's file`() = runBlocking {
        val original = source("e", "EEE")
        val link = repo.addAttachment("note", 1, original.absolutePath, "link")

        repo.deleteAttachment(link.id)

        assertTrue(original.exists())
    }
}
