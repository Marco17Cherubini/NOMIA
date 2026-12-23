package nomia.data

import nomia.core.Id
import nomia.data.db.NomiaDatabase
import nomia.workspace.Module
import nomia.workspace.ModuleKind
import nomia.workspace.Workspace
import nomia.workspace.WorkspaceRepository

internal class SqlWorkspaceRepository(private val storage: Storage) : WorkspaceRepository {
    override suspend fun load(): Workspace = update { it }

    override suspend fun update(change: (Workspace) -> Workspace): Workspace =
        storage.write {
            transactionWithResult {
                // Core modules cannot be deleted, so an empty table can only mean a new installation.
                val stored = storedWorkspace()
                val changed = change(stored ?: Workspace.initial())
                if (changed != stored) replaceWorkspace(changed)
                changed
            }
        }
}

internal fun NomiaDatabase.storedWorkspace(): Workspace? {
    val modules =
        workspaceQueries
            .selectModules { id, kind, name -> Module(Id.parse(id), ModuleKind.valueOf(kind), name) }
            .executeAsList()
    return if (modules.isEmpty()) null else Workspace(modules)
}

/** Rewrites the whole table; it never holds more than [Workspace.MAX_MODULES] rows. */
internal fun NomiaDatabase.replaceWorkspace(workspace: Workspace) {
    workspaceQueries.deleteModules()
    workspace.modules.forEachIndexed { position, module ->
        workspaceQueries.insertModule(module.id.value, module.kind.name, module.name, position.toLong())
    }
}
