package nomia.app.workspace

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import nomia.app.resources.Res
import nomia.app.resources.add_module
import nomia.app.resources.app_name
import nomia.app.resources.change_failed
import nomia.app.resources.delete
import nomia.app.resources.dismiss
import nomia.app.resources.load_failed
import nomia.app.resources.loading
import nomia.app.resources.module_options
import nomia.app.resources.rename
import nomia.app.resources.retry
import nomia.app.resources.workspace_complete
import nomia.app.resources.workspace_full
import nomia.app.theme.MinimumTouchTarget
import nomia.app.theme.NomiaIcons
import nomia.app.theme.Spacing
import nomia.app.theme.moduleTone
import nomia.workspace.Module
import nomia.workspace.Workspace
import org.jetbrains.compose.resources.stringResource

/** What the user is doing on top of the grid; at most one dialog is open. */
private sealed interface Dialog {
    data object Add : Dialog

    data class Rename(val module: Module) : Dialog

    data class Delete(val module: Module) : Dialog
}

@Composable
fun WorkspaceScreen(viewModel: WorkspaceViewModel) {
    val state by viewModel.state.collectAsState()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            when (val current = state) {
                WorkspaceState.Loading -> LoadingIndicator()
                WorkspaceState.LoadFailed -> LoadFailure(onRetry = viewModel::load)
                is WorkspaceState.Ready -> WorkspaceContent(current, viewModel)
            }
        }
    }
}

@Composable
private fun WorkspaceContent(state: WorkspaceState.Ready, viewModel: WorkspaceViewModel) {
    var dialog by remember { mutableStateOf<Dialog?>(null) }
    val workspace = state.workspace

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Header(canAdd = workspace.creatableKinds.isNotEmpty(), onAdd = { dialog = Dialog.Add })
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minimumCardWidth()),
                contentPadding = PaddingValues(Spacing.medium),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(workspace.modules, key = { it.id.value }) { module ->
                    ModuleCard(
                        module = module,
                        onRename = { dialog = Dialog.Rename(module) },
                        onDelete = { dialog = Dialog.Delete(module) },
                        modifier = Modifier.animateItem(),
                    )
                }
                if (workspace.creatableKinds.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) { WhyNothingCanBeAdded(workspace) }
                }
            }
        }
        if (state.changeFailed) {
            Snackbar(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(Spacing.medium)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                dismissAction = { TextButton(viewModel::dismissFailure) { Text(stringResource(Res.string.dismiss)) } },
            ) { Text(stringResource(Res.string.change_failed)) }
        }
    }

    val close = { dialog = null }
    when (val open = dialog) {
        null -> Unit
        Dialog.Add -> AddModuleDialog(workspace.creatableKinds, onAdd = viewModel::add, onClose = close)
        is Dialog.Rename -> RenameDialog(open.module, onRename = viewModel::rename, onClose = close)
        is Dialog.Delete -> DeleteDialog(open.module, onDelete = viewModel::delete, onClose = close)
    }
}

/** Two columns on phones and more on larger windows; with very large text one column, so words are not broken. */
@Composable
private fun minimumCardWidth(): Dp {
    val fontScale = LocalDensity.current.fontScale
    return if (fontScale < LARGE_TEXT_SCALE) 148.dp else 148.dp * fontScale
}

private const val LARGE_TEXT_SCALE = 1.5f

/** Explains the disabled plus button. */
@Composable
private fun WhyNothingCanBeAdded(workspace: Workspace) {
    Text(
        text =
            if (workspace.isFull) {
                stringResource(Res.string.workspace_full, Workspace.MAX_MODULES)
            } else {
                stringResource(Res.string.workspace_complete)
            },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = Spacing.small),
    )
}

@Composable
private fun Header(canAdd: Boolean, onAdd: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = Spacing.large, end = Spacing.medium, top = Spacing.medium),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(Res.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        FilledIconButton(onAdd, Modifier.size(MinimumTouchTarget), enabled = canAdd) {
            Icon(NomiaIcons.Plus, stringResource(Res.string.add_module))
        }
    }
}

@Composable
private fun ModuleCard(module: Module, onRename: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val tone = moduleTone(module.kind)
    Surface(
        modifier = modifier.squareOrTaller(),
        shape = MaterialTheme.shapes.large,
        color = tone.surface,
        contentColor = tone.content,
    ) {
        Column(verticalArrangement = Arrangement.SpaceBetween) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Icon(
                    NomiaIcons.of(module.kind),
                    contentDescription = null,
                    modifier = Modifier.padding(start = Spacing.medium, top = Spacing.medium).size(36.dp),
                )
                ModuleMenu(module, onRename, onDelete)
            }
            Text(
                module.name,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(Spacing.medium),
            )
        }
    }
}

/** Fills the width and is square, unless text needs more height or the card is too wide for a square. */
private fun Modifier.squareOrTaller() =
    layout { measurable, constraints ->
        val width = constraints.maxWidth
        val minHeight = minOf(width, 240.dp.roundToPx())
        val placeable = measurable.measure(Constraints(minWidth = width, maxWidth = width, minHeight = minHeight))
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

@Composable
private fun ModuleMenu(module: Module, onRename: () -> Unit, onDelete: () -> Unit) {
    var isOpen by remember { mutableStateOf(false) }
    val choose = { action: () -> Unit ->
        isOpen = false
        action()
    }
    Box {
        IconButton({ isOpen = true }, Modifier.size(MinimumTouchTarget)) {
            Icon(NomiaIcons.More, stringResource(Res.string.module_options, module.name))
        }
        DropdownMenu(isOpen, onDismissRequest = { isOpen = false }) {
            DropdownMenuItem({ Text(stringResource(Res.string.rename)) }, onClick = { choose(onRename) })
            if (!module.kind.isProtected) {
                DropdownMenuItem(
                    { Text(stringResource(Res.string.delete), color = MaterialTheme.colorScheme.error) },
                    onClick = { choose(onDelete) },
                )
            }
        }
    }
}

@Composable
private fun LoadingIndicator() {
    val description = stringResource(Res.string.loading)
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.semantics { contentDescription = description })
    }
}

@Composable
private fun LoadFailure(onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(Spacing.large),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(Res.string.load_failed), textAlign = TextAlign.Center)
        Button(onRetry) { Text(stringResource(Res.string.retry)) }
    }
}
