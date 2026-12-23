package nomia.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import nomia.core.Id
import nomia.workspace.Module
import nomia.workspace.ModuleKind
import nomia.workspace.Workspace
import nomia.workspace.WorkspaceRuleViolation
import java.sql.SQLException
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class WorkspacePersistenceTest {
    private fun Workspace.idOf(kind: ModuleKind) = modules.single { it.kind == kind }.id

    private fun custom(name: String) = Module(Id.random(), ModuleKind.CUSTOM, name)

    /** Acceptance scenario 01. */
    @Test
    fun moduleLifecycleSurvivesRestarts() =
        withInstallation { installation ->
            val initial = installation.open().workspace.load()
            assertEquals(5, initial.modules.size)
            assertEquals(initial, installation.open().workspace.load())

            val food = initial.idOf(ModuleKind.FOOD)
            installation.open().workspace.update { it.rename(food, "Kitchen") }
            assertFailsWith<WorkspaceRuleViolation> { installation.open().workspace.update { it.delete(food) } }

            installation.open().workspace.update { it.delete(it.idOf(ModuleKind.HEALTH)) }
            val afterRestart = installation.open().workspace.load()
            assertEquals(listOf("Kitchen", "Personal Finance"), afterRestart.modules.take(2).map(Module::name))
            assertEquals(4, afterRestart.modules.size)

            installation.open().workspace.update { it.add(Workspace.template(ModuleKind.HEALTH)) }
            assertEquals("Health & Medicines", installation.open().workspace.load().modules.last().name)
        }

    /** Acceptance scenario 02. */
    @Test
    fun concurrentCreationsNeverExceedTheLimit() =
        withInstallation { installation ->
            val repository = installation.open().workspace
            repository.update { workspace -> (1..4).fold(workspace) { result, n -> result.add(custom("Custom $n")) } }
            assertEquals(9, repository.load().modules.size)

            // Each change stays open long enough for the other one to start if nothing prevented it.
            val openChanges = AtomicInteger()
            val outcomes =
                coroutineScope {
                    listOf("A", "B")
                        .map { name ->
                            async(Dispatchers.Default) {
                                runCatching {
                                    repository.update { workspace ->
                                        assertEquals(1, openChanges.incrementAndGet(), "Changes overlap")
                                        Thread.sleep(100)
                                        openChanges.decrementAndGet()
                                        workspace.add(custom(name))
                                    }
                                }
                            }
                        }.awaitAll()
                }

            assertEquals(1, outcomes.count { it.isSuccess })
            assertEquals(
                WorkspaceRuleViolation.Rule.MODULE_LIMIT_REACHED,
                (outcomes.single { it.isFailure }.exceptionOrNull() as WorkspaceRuleViolation).rule,
            )
            assertEquals(10, installation.open().workspace.load().modules.size)
        }

    @Test
    fun databaseItselfRejectsAnEleventhModule() =
        withInstallation { installation ->
            installation.open().workspace.update { workspace ->
                (1..5).fold(workspace) { result, n -> result.add(custom("Custom $n")) }
            }
            val driver = installation.driver()
            for (position in listOf(3, 10)) {
                assertFailsWith<SQLException> {
                    driver.execute(null, "INSERT INTO workspace_module VALUES ('x', 'CUSTOM', 'x', $position)", 0)
                }
            }
        }
}
