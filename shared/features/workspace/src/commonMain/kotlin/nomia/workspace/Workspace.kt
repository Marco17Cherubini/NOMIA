package nomia.workspace

import nomia.core.Id

/** What a module is. Identity and protection depend on the kind, never on the displayed name. */
enum class ModuleKind(val isProtected: Boolean) {
    FOOD(isProtected = true),
    FINANCE(isProtected = true),
    DOCUMENTS(isProtected = true),
    SCHEDULE(isProtected = true),
    HEALTH(isProtected = false),

    /** Reserved for user-defined modules. Their editor is deferred, so the application does not offer them yet. */
    CUSTOM(isProtected = false),
}

data class Module(val id: Id, val kind: ModuleKind, val name: String) {
    init {
        require(name == name.trim() && name.length in 1..MAX_NAME_LENGTH) { "Invalid module name" }
    }

    companion object {
        const val MAX_NAME_LENGTH = 40
    }
}

class WorkspaceRuleViolation(val rule: Rule) : Exception(rule.name) {
    enum class Rule { MODULE_LIMIT_REACHED, MODULE_ALREADY_PRESENT, MODULE_PROTECTED, MODULE_NOT_FOUND }
}

/** The user's modules in display order. Every operation returns a workspace that satisfies all rules. */
data class Workspace(val modules: List<Module>) {
    init {
        require(modules.size <= MAX_MODULES) { "Too many modules" }
        require(modules.distinctBy(Module::id).size == modules.size) { "Duplicate module identifier" }
        val builtIn = modules.map(Module::kind).filter { it != ModuleKind.CUSTOM }
        require(builtIn.distinct().size == builtIn.size) { "Duplicate built-in module" }
        require(builtIn.containsAll(ModuleKind.entries.filter(ModuleKind::isProtected))) { "Core module missing" }
    }

    val isFull: Boolean get() = modules.size == MAX_MODULES

    /** Templates the creation interface can offer now. */
    val creatableKinds: List<ModuleKind>
        get() = if (isFull) emptyList() else listOf(ModuleKind.HEALTH) - modules.map(Module::kind).toSet()

    fun add(module: Module): Workspace {
        if (isFull) violated(WorkspaceRuleViolation.Rule.MODULE_LIMIT_REACHED)
        if (module.kind != ModuleKind.CUSTOM && modules.any { it.kind == module.kind }) {
            violated(WorkspaceRuleViolation.Rule.MODULE_ALREADY_PRESENT)
        }
        return Workspace(modules + module)
    }

    fun rename(id: Id, name: String): Workspace {
        val target = find(id)
        return Workspace(modules.map { if (it == target) it.copy(name = name.trim()) else it })
    }

    fun delete(id: Id): Workspace {
        val target = find(id)
        if (target.kind.isProtected) violated(WorkspaceRuleViolation.Rule.MODULE_PROTECTED)
        return Workspace(modules - target)
    }

    private fun find(id: Id): Module =
        modules.find { it.id == id } ?: violated(WorkspaceRuleViolation.Rule.MODULE_NOT_FOUND)

    private fun violated(rule: WorkspaceRuleViolation.Rule): Nothing = throw WorkspaceRuleViolation(rule)

    companion object {
        /** Fixed product limit; deliberately not configurable. */
        const val MAX_MODULES = 10

        private val DEFAULT_NAMES =
            mapOf(
                ModuleKind.FOOD to "Food & Groceries",
                ModuleKind.FINANCE to "Personal Finance",
                ModuleKind.DOCUMENTS to "Documents & Administration",
                ModuleKind.SCHEDULE to "Schedule Management",
                ModuleKind.HEALTH to "Health & Medicines",
            )

        /** The initial name of a built-in module; the user can change it. */
        fun defaultName(kind: ModuleKind): String = DEFAULT_NAMES.getValue(kind)

        fun template(kind: ModuleKind): Module = Module(Id.random(), kind, defaultName(kind))

        /** The five modules of a fresh installation. */
        fun initial(): Workspace = Workspace(DEFAULT_NAMES.keys.map(::template))
    }
}

interface WorkspaceRepository {
    /** The stored workspace, created with the default modules on first use. */
    suspend fun load(): Workspace

    /** Applies [change] atomically: concurrent updates see each other's results. */
    suspend fun update(change: (Workspace) -> Workspace): Workspace
}
