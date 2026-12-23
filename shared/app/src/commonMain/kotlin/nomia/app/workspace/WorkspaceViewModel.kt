package nomia.app.workspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import nomia.core.Id
import nomia.workspace.ModuleKind
import nomia.workspace.Workspace
import nomia.workspace.WorkspaceRepository

sealed interface WorkspaceState {
    data object Loading : WorkspaceState

    data object LoadFailed : WorkspaceState

    /** @property changeFailed the last change was not saved; the shown workspace is still the stored one */
    data class Ready(val workspace: Workspace, val changeFailed: Boolean = false) : WorkspaceState
}

/** @param openRepository opens the stored data; it may fail, for example when the database key is unavailable */
class WorkspaceViewModel(private val openRepository: suspend () -> WorkspaceRepository) : ViewModel() {
    private val mutableState = MutableStateFlow<WorkspaceState>(WorkspaceState.Loading)
    val state: StateFlow<WorkspaceState> = mutableState.asStateFlow()

    private var repository: WorkspaceRepository? = null

    init {
        load()
    }

    fun load() {
        mutableState.value = WorkspaceState.Loading
        launchHandling(onFailure = { WorkspaceState.LoadFailed }) {
            val opened = repository ?: openRepository().also { repository = it }
            WorkspaceState.Ready(opened.load())
        }
    }

    fun add(kind: ModuleKind) = change { it.add(Workspace.template(kind)) }

    fun rename(id: Id, name: String) = change { it.rename(id, name) }

    fun delete(id: Id) = change { it.delete(id) }

    fun dismissFailure() {
        (state.value as? WorkspaceState.Ready)?.let { mutableState.value = it.copy(changeFailed = false) }
    }

    private fun change(change: (Workspace) -> Workspace) {
        val current = state.value as? WorkspaceState.Ready ?: return
        val opened = repository ?: return
        launchHandling(onFailure = { current.copy(changeFailed = true) }) {
            WorkspaceState.Ready(opened.update(change))
        }
    }

    private fun launchHandling(onFailure: () -> WorkspaceState, action: suspend () -> WorkspaceState) {
        viewModelScope.launch {
            mutableState.value =
                try {
                    action()
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    // Details are not logged: messages of storage errors may contain user data.
                    onFailure()
                }
        }
    }
}
