package com.k34.toolbox

import com.k34.toolbox.core.util.AppLinks
import java.io.File
import java.net.URI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppLinksTest {
    @Test
    fun `every link is an absolute https uri once the organisation is set`() {
        AppLinks.all.forEach { link ->
            val uri = URI(link.replace(AppLinks.GITHUB_ORG, "example-org"))
            assertEquals("https", uri.scheme, link)
            assertTrue(uri.host.isNotBlank(), link)
        }
    }

    @Test
    fun `privacy points to the app document in the repository, not the website policy`() {
        assertTrue(AppLinks.PRIVACY.startsWith(AppLinks.REPOSITORY + "/"))
        assertTrue(AppLinks.PRIVACY.endsWith("/docs/PRIVACY.md"))
        assertFalse(AppLinks.PRIVACY.contains("k34.es"))
    }

    @Test
    fun `repository files linked from the app exist`() {
        // Los tests de :shared se ejecutan con el directorio del módulo como cwd.
        val root = File("..").canonicalFile
        listOf(AppLinks.PRIVACY, AppLinks.LICENSE).forEach { link ->
            val path = link.substringAfter("/blob/main/")
            assertTrue(File(root, path).isFile, "No existe $path en el repositorio")
        }
    }
}
