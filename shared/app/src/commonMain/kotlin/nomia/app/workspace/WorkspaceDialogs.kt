package nomia.app.workspace

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import nomia.app.resources.Res
import nomia.app.resources.add_module_title
import nomia.app.resources.cancel
import nomia.app.resources.delete
import nomia.app.resources.delete_explanation
import nomia.app.resources.delete_title
import nomia.app.resources.health_template_description
import nomia.app.resources.module_name
import nomia.app.resources.rename_title
import nomia.app.resources.save
import nomia.app.theme.NomiaIcons
import nomia.app.theme.Spacing
import nomia.app.theme.moduleTone
import nomia.core.Id
import nomia.workspace.Module
import nomia.workspace.ModuleKind
import nomia.workspace.Workspace
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AddModuleDialog(kinds: List<ModuleKind>, onAdd: (ModuleKind) -> Unit, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(Res.string.add_module_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
                kinds.forEach { kind ->
                    TemplateOption(kind) {
                        onAdd(kind)
                        onClose()
                    }
                }
            }
        },
        confirmButton = { TextButton(onClose) { Text(stringResource(Res.string.cancel)) } },
    )
}

@Composable
private fun TemplateOption(kind: ModuleKind, onClick: () -> Unit) {
    val tone = moduleTone(kind)
    Surface(onClick, shape = MaterialTheme.shapes.medium, color = tone.surface, contentColor = tone.content) {
        Row(
            Modifier.fillMaxWidth().padding(Spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(NomiaIcons.of(kind), contentDescription = null)
            Column {
                Text(Workspace.defaultName(kind), style = MaterialTheme.typography.titleMedium)
                if (kind == ModuleKind.HEALTH) {
                    Text(
                        stringResource(Res.string.health_template_description),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
internal fun RenameDialog(module: Module, onRename: (Id, String) -> Unit, onClose: () -> Unit) {
    var name by remember { mutableStateOf(module.name) }
    val isValid = name.trim().length in 1..Module.MAX_NAME_LENGTH
    val save = {
        onRename(module.id, name)
        onClose()
    }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(Res.string.rename_title)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(Res.string.module_name)) },
                supportingText = { Text("${name.trim().length} / ${Module.MAX_NAME_LENGTH}") },
                isError = !isValid,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions { if (isValid) save() },
            )
        },
        confirmButton = { TextButton(save, enabled = isValid) { Text(stringResource(Res.string.save)) } },
        dismissButton = { TextButton(onClose) { Text(stringResource(Res.string.cancel)) } },
    )
}

@Composable
internal fun DeleteDialog(module: Module, onDelete: (Id) -> Unit, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(Res.string.delete_title, module.name)) },
        text = { Text(stringResource(Res.string.delete_explanation)) },
        confirmButton = {
            TextButton({
                onDelete(module.id)
                onClose()
            }) { Text(stringResource(Res.string.delete), color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onClose) { Text(stringResource(Res.string.cancel)) } },
    )
}
