package nomia.workspace

import nomia.core.Id
import nomia.workspace.WorkspaceRuleViolation.Rule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WorkspaceTest {
    private fun Workspace.module(kind: ModuleKind) = modules.single { it.kind == kind }

    private fun assertViolates(rule: Rule, action: () -> Unit) =
        assertEquals(rule, assertFailsWith<WorkspaceRuleViolation> { action() }.rule)

    private fun custom(name: String) = Module(Id.random(), ModuleKind.CUSTOM, name)

    @Test
    fun freshWorkspaceHasTheFiveDefaultModules() {
        assertEquals(ModuleKind.entries - ModuleKind.CUSTOM, Workspace.initial().modules.map(Module::kind))
    }

    @Test
    fun renamedProtectedModuleStillCannotBeDeleted() {
        for (kind in ModuleKind.entries.filter(ModuleKind::isProtected)) {
            val initial = Workspace.initial()
            val renamed = initial.rename(initial.module(kind).id, " Health & Medicines 2 ")

            assertEquals("Health & Medicines 2", renamed.module(kind).name)
            assertViolates(Rule.MODULE_PROTECTED) { renamed.delete(renamed.module(kind).id) }
        }
    }

    @Test
    fun healthModuleCanBeDeletedAndRecreatedOnce() {
        val initial = Workspace.initial()
        assertEquals(emptyList(), initial.creatableKinds)

        val without = initial.delete(initial.module(ModuleKind.HEALTH).id)
        assertEquals(listOf(ModuleKind.HEALTH), without.creatableKinds)

        val recreated = without.add(Workspace.template(ModuleKind.HEALTH))
        assertEquals("Health & Medicines", recreated.module(ModuleKind.HEALTH).name)
        assertViolates(Rule.MODULE_ALREADY_PRESENT) { recreated.add(Workspace.template(ModuleKind.HEALTH)) }
    }

    @Test
    fun eleventhModuleIsRejectedUntilASlotIsReleased() {
        val full = (1..5).fold(Workspace.initial()) { workspace, n -> workspace.add(custom("Custom $n")) }
        assertTrue(full.isFull)
        assertEquals(emptyList(), full.creatableKinds)
        assertViolates(Rule.MODULE_LIMIT_REACHED) { full.add(custom("One too many")) }

        val released = full.delete(full.module(ModuleKind.HEALTH).id)
        assertFalse(released.isFull)
        assertTrue(released.add(custom("Fits")).isFull)
    }

    @Test
    fun invalidStoredWorkspacesAreRejected() {
        val modules = Workspace.initial().modules
        assertFailsWith<IllegalArgumentException> { Workspace(modules.drop(1)) }
        assertFailsWith<IllegalArgumentException> { Workspace(modules + Workspace.template(ModuleKind.FOOD)) }
        assertFailsWith<IllegalArgumentException> { Workspace(modules + (1..6).map { custom("Custom $it") }) }
        assertFailsWith<IllegalArgumentException> { Workspace(modules + modules.last()) }
    }

    @Test
    fun invalidNamesAreRejected() {
        val initial = Workspace.initial()
        for (name in listOf("", "   ", "x".repeat(Module.MAX_NAME_LENGTH + 1))) {
            assertFailsWith<IllegalArgumentException> { initial.rename(initial.modules.first().id, name) }
        }
    }

    @Test
    fun unknownModuleIsReported() {
        assertViolates(Rule.MODULE_NOT_FOUND) { Workspace.initial().delete(Id.random()) }
    }
}
