package nomia.app

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import nomia.app.theme.NomiaTheme
import nomia.app.workspace.WorkspaceScreen
import nomia.app.workspace.WorkspaceViewModel
import nomia.workspace.WorkspaceRepository

/** Root of the shared interface. The platform shell supplies the stored data. */
@Composable
fun NomiaApp(openWorkspace: suspend () -> WorkspaceRepository) {
    NomiaTheme {
        WorkspaceScreen(viewModel { WorkspaceViewModel(openWorkspace) })
    }
}
