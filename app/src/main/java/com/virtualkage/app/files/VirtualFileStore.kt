package com.virtualkage.app.files

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException

class VirtualFileStore(context: Context) {
    val root: File = File(context.filesDir, "virtual-disk-c").apply {
        mkdirs()
        listOf("Desktop", "Documents", "Downloads", "Pictures").forEach { File(this, it).mkdirs() }
    }

    fun listFolders(parent: String = ""): List<String> =
        directory(parent).listFiles()?.filter { it.isDirectory }?.map { it.name }?.sorted().orEmpty()

    fun listFiles(parent: String = ""): List<FileEntry> =
        directory(parent).listFiles()?.filter { it.isFile }?.map {
            FileEntry(it.name, it.length(), it.lastModified())
        }?.sortedBy { it.name.lowercase() }.orEmpty()

    fun createFolder(parent: String, name: String): Boolean {
        require(validSegment(name))
        return File(directory(parent), name).mkdirs()
    }

    fun importUri(context: Context, uri: Uri, parent: String = ""): String {
        val name = queryName(context, uri) ?: "import-${System.currentTimeMillis()}"
        val safeName = name.substringAfterLast('/').substringAfterLast('\\')
        require(validSegment(safeName))
        val target = File(directory(parent), safeName)
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        } ?: throw IOException("Não foi possível ler o arquivo selecionado.")
        return safeName
    }

    fun exportFile(context: Context, fileName: String, uri: Uri, parent: String = "") {
        require(validSegment(fileName))
        val source = File(directory(parent), fileName)
        require(source.isFile)
        context.contentResolver.openOutputStream(uri)?.use { output ->
            source.inputStream().use { input -> input.copyTo(output) }
        } ?: throw IOException("Não foi possível gravar no destino escolhido.")
    }

    fun deleteFile(name: String, parent: String = ""): Boolean {
        require(validSegment(name))
        val target = File(directory(parent), name)
        return target.isFile && target.delete()
    }

    fun renameFile(oldName: String, newName: String, parent: String = ""): Boolean {
        require(validSegment(oldName) && validSegment(newName))
        val folder = directory(parent)
        val source = File(folder, oldName)
        val destination = File(folder, newName)
        return source.isFile && !destination.exists() && source.renameTo(destination)
    }

    fun getUsedBytes(): Long = root.walkTopDown().filter { it.isFile }.sumOf { it.length() }

    private fun directory(relative: String): File {
        val target = if (relative.isBlank()) root else File(root, relative)
        val canonical = target.canonicalFile
        require(canonical.toPath().startsWith(root.canonicalFile.toPath()))
        if (!canonical.exists()) canonical.mkdirs()
        require(canonical.isDirectory)
        return canonical
    }

    private fun validSegment(value: String): Boolean =
        value.isNotBlank() && value != "." && value != ".." &&
            !value.contains('/') && !value.contains('\\')

    private fun queryName(context: Context, uri: Uri): String? {
        context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
            null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (index >= 0) return cursor.getString(index)
            }
        }
        return uri.lastPathSegment
    }
}

data class FileEntry(val name: String, val size: Long, val modifiedAt: Long)
