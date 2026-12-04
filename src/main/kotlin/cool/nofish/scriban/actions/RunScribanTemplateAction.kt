package cool.nofish.scriban.actions

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VfsUtilCore
import cool.nofish.scriban.ScribanFileTypes
import cool.nofish.scriban.runner.ScribanTemplateRunner
import java.io.File
import java.util.concurrent.TimeUnit

class RunScribanTemplateAction : AnAction() {
    override fun update(event: AnActionEvent) {
        val file = event.getData(CommonDataKeys.VIRTUAL_FILE)
        event.presentation.isEnabledAndVisible =
            file != null && file.isInLocalFileSystem && ScribanFileTypes.forFile(file) != null
    }

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val virtualFile = event.getData(CommonDataKeys.VIRTUAL_FILE)?.takeIf { it.isInLocalFileSystem } ?: return
        event.getData(CommonDataKeys.EDITOR)?.let { editor ->
            FileDocumentManager.getInstance().saveDocument(editor.document)
        }

        val template = VfsUtilCore.virtualToIoFile(virtualFile)
        val dialog = ScribanRunDialog(project, template)
        if (!dialog.showAndGet()) return

        val rendererDirectory = ScribanTemplateRunner.prepareRendererDirectory()
        if (rendererDirectory == null) {
            showError(project, "Bundled Scriban renderer is missing. Rebuild the plugin with .NET 8 SDK installed.")
            return
        }

        val command = ScribanTemplateRunner.buildCommand(
            rendererDirectory,
            template,
            dialog.modelFile,
            dialog.outputFile
        )
        render(project, command, template.parentFile ?: rendererDirectory, dialog.outputFile)
    }

    private fun render(project: Project, command: List<String>, workingDirectory: File, output: File) {
        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Rendering Scriban template", true) {
            override fun run(indicator: ProgressIndicator) {
                val process = ProcessBuilder(command)
                    .directory(workingDirectory)
                    .redirectErrorStream(true)
                    .start()

                val processOutput = process.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                if (!process.waitFor(RENDER_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                    process.destroyForcibly()
                    showError(project, "Rendering timed out after $RENDER_TIMEOUT_SECONDS seconds.")
                    return
                }
                if (process.exitValue() != 0) {
                    showError(project, processOutput.ifBlank { "Scriban renderer failed without an error message." })
                    return
                }

                ApplicationManager.getApplication().invokeLater {
                    LocalFileSystem.getInstance().refreshAndFindFileByIoFile(output)?.let { generatedFile ->
                        FileEditorManager.getInstance(project).openFile(generatedFile, true)
                    }
                    NotificationGroupManager.getInstance()
                        .getNotificationGroup(NOTIFICATION_GROUP)
                        .createNotification(
                            "Scriban template rendered",
                            output.absolutePath,
                            NotificationType.INFORMATION
                        )
                        .notify(project)
                }
            }
        })
    }

    private fun showError(project: Project, message: String) {
        ApplicationManager.getApplication().invokeLater {
            Messages.showErrorDialog(project, message, "Scriban Render Failed")
        }
    }

    private companion object {
        const val RENDER_TIMEOUT_SECONDS = 60L
        const val NOTIFICATION_GROUP = "Scriban"
    }
}
