package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Note
import com.example.ui.NoteViewModel
import com.example.ui.NotesFilterMode
import com.example.ui.glass.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesListScreen(
    viewModel: NoteViewModel,
    notes: List<Note>,
    onNoteClick: (Long) -> Unit,
    onCreateNewNoteClick: () -> Unit,
    onOpenWidgetStudioClick: () -> Unit,
    onOpenTrashClick: () -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterMode by viewModel.filterMode.collectAsState()
    val isGridView by viewModel.isGridView.collectAsState()
    val wallpaperTheme by viewModel.wallpaperTheme.collectAsState()
    val isDark = isSystemInDarkTheme()

    var showWallpaperDialog by remember { mutableStateOf(false) }

    GlassBackgroundCanvas(wallpaperTheme = wallpaperTheme) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                GlassTopBar(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { viewModel.searchQuery.value = it },
                    isGridView = isGridView,
                    onToggleLayout = { viewModel.isGridView.value = !isGridView },
                    onOpenWallpaperDialog = { showWallpaperDialog = true },
                    onOpenWidgetStudio = onOpenWidgetStudioClick,
                    onOpenTrash = onOpenTrashClick
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onCreateNewNoteClick,
                    containerColor = GlassGlowCyan,
                    contentColor = Color.Black,
                    shape = CircleShape,
                    modifier = Modifier
                        .testTag("create_note_fab")
                        .shadow(12.dp, CircleShape, spotColor = GlassGlowCyan)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Create New Note",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Category & Filter Bar
                CategoryFilterBar(
                    selectedFilter = filterMode,
                    onFilterSelect = { viewModel.filterMode.value = it }
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (notes.isEmpty()) {
                    EmptyNotesState(
                        filterMode = filterMode,
                        searchQuery = searchQuery,
                        onCreateClick = onCreateNewNoteClick
                    )
                } else {
                    if (isGridView) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(notes, key = { it.id }) { note ->
                                NoteGlassCard(
                                    note = note,
                                    viewModel = viewModel,
                                    onClick = { onNoteClick(note.id) }
                                )
                            }
                        }
                    } else {
                        androidx.compose.foundation.lazy.LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(notes, key = { it.id }) { note ->
                                NoteGlassCard(
                                    note = note,
                                    viewModel = viewModel,
                                    onClick = { onNoteClick(note.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showWallpaperDialog) {
        WallpaperThemeDialog(
            currentTheme = wallpaperTheme,
            onSelectTheme = {
                viewModel.wallpaperTheme.value = it
                showWallpaperDialog = false
            },
            onDismiss = { showWallpaperDialog = false }
        )
    }
}

@Composable
fun GlassTopBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isGridView: Boolean,
    onToggleLayout: () -> Unit,
    onOpenWallpaperDialog: () -> Unit,
    onOpenWidgetStudio: () -> Unit,
    onOpenTrash: () -> Unit
) {
    val isDark = isSystemInDarkTheme()

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        cornerRadius = 24.dp,
        glassAlpha = 0.25f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GlassGlowCyan.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = "Glass Notepad Logo",
                            tint = GlassGlowCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Glass Notepad",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) TextPrimaryDark else TextPrimaryLight
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenWidgetStudio,
                        modifier = Modifier.testTag("glass_widget_studio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Widgets,
                            contentDescription = "Glass Widget Studio",
                            tint = GlassGlowCyan
                        )
                    }

                    IconButton(onClick = onOpenWallpaperDialog) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Background Theme",
                            tint = if (isDark) TextPrimaryDark else TextPrimaryLight
                        )
                    }

                    IconButton(onClick = onToggleLayout) {
                        Icon(
                            imageVector = if (isGridView) Icons.Default.ViewList else Icons.Default.GridView,
                            contentDescription = "Toggle Grid/List View",
                            tint = if (isDark) TextPrimaryDark else TextPrimaryLight
                        )
                    }

                    IconButton(onClick = onOpenTrash) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Trash Bin",
                            tint = if (isDark) TextSecondaryDark else TextSecondaryLight
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Search Bar Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "Search offline notes, tags, checklists...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDark) TextSecondaryDark else TextSecondaryLight
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Icon",
                        tint = GlassGlowCyan
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear Search",
                                tint = if (isDark) TextSecondaryDark else TextSecondaryLight
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GlassGlowCyan,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                    focusedContainerColor = Color.Black.copy(alpha = 0.15f),
                    unfocusedContainerColor = Color.Black.copy(alpha = 0.1f),
                    focusedTextColor = if (isDark) TextPrimaryDark else TextPrimaryLight,
                    unfocusedTextColor = if (isDark) TextPrimaryDark else TextPrimaryLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notes_search_input")
            )
        }
    }
}

@Composable
fun CategoryFilterBar(
    selectedFilter: NotesFilterMode,
    onFilterSelect: (NotesFilterMode) -> Unit
) {
    val filters = listOf(
        NotesFilterMode.All to "All Notes",
        NotesFilterMode.Pinned to "Pinned 📌",
        NotesFilterMode.Checklists to "Checklists 🛒",
        NotesFilterMode.Category("Ideas") to "Ideas 💡",
        NotesFilterMode.Category("Work") to "Work 💼",
        NotesFilterMode.Category("Personal") to "Personal 👤",
        NotesFilterMode.Category("Tasks") to "Tasks ✅",
        NotesFilterMode.Archive to "Archive 📦"
    )

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(filters) { (mode, label) ->
            val isSelected = selectedFilter == mode
            GlassChip(
                label = label,
                isSelected = isSelected,
                onClick = { onFilterSelect(mode) }
            )
        }
    }
}

@Composable
fun GlassChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isSelected) GlassGlowCyan else Color.White.copy(alpha = if (isDark) 0.12f else 0.4f)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.Black else if (isDark) TextPrimaryDark else TextPrimaryLight
        )
    }
}

@Composable
fun NoteGlassCard(
    note: Note,
    viewModel: NoteViewModel,
    onClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val checklist = remember(note.checklistJson) {
        NoteViewModel.parseChecklist(note.checklistJson)
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("note_item_card_${note.id}"),
        colorIndex = note.colorIndex,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header Row: Category Badge & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(getGlassColorGlow(note.colorIndex).copy(alpha = 0.25f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = note.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = getGlassColorGlow(note.colorIndex)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.togglePinNote(note) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (note.isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin Note",
                            tint = if (note.isPinned) GlassGlowCyan else (if (isDark) TextSecondaryDark else TextSecondaryLight),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = { viewModel.moveNoteToTrash(note) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete Note",
                            tint = if (isDark) TextSecondaryDark else TextSecondaryLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title
            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) TextPrimaryDark else TextPrimaryLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Body or Checklist Preview
            if (checklist.isNotEmpty()) {
                val doneCount = checklist.count { it.isDone }
                val totalCount = checklist.size
                val progress = if (totalCount > 0) doneCount.toFloat() / totalCount else 0f

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Checklist ($doneCount/$totalCount)",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlassGlowCyan
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = GlassGlowCyan,
                        trackColor = Color.White.copy(alpha = 0.2f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    checklist.take(2).forEach { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = if (item.isDone) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (item.isDone) GlassGlowCyan else (if (isDark) TextSecondaryDark else TextSecondaryLight),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = item.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDark) TextSecondaryDark else TextSecondaryLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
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

@Composable
fun EmptyNotesState(
    filterMode: NotesFilterMode,
    searchQuery: String,
    onCreateClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.NoteAdd,
                    contentDescription = null,
                    tint = GlassGlowCyan,
                    modifier = Modifier.size(64.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (searchQuery.isNotBlank()) "No Matching Notes Found" else "Your Glass Canvas is Empty",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) TextPrimaryDark else TextPrimaryLight
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (searchQuery.isNotBlank())
                        "Try adjusting your search or category filter."
                    else
                        "Create clean offline notes, to-do lists, and pin them to your Glass Widget.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDark) TextSecondaryDark else TextSecondaryLight,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onCreateClick,
                    colors = ButtonDefaults.buttonColors(containerColor = GlassGlowCyan, contentColor = Color.Black),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Create Note", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun WallpaperThemeDialog(
    currentTheme: WallpaperTheme,
    onSelectTheme: (WallpaperTheme) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E293B),
        title = {
            Text(
                text = "Glass Backdrop Theme",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryDark
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                WallpaperTheme.entries.forEach { theme ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTheme(theme) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = theme == currentTheme,
                            onClick = { onSelectTheme(theme) },
                            colors = RadioButtonDefaults.colors(selectedColor = GlassGlowCyan)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = theme.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimaryDark
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Close", color = GlassGlowCyan)
            }
        }
    )
}
