package kot.gin.gf2exiliumbbs.utils

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.nio.file.Files

class AppCacheTest {
    @Test
    fun formatCacheSize_formatsBytesKbAndMb() {
        assertEquals("0 B", formatCacheSize(0))
        assertEquals("0 B", formatCacheSize(-1))
        assertEquals("1023 B", formatCacheSize(1023))
        assertEquals("1.0 KB", formatCacheSize(1024))
        assertEquals("1.5 KB", formatCacheSize(1536))
        assertEquals("1.0 MB", formatCacheSize(1024L * 1024L))
        assertEquals("1.5 MB", formatCacheSize(1536L * 1024L))
    }

    @Test
    fun directoryBytes_sumsNestedFilesAndIgnoresMissing() {
        val root = Files.createTempDirectory("gf2-cache-test").toFile()
        try {
            assertEquals(0L, directoryBytes(File(root, "missing")))
            val nested = File(root, "a/b").apply { mkdirs() }
            File(root, "one.bin").writeBytes(ByteArray(100))
            File(nested, "two.bin").writeBytes(ByteArray(250))
            assertEquals(350L, directoryBytes(root))
            assertEquals(100L, directoryBytes(File(root, "one.bin")))
        } finally {
            root.deleteRecursively()
        }
    }
}