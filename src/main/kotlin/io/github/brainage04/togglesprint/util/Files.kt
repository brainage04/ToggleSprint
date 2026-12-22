package io.github.brainage04.togglesprint.util

import java.io.File
import java.io.Writer
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** Writes [file] as UTF-8 through a temporary file, so that a crash halfway keeps the old contents. */
fun replaceFile(file: File, write: (Writer) -> Unit) {
    Files.createDirectories(file.parentFile.toPath())
    val temporary = File(file.parentFile, "${file.name}.tmp")
    Files.newBufferedWriter(temporary.toPath()).use(write)
    Files.move(temporary.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
}
