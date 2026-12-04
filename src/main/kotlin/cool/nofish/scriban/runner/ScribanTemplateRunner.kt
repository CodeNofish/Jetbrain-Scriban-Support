package cool.nofish.scriban.runner

import cool.nofish.scriban.ScribanCSharpFileType
import cool.nofish.scriban.ScribanFileTypes
import cool.nofish.scriban.ScribanHtmlFileType
import java.io.File
import java.nio.file.Files

object ScribanTemplateRunner {
    private const val RESOURCE_DIRECTORY = "scriban-renderer"
    private const val FILES_MANIFEST = "files.txt"
    private const val ENTRY_ASSEMBLY = "ScribanRenderer.dll"

    fun findModelFile(template: File): File? {
        val directory = template.parentFile ?: return null
        val baseName = template.name.substringBeforeLast('.', template.name)
        return listOf(
            File(directory, "$baseName.json"),
            File(directory, "$baseName.model.json"),
            File(directory, "model.json")
        ).firstOrNull { it.isFile }
    }

    fun defaultOutputFile(template: File): File {
        val baseName = template.name.substringBeforeLast('.', template.name)
        val outputExtension = when (ScribanFileTypes.forExtension(template.extension)) {
            ScribanHtmlFileType.INSTANCE -> "html"
            ScribanCSharpFileType.INSTANCE -> "cs"
            else -> "txt"
        }
        return File(template.parentFile, "$baseName.generated.$outputExtension")
    }

    fun buildCommand(
        rendererDirectory: File,
        template: File,
        model: File?,
        output: File
    ): List<String> = buildList {
        add(System.getenv("SCRIBAN_DOTNET")?.takeIf { it.isNotBlank() } ?: "dotnet")
        add(File(rendererDirectory, ENTRY_ASSEMBLY).absolutePath)
        add(template.absolutePath)
        add(output.absolutePath)
        model?.let { add(it.absolutePath) }
    }

    fun prepareRendererDirectory(): File? {
        val loader = ScribanTemplateRunner::class.java.classLoader
        val manifest = loader.getResourceAsStream("$RESOURCE_DIRECTORY/$FILES_MANIFEST") ?: return null
        val fileNames = manifest.bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.map { it.trim() }
                .filter { it.isNotEmpty() && File(it).name == it }
                .toList()
        }
        if (ENTRY_ASSEMBLY !in fileNames) return null

        val targetDirectory = File(System.getProperty("java.io.tmpdir"), "scriban-support-renderer")
        return try {
            Files.createDirectories(targetDirectory.toPath())
            fileNames.forEach { fileName ->
                val resource = loader.getResourceAsStream("$RESOURCE_DIRECTORY/$fileName") ?: return null
                resource.use { input ->
                    File(targetDirectory, fileName).outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }
            targetDirectory.takeIf { File(it, ENTRY_ASSEMBLY).isFile }
        } catch (_: Exception) {
            null
        }
    }
}
