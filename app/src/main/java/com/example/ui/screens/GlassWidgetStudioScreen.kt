package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Note
import com.example.ui.NoteViewModel
import com.example.ui.glass.*
import com.example.ui.theme.*

enum class WidgetPreset(val title: String, val sizeLabel: String) {
    COMPACT("Compact Card", "2x2 Grid"),
    MEDIUM("Medium Note Banner", "4x2 Banner"),
    EXPANDED("Expanded Dashboard", "4x4 Live Sheet")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassWidgetStudioScreen(
    viewModel: NoteViewModel,
    notes: List<Note>,
    onBackClick: () -> Unit,
    onCreateNewNoteClick: () -> Unit
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val wallpaperTheme by viewModel.wallpaperTheme.collectAsState()

    var selectedPreset by remember { mutableStateOf(WidgetPreset.MEDIUM) }
    var glassOpacity by remember { mutableFloatStateOf(0.35f) }
    var selectedNoteId by remember { mutableStateOf<Long?>(notes.firstOrNull { it.isPinned }?.id ?: notes.firstOrNull()?.id) }

    val activeWidgetNote = remember(selectedNoteId, notes) {
        notes.firstOrNull { it.id == selectedNoteId } ?: notes.firstOrNull()
    }

    GlassBackgroundCanvas(wallpaperTheme = wallpaperTheme) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    cornerRadius = 24.dp,
                    glassAlpha = 0.25f
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBackClick) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back",
                                    tint = if (isDark) TextPrimaryDark else TextPrimaryLight
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(
                                    text = "Glass Widget Studio",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) TextPrimaryDark else TextPrimaryLight
                                )
                                Text(
                                    text = "Interactive Frosted Glass Widget Preview",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GlassGlowCyan
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                if (activeWidgetNote != null) {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("Glass Quick Note", "${activeWidgetNote.title}\n\n${activeWidgetNote.content}")
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "Copied Glass Note to Clipboard!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Note",
                                tint = GlassGlowCyan
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Interactive Glass Widget Device Stage
                item {
                    Text(
                        text = "LIVE DESKTOP PREVIEW",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GlassGlowCyan,
                        modifier = Modifier.padding(start = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    GlassWidgetDeviceStage(
                        note = activeWidgetNote,
                        preset = selectedPreset,
                        glassOpacity = glassOpacity,
                        viewModel = viewModel
                    )
                }

                // Widget Size Presets Selector
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "Widget Size Preset",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) TextPrimaryDark else TextPrimaryLight
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                WidgetPreset.entries.forEach { preset ->
                                    val isSelected = selectedPreset == preset
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSelected) GlassGlowCyan else Color.White.copy(alpha = if (isDark) 0.12f else 0.4f)
                                            )
                                            .clickable { selectedPreset = preset }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = preset.title,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.Black else if (isDark) TextPrimaryDark else TextPrimaryLight
                                            )
                                            Text(
                                                text = preset.sizeLabel,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isSelected) Color.DarkGray else (if (isDark) TextSecondaryDark else TextSecondaryLight)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Glass Translucency Slider
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Frosted Glass Opacity",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) TextPrimaryDark else TextPrimaryLight
                                )
                                Text(
                                    text = "${(glassOpacity * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GlassGlowCyan
                                )
                            }
                            Slider(
                                value = glassOpacity,
                                onValueChange = { glassOpacity = it },
                                valueRange = 0.15f..0.85f,
                                colors = SliderDefaults.colors(
                                    thumbColor = GlassGlowCyan,
                                    activeTrackColor = GlassGlowCyan
                                )
                            )
                        }
                    }
                }

                // Note Selector for Glass Widget
                item {
                    Text(
                        text = "Select Note to Pin on Glass Widget",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) TextPrimaryDark else TextPrimaryLight,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    if (notes.isEmpty()) {
                        Button(
                            onClick = onCreateNewNoteClick,
                            colors = ButtonDefaults.buttonColors(containerColor = GlassGlowCyan, contentColor = Color.Black),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Create a Note to Pin")
                        }
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(notes, key = { it.id }) { itemNote ->
                                val isSelected = selectedNoteId == itemNote.id
                                GlassCard(
                                    modifier = Modifier
                                        .width(160.dp)
                                        .height(110.dp),
                                    colorIndex = itemNote.colorIndex,
                                    glassAlpha = if (isSelected) 0.5f else 0.2f,
                                    borderAlpha = if (isSelected) 0.9f else 0.3f,
                                    onClick = { selectedNoteId = itemNote.id }
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = itemNote.category,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = getGlassColorGlow(itemNote.colorIndex)
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = GlassGlowCyan,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = itemNote.title,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) TextPrimaryDark else TextPrimaryLight,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = itemNote.content.ifBlank { "Checklist note" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isDark) TextSecondaryDark else TextSecondaryLight,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun GlassWidgetDeviceStage(
    note: Note?,
    preset: WidgetPreset,
    glassOpacity: Float,
    viewModel: NoteViewModel
) {
    val isDark = isSystemInDarkTheme()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        if (note == null) {
            Text(
                text = "No note selected for Glass Widget",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryDark
            )
        } else {
            val checklist = remember(note.checklistJson) {
                NoteViewModel.parseChecklist(note.checklistJson)
            }

            when (preset) {
                WidgetPreset.COMPACT -> {
                    GlassCard(
                        modifier = Modifier
                            .size(160.dp)
                            .testTag("glass_widget_compact"),
                        cornerRadius = 22.dp,
                        colorIndex = note.colorIndex,
                        glassAlpha = glassOpacity
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Widgets,
                                    contentDescription = null,
                                    tint = GlassGlowCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = note.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = getGlassColorGlow(note.colorIndex)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) TextPrimaryDark else TextPrimaryLight,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = note.content,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDark) TextSecondaryDark else TextSecondaryLight,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                WidgetPreset.MEDIUM -> {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .testTag("glass_widget_medium"),
                        cornerRadius = 22.dp,
                        colorIndex = note.colorIndex,
                        glassAlpha = glassOpacity
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.PushPin,
                                        contentDescription = null,
                                        tint = GlassGlowCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = note.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) TextPrimaryDark else TextPrimaryLight,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(getGlassColorGlow(note.colorIndex).copy(alpha = 0.25f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "GLASS WIDGET",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = getGlassColorGlow(note.colorIndex)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            if (checklist.isNotEmpty()) {
                                checklist.take(2).forEach { item ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.updateChecklistItemDone(note, item.id, !item.isDone)
                                            }
                                            .padding(vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (item.isDone) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (item.isDone) GlassGlowCyan else (if (isDark) TextSecondaryDark else TextSecondaryLight),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = item.text,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isDark) TextPrimaryDark else TextPrimaryLight,
                                            maxLines = 1
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = note.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isDark) TextSecondaryDark else TextSecondaryLight,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                WidgetPreset.EXPANDED -> {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .testTag("glass_widget_expanded"),
                        cornerRadius = 24.dp,
                        colorIndex = note.colorIndex,
                        glassAlpha = glassOpacity
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = note.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) TextPrimaryDark else TextPrimaryLight
                                    )
                                    Text(
                                        text = "Interactive Glass Quick Sheet",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GlassGlowCyan
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = GlassGlowCyan
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (checklist.isNotEmpty()) {
                                checklist.forEach { item ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.updateChecklistItemDone(note, item.id, !item.isDone)
                                            }
                                            .padding(vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (item.isDone) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (item.isDone) GlassGlowCyan else (if (isDark) TextSecondaryDark else TextSecondaryLight),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = item.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isDark) TextPrimaryDark else TextPrimaryLight
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = note.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isDark) TextSecondaryDark else TextSecondaryLight,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
