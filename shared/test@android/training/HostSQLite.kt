package com.app.swnl.training

import java.nio.file.Files

/** Loads the matching desktop binary from the test-only AndroidX JVM artifact. */
internal object HostSQLite {
    private val ready by lazy {
        val os = requireNotNull(System.getProperty("os.name")).lowercase()
        val platform = when {
            os.contains("linux") -> "linux"
            os.contains("mac") -> "osx"
            os.contains("windows") -> "windows"
            else -> error("Sistema de pruebas no compatible: $os")
        }
        val architecture = when (val arch = requireNotNull(System.getProperty("os.arch")).lowercase()) {
            "amd64", "x86_64" -> "x64"
            "aarch64", "arm64" -> "arm64"
            else -> error("Arquitectura de pruebas no compatible: $arch")
        }
        val name = System.mapLibraryName("sqliteJni")
        val resource = "/natives/${platform}_${architecture}/$name"
        val directory = Files.createTempDirectory("swnl-test-sqlite").toFile()
        directory.deleteOnExit()
        val library = directory.resolve(name)
        library.deleteOnExit()
        checkNotNull(HostSQLite::class.java.getResourceAsStream(resource)) {
            "Falta el binario SQLite del anfitrión: $resource"
        }.use { input -> library.outputStream().use { output -> input.copyTo(output) } }
        System.setProperty("androidx.sqlite.driver.bundled.path", directory.absolutePath)
        System.setProperty("androidx.sqlite.driver.bundled.name", name)
        true
    }

    fun prepare() { check(ready) }
}
