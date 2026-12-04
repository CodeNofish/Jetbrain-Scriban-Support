package cool.nofish.scriban.actions

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.Messages
import cool.nofish.scriban.runner.ScribanTemplateRunner
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.Insets
import java.io.File
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JFileChooser
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JTextField
import javax.swing.filechooser.FileNameExtensionFilter

class ScribanRunDialog(project: Project, template: File) : DialogWrapper(project) {
    private val modelField = JTextField(ScribanTemplateRunner.findModelFile(template)?.absolutePath.orEmpty())
    private val outputField = JTextField(ScribanTemplateRunner.defaultOutputFile(template).absolutePath)

    val modelFile: File?
        get() = modelField.text.trim().takeIf { it.isNotEmpty() }?.let(::File)

    val outputFile: File
        get() = File(outputField.text.trim())

    init {
        title = "Run Scriban Template"
        setOKButtonText("Run")
        init()
    }

    override fun createCenterPanel(): JComponent {
        val panel = JPanel(GridBagLayout())
        val constraints = GridBagConstraints().apply {
            anchor = GridBagConstraints.WEST
            fill = GridBagConstraints.HORIZONTAL
            insets = Insets(4, 4, 4, 4)
            weightx = 1.0
        }

        panel.add(JLabel("Model JSON (optional):"), constraints.apply { gridx = 0; gridy = 0; weightx = 0.0 })
        panel.add(modelField, constraints.apply { gridx = 1; gridy = 0; weightx = 1.0 })
        panel.add(JButton("Browse...").apply { addActionListener { browseForModel() } },
            constraints.apply { gridx = 2; gridy = 0; weightx = 0.0 })

        panel.add(JLabel("Output file:"), constraints.apply { gridx = 0; gridy = 1; weightx = 0.0 })
        panel.add(outputField, constraints.apply { gridx = 1; gridy = 1; weightx = 1.0 })
        panel.add(JButton("Browse...").apply { addActionListener { browseForOutput() } },
            constraints.apply { gridx = 2; gridy = 1; weightx = 0.0 })

        return panel
    }

    override fun doOKAction() {
        if (outputField.text.isBlank()) {
            Messages.showErrorDialog(contentPane, "Please choose an output file.", title)
            return
        }
        super.doOKAction()
    }

    private fun browseForModel() {
        val chooser = JFileChooser().apply {
            dialogTitle = "Select Model JSON"
            fileFilter = FileNameExtensionFilter("JSON files", "json")
        }
        if (chooser.showOpenDialog(contentPane) == JFileChooser.APPROVE_OPTION) {
            modelField.text = chooser.selectedFile.absolutePath
        }
    }

    private fun browseForOutput() {
        val chooser = JFileChooser().apply {
            dialogTitle = "Select Output File"
            selectedFile = outputFile
        }
        if (chooser.showSaveDialog(contentPane) == JFileChooser.APPROVE_OPTION) {
            outputField.text = chooser.selectedFile.absolutePath
        }
    }
}
