package com.example.ui.screens

import android.content.Context
import android.content.Intent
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChecklistItem
import com.example.data.Note
import com.example.ui.NoteViewModel
import com.example.ui.glass.*
import com.example.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    noteId: Long?,
    viewModel: NoteViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val wallpaperTheme by viewModel.wallpaperTheme.collectAsState()

    var note by remember { mutableStateOf<Note?>(null) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }
    var colorIndex by remember { mutableIntStateOf(0) }
    var isPinned by remember { mutableStateOf(false) }
    var isArchived by remember { mutableStateOf(false) }
    var checklist by remember { mutableStateOf<List<ChecklistItem>>(emptyList()) }
    var newChecklistText by remember { mutableStateOf("") }
    var isChecklistMode by remember { mutableStateOf(false) }

    // Load Note if Editing
    LaunchedEffect(noteId) {
        if (noteId != null && noteId > 0) {
            viewModel.getNoteById(noteId).collect { loaded ->
                if (loaded != null) {
                    note = loaded
                    title = loaded.title
                    content = loaded.content
                    category = loaded.category
                    colorIndex = loaded.colorIndex
                    isPinned = loaded.isPinned
                    isArchived = loaded.isArchived
                    val parsedChecklist = NoteViewModel.parseChecklist(loaded.checklistJson)
                    checklist = parsedChecklist
                    if (parsedChecklist.isNotEmpty()) {
                        isChecklistMode = true
                    }
                }
            }
        }
    }

    fun saveNote() {
        if (noteId == null || noteId == 0L) {
            viewModel.createNewNote(
                title = title,
                content = content,
                category = category,
                colorIndex = colorIndex,
                isPinned = isPinned,
                checklist = checklist
            )
        } else {
            viewModel.updateExistingNote(
                id = noteId,
                title = title,
                content = content,
                category = category,
                colorIndex = colorIndex,
                isPinned = isPinned,
                isArchived = isArchived,
                checklist = checklist
            )
        }
        onBackClick()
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
                            Text(
                                text = if (noteId == null || noteId == 0L) "New Glass Note" else "Edit Glass Note",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) TextPrimaryDark else TextPrimaryLight
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { isPinned = !isPinned }) {
                                Icon(
                                    imageVector = if (isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                                    contentDescription = "Pin Note",
                                    tint = if (isPinned) GlassGlowCyan else (if (isDark) TextSecondaryDark else TextSecondaryLight)
                                )
                            }

                            IconButton(onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, title)
                                    putExtra(Intent.EXTRA_TEXT, "$title\n\n$content")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Glass Note"))
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share Note",
                                    tint = if (isDark) TextPrimaryDark else TextPrimaryLight
                                )
                            }

                            Button(
                                onClick = { saveNote() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GlassGlowCyan,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("save_note_button")
                            ) {
                                Text(text = "Save", fontWeight = FontWeight.Bold)
                            }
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Glass Color Palette Picker
                item {
                    Text(
                        text = "Glass Tint & Accent Glow",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) TextSecondaryDark else TextSecondaryLight,
                        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                    )
                    GlassColorPickerRow(
                        selectedColorIndex = colorIndex,
                        onColorSelect = { colorIndex = it }
                    )
                }

                // Category Chips Selector
                item {
                    Text(
                        text = "Category Tag",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) TextSecondaryDark else TextSecondaryLight,
                        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                    )
                    CategoryPickerRow(
                        selectedCategory = category,
                        onCategorySelect = { category = it }
                    )
                }

                // Title Input Field
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        colorIndex = colorIndex,
                        cornerRadius = 20.dp
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            placeholder = {
                                Text(
                                    text = "Note Title...",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) TextSecondaryDark else TextSecondaryLight
                                )
                            },
                            textStyle = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) TextPrimaryDark else TextPrimaryLight
                            ),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp)
                                .testTag("note_title_input")
                        )
                    }
                }

                // Mode Toggle Bar (Text vs Checklist)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(
                                selected = !isChecklistMode,
                                onClick = { isChecklistMode = false },
                                label = { Text("Text Note") },
                                leadingIcon = {
                                    Icon(Icons.Default.Notes, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            FilterChip(
                                selected = isChecklistMode,
                                onClick = { isChecklistMode = true },
                                label = { Text("Checklist") },
                                leadingIcon = {
                                    Icon(Icons.Default.Checklist, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                        }

                        // Word & Char Count Pill
                        val wordCount = content.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }.size
                        val charCount = content.length
                        Text(
                            text = "$wordCount words • $charCount chars",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlassGlowCyan
                        )
                    }
                }

                // Note Content Editor OR Checklist Editor
                if (!isChecklistMode) {
                    item {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 280.dp),
                            colorIndex = colorIndex,
                            cornerRadius = 20.dp
                        ) {
                            OutlinedTextField(
                                value = content,
                                onValueChange = { content = it },
                                placeholder = {
                                    Text(
                                        text = "Write your thoughts, ideas, or notes here...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isDark) TextSecondaryDark else TextSecondaryLight
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (isDark) TextPrimaryDark else TextPrimaryLight
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .padding(4.dp)
                                    .testTag("note_content_input")
                            )
                        }
                    }
                } else {
                    // Checklist Items Adder & List
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            colorIndex = colorIndex,
                            cornerRadius = 20.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newChecklistText,
                                    onValueChange = { newChecklistText = it },
                                    placeholder = { Text("Add new checklist task...") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = GlassGlowCyan,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = {
                                        if (newChecklistText.isNotBlank()) {
                                            checklist = checklist + ChecklistItem(
                                                id = UUID.randomUUID().toString(),
                                                text = newChecklistText.trim(),
                                                isDone = false
                                            )
                                            newChecklistText = ""
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddCircle,
                                        contentDescription = "Add Task",
                                        tint = GlassGlowCyan,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }
                    }

                    items(checklist, key = { it.id }) { item ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 14.dp,
                            colorIndex = colorIndex
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Checkbox(
                                        checked = item.isDone,
                                        onCheckedChange = { checked ->
                                            checklist = checklist.map {
                                                if (it.id == item.id) it.copy(isDone = checked) else it
                                            }
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = GlassGlowCyan)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = item.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (item.isDone) (if (isDark) TextSecondaryDark else TextSecondaryLight) else (if (isDark) TextPrimaryDark else TextPrimaryLight)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        checklist = checklist.filter { it.id != item.id }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove Item",
                                        tint = if (isDark) TextSecondaryDark else TextSecondaryLight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}

@Composable
fun GlassColorPickerRow(
    selectedColorIndex: Int,
    onColorSelect: (Int) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val colors = listOf(
        0 to "Clear Glass",
        1 to "Sapphire",
        2 to "Emerald",
        3 to "Amber",
        4 to "Amethyst",
        5 to "Ruby"
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(colors) { (index, name) ->
            val isSelected = selectedColorIndex == index
            val glow = getGlassColorGlow(index)

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(getGlassColorTint(index, isDark))
                    .border(
                        width = if (isSelected) 2.5.dp else 1.dp,
                        color = if (isSelected) glow else Color.White.copy(alpha = 0.3f),
                        shape = CircleShape
                    )
                    .clickable { onColorSelect(index) },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(glow)
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryPickerRow(
    selectedCategory: String,
    onCategorySelect: (String) -> Unit
) {
    val categories = listOf("General", "Work", "Personal", "Ideas", "Tasks", "Quick Note")

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(categories) { cat ->
            val isSelected = selectedCategory.equals(cat, ignoreCase = true)
            GlassChip(
                label = cat,
                isSelected = isSelected,
                onClick = { onCategorySelect(cat) }
            )
        }
    }
}
