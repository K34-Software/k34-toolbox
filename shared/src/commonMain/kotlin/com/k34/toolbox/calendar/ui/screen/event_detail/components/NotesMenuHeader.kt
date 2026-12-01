package com.k34.toolbox.calendar.ui.screen.event_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.k34.toolbox.calendar.i18n.calendarComponentsStrings
import com.k34.toolbox.core.designsystem.K34Spacing
import org.jetbrains.compose.resources.painterResource
import toolbox.shared.generated.resources.Res
import toolbox.shared.generated.resources.ic_menu_dots
import toolbox.shared.generated.resources.ic_note
import toolbox.shared.generated.resources.ic_pin
import toolbox.shared.generated.resources.ic_plus

@Composable
fun NotesMenuHeader(
    linkedNotesCount: Int,
    showNotesMenu: Boolean,
    onMenuToggle: () -> Unit,
    onNewNotebook: () -> Unit,
    onNewNote: () -> Unit,
    onSelectNote: () -> Unit = {}
) {
    val strings = calendarComponentsStrings()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(K34Spacing.xs),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_note),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Text(strings.notesCountTitle(linkedNotesCount), style = MaterialTheme.typography.labelMedium)
        }
        Box {
            IconButton(onClick = onMenuToggle, modifier = Modifier.size(20.dp)) {
                Icon(
                    painter = painterResource(Res.drawable.ic_menu_dots),
                    contentDescription = strings.notesMenuDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.width(18.dp).height(18.dp)
                )
            }
            DropdownMenu(
                expanded = showNotesMenu,
                onDismissRequest = onMenuToggle,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {


                DropdownMenuItem(
                    text = { Text(strings.newNoteOption) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(Res.drawable.ic_plus),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = {
                        onNewNote()
                        onMenuToggle()
                    },
                    contentPadding = PaddingValues(
                        horizontal = K34Spacing.md,
                        vertical = K34Spacing.sm)
                    , modifier = Modifier.height(32.dp)
                )
                DropdownMenuItem(
                    text = { Text(strings.selectNoteOption) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(Res.drawable.ic_pin),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = {
                        onSelectNote()
                        onMenuToggle()
                    },
                    contentPadding = PaddingValues(horizontal = K34Spacing.md,
                    vertical = K34Spacing.sm)
                , modifier = Modifier.height(32.dp)
                )
            }
        }
    }
}
