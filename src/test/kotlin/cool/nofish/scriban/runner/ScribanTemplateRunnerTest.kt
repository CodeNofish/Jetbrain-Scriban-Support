package cool.nofish.scriban.runner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ScribanTemplateRunnerTest {
    @Rule
    @JvmField
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `finds model next to template`() {
        val directory = temporaryFolder.newFolder("templates")
        val template = File(directory, "mail.scriban")
        val preferredModel = File(directory, "mail.json").apply { writeText("{}") }

        assertEquals(preferredModel, ScribanTemplateRunner.findModelFile(template))

        preferredModel.delete()
        val fallbackModel = File(directory, "mail.model.json").apply { writeText("{}") }
        assertEquals(fallbackModel, ScribanTemplateRunner.findModelFile(template))

        fallbackModel.delete()
        val sharedModel = File(directory, "model.json").apply { writeText("{}") }
        assertEquals(sharedModel, ScribanTemplateRunner.findModelFile(template))
    }

    @Test
    fun `returns null when model is missing`() {
        val directory = temporaryFolder.newFolder("no-model")
        assertNull(ScribanTemplateRunner.findModelFile(File(directory, "mail.sbn")))
    }

    @Test
    fun `suggests output extension from template type`() {
        val directory = temporaryFolder.newFolder("output")
        assertEquals(
            File(directory, "mail.generated.txt"),
            ScribanTemplateRunner.defaultOutputFile(File(directory, "mail.scriban"))
        )
        assertEquals(
            File(directory, "page.generated.html"),
            ScribanTemplateRunner.defaultOutputFile(File(directory, "page.sbnhtml"))
        )
        assertEquals(
            File(directory, "entity.generated.cs"),
            ScribanTemplateRunner.defaultOutputFile(File(directory, "entity.scriban-cs"))
        )
    }

    @Test
    fun `builds renderer command with optional model`() {
        val rendererDirectory = temporaryFolder.newFolder("renderer")
        val template = File(temporaryFolder.root, "mail.scriban")
        val model = File(temporaryFolder.root, "mail.json")
        val output = File(temporaryFolder.root, "mail.generated.txt")

        val commandWithoutModel = ScribanTemplateRunner.buildCommand(rendererDirectory, template, null, output)
        assertEquals(4, commandWithoutModel.size)
        assertEquals("dotnet", commandWithoutModel[0])
        assertEquals(File(rendererDirectory, "ScribanRenderer.dll").absolutePath, commandWithoutModel[1])
        assertEquals(template.absolutePath, commandWithoutModel[2])
        assertEquals(output.absolutePath, commandWithoutModel[3])

        val commandWithModel = ScribanTemplateRunner.buildCommand(rendererDirectory, template, model, output)
        assertEquals(5, commandWithModel.size)
        assertEquals(model.absolutePath, commandWithModel[4])
    }
}
