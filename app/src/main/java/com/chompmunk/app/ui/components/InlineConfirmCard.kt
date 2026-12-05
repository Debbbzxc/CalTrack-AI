package com.chompmunk.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.chompmunk.app.domain.ParsedFoodItem
import dev.chrisbanes.haze.HazeState
import java.text.NumberFormat
import java.util.Locale

@Composable
fun InlineConfirmCard(
    items: List<ParsedFoodItem>,
    onUpdateItem: (ParsedFoodItem) -> Unit,
    onRemoveItem: (Long) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null
) {
    var editingId by remember(items.map { it.id }) { mutableStateOf<Long?>(null) }
    val totalKcal = items.sumOf { it.calories }
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())
    val shape = RoundedCornerShape(24.dp)
    val haptic = LocalHapticFeedback.current

    val content: @Composable () -> Unit = {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedMascot(
                        mood = MascotMood.CELEBRATING,
                        size = 38.dp,
                        contentDescription = null
                    )
                    Text(
                        text = if (items.size == 1) "Confirm 1 item" else "Confirm ${items.size} items",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "${numberFmt.format(totalKcal)} kcal",
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            items.forEachIndexed { index, item ->
                if (index > 0) {
                    IosInsetDivider(
                        startIndent = 0.dp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
                if (editingId == item.id) {
                    InlineItemEditor(
                        item = item,
                        onSave = { updated ->
                            onUpdateItem(updated)
                            editingId = null
                        },
                        onCancelEdit = { editingId = null }
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${item.portion} • ${numberFmt.format(item.calories)} kcal",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { editingId = item.id },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit ${item.name}",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (items.size > 1) {
                            IconButton(
                                onClick = { onRemoveItem(item.id) },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove ${item.name}",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onConfirm()
                    },
                    modifier = Modifier
                        .weight(1.45f)
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log ${numberFmt.format(totalKcal)} kcal")
                }
            }
        }
    }

    if (hazeState != null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .liquidGlassSurface(
                    hazeState = hazeState,
                    shape = shape,
                    emphasized = true,
                    elevated = true
                )
        ) {
            content()
        }
    } else {
        IosGroupedSection(
            modifier = modifier,
            shape = shape
        ) {
            content()
        }
    }
}

@Composable
private fun InlineItemEditor(
    item: ParsedFoodItem,
    onSave: (ParsedFoodItem) -> Unit,
    onCancelEdit: () -> Unit
) {
    var name by remember(item.id) { mutableStateOf(item.name) }
    var portion by remember(item.id) { mutableStateOf(item.portion) }
    var caloriesText by remember(item.id) { mutableStateOf(item.calories.toString()) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Food") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = portion,
                onValueChange = { portion = it },
                label = { Text("Portion") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = caloriesText,
                onValueChange = { caloriesText = it.filter(Char::isDigit).take(5) },
                label = { Text("kcal") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.weight(0.8f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            OutlinedButton(
                onClick = onCancelEdit,
                shape = RoundedCornerShape(12.dp)
            ) { Text("Back") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    val parsedCal = caloriesText.toIntOrNull() ?: item.calories
                    onSave(
                        item.copy(
                            name = name.trim().ifEmpty { item.name },
                            portion = portion.trim().ifEmpty { item.portion },
                            calories = parsedCal.coerceAtLeast(0)
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Apply")
            }
        }
    }
}
