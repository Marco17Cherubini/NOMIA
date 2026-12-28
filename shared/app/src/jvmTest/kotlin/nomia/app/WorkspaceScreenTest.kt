package nomia.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import nomia.app.theme.NomiaTheme
import nomia.app.workspace.WorkspaceScreen
import nomia.app.workspace.WorkspaceViewModel
import nomia.workspace.ModuleKind
import nomia.workspace.Workspace
import nomia.workspace.WorkspaceRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class WorkspaceScreenTest {
    private val repository = InMemoryWorkspace()

    @BeforeTest
    fun useTestMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun restoreMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `initial modules are shown and protected ones cannot be deleted`() =
        withScreen {
            repository.stored.modules.forEach { onNodeWithText(it.name).assertIsDisplayed() }

            openOptions(ModuleKind.FOOD)
            onNodeWithText("Rename").assertIsDisplayed()
            onNodeWithText("Delete").assertDoesNotExist()
        }

    @Test
    fun `a module is renamed`() =
        withScreen {
            openOptions(ModuleKind.FOOD)
            onNodeWithText("Rename").performClick()
            onNode(hasSetTextAction()).performTextReplacement("Kitchen")
            onNodeWithText("Save").performClick()

            onNodeWithText("Kitchen").assertIsDisplayed()
            assertEquals("Kitchen", repository.stored.modules.single { it.kind == ModuleKind.FOOD }.name)
        }

    @Test
    fun `a blank name cannot be saved`() =
        withScreen {
            openOptions(ModuleKind.FOOD)
            onNodeWithText("Rename").performClick()
            onNode(hasSetTextAction()).performTextReplacement("   ")

            onNodeWithText("Save").assertIsNotEnabled()
        }

    @Test
    fun `deletion happens only after confirmation`() =
        withScreen {
            openOptions(ModuleKind.HEALTH)
            onNodeWithText("Delete").performClick()
            onNodeWithText("Cancel").performClick()
            onNodeWithText(healthName).assertIsDisplayed()

            deleteHealth()
            onNodeWithText(healthName).assertDoesNotExist()
            assertFalse(repository.stored.modules.any { it.kind == ModuleKind.HEALTH })
        }

    @Test
    fun `the plus button restores a deleted module and is otherwise disabled with an explanation`() =
        withScreen {
            onNodeWithContentDescription("Add module").assertIsNotEnabled()
            onNodeWithText("Every available module is already in your Workspace.").assertIsDisplayed()

            deleteHealth()
            onNodeWithContentDescription("Add module").assertIsEnabled().performClick()
            onNodeWithText(healthName).performClick()

            onNodeWithText(healthName).assertIsDisplayed()
            onNodeWithContentDescription("Add module").assertIsNotEnabled()
        }

    @Test
    fun `a change that cannot be saved is reported and the stored workspace stays visible`() =
        withScreen {
            repository.fails = true
            deleteHealth()

            onNodeWithText("The change could not be saved. Nothing was modified.").assertIsDisplayed()
            onNodeWithText(healthName).assertIsDisplayed()
            onNodeWithText("Dismiss").performClick()
            onNodeWithText("The change could not be saved. Nothing was modified.").assertDoesNotExist()
        }

    @Test
    fun `data that cannot be opened is reported and can be retried`() {
        repository.fails = true
        withScreen {
            onNodeWithText("Your data could not be opened. It has not been changed.").assertIsDisplayed()
            repository.fails = false
            onNodeWithText("Try again").performClick()

            onNodeWithText(Workspace.defaultName(ModuleKind.FOOD)).assertIsDisplayed()
        }
    }

    @Test
    fun `controls stay large enough and text stays readable at double text size`() =
        withScreen(fontScale = 2f) {
            onNodeWithText(Workspace.defaultName(ModuleKind.DOCUMENTS)).assertIsDisplayed()
            onNodeWithContentDescription("Add module").assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
        }

    private val healthName = Workspace.defaultName(ModuleKind.HEALTH)

    private fun ComposeUiTest.deleteHealth() {
        openOptions(ModuleKind.HEALTH)
        onNodeWithText("Delete").performClick()
        onNodeWithText("Delete").performClick()
    }

    private fun ComposeUiTest.openOptions(kind: ModuleKind) {
        onNodeWithContentDescription("Options for ${Workspace.defaultName(kind)}").performClick()
    }

    private fun withScreen(fontScale: Float = 1f, test: suspend ComposeUiTest.() -> Unit) {
        runComposeUiTest {
            val viewModel = WorkspaceViewModel { repository }
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f, fontScale)) {
                    NomiaTheme { WorkspaceScreen(viewModel) }
                }
            }
            test()
        }
    }
}

private class InMemoryWorkspace : WorkspaceRepository {
    var stored = Workspace.initial()
    var fails = false

    override suspend fun load(): Workspace = if (fails) error("synthetic failure") else stored

    override suspend fun update(change: (Workspace) -> Workspace): Workspace {
        if (fails) error("synthetic failure")
        return change(stored).also { stored = it }
    }
}
