package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ChecklistItem
import com.example.data.Note
import com.example.data.NoteRepository
import com.example.ui.glass.WallpaperTheme
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

sealed interface NotesFilterMode {
    data object All : NotesFilterMode
    data object Pinned : NotesFilterMode
    data object Checklists : NotesFilterMode
    data class Category(val name: String) : NotesFilterMode
    data object Archive : NotesFilterMode
    data object Trash : NotesFilterMode
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository

    val searchQuery = MutableStateFlow("")
    val filterMode = MutableStateFlow<NotesFilterMode>(NotesFilterMode.All)
    val wallpaperTheme = MutableStateFlow(WallpaperTheme.COSMIC_NIGHT)
    val isGridView = MutableStateFlow(true)
    val glassWidgetPinnedNoteId = MutableStateFlow<Long?>(null)

    init {
        val database = AppDatabase.getDatabase(application)
        repository = NoteRepository(database.noteDao())
        viewModelScope.launch {
            repository.populateInitialDataIfEmpty()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeNotesList: StateFlow<List<Note>> = combine(
        searchQuery,
        filterMode,
        repository.activeNotes,
        repository.archivedNotes,
        repository.trashNotes
    ) { query, filter, active, archived, trash ->
        val sourceList = when (filter) {
            NotesFilterMode.Archive -> archived
            NotesFilterMode.Trash -> trash
            else -> active
        }

        var filtered = sourceList

        // Apply Search Filter
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            filtered = filtered.filter {
                it.title.lowercase().contains(q) ||
                        it.content.lowercase().contains(q) ||
                        it.category.lowercase().contains(q)
            }
        }

        // Apply Category/Type Filter
        when (filter) {
            NotesFilterMode.Pinned -> filtered = filtered.filter { it.isPinned }
            NotesFilterMode.Checklists -> filtered = filtered.filter { it.checklistJson.isNotBlank() }
            is NotesFilterMode.Category -> filtered = filtered.filter { it.category.equals(filter.name, ignoreCase = true) }
            else -> {}
        }

        filtered
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun getNoteById(id: Long): Flow<Note?> = repository.getNoteById(id)

    fun createNewNote(
        title: String,
        content: String,
        category: String,
        colorIndex: Int,
        isPinned: Boolean,
        checklist: List<ChecklistItem>
    ) {
        viewModelScope.launch {
            val jsonStr = serializeChecklist(checklist)
            val note = Note(
                title = title.ifBlank { "Untitled Note" },
                content = content,
                category = category.ifBlank { "General" },
                colorIndex = colorIndex,
                isPinned = isPinned,
                checklistJson = jsonStr,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            repository.insertNote(note)
        }
    }

    fun updateExistingNote(
        id: Long,
        title: String,
        content: String,
        category: String,
        colorIndex: Int,
        isPinned: Boolean,
        isArchived: Boolean,
        checklist: List<ChecklistItem>
    ) {
        viewModelScope.launch {
            val jsonStr = serializeChecklist(checklist)
            val note = Note(
                id = id,
                title = title.ifBlank { "Untitled Note" },
                content = content,
                category = category.ifBlank { "General" },
                colorIndex = colorIndex,
                isPinned = isPinned,
                isArchived = isArchived,
                checklistJson = jsonStr,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateNote(note)
        }
    }

    fun togglePinNote(note: Note) {
        viewModelScope.launch {
            repository.updateNote(
                note.copy(
                    isPinned = !note.isPinned,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun toggleArchiveNote(note: Note) {
        viewModelScope.launch {
            repository.updateNote(
                note.copy(
                    isArchived = !note.isArchived,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun moveNoteToTrash(note: Note) {
        viewModelScope.launch {
            repository.moveToTrash(note)
        }
    }

    fun restoreNoteFromTrash(note: Note) {
        viewModelScope.launch {
            repository.restoreFromTrash(note)
        }
    }

    fun deleteNotePermanently(note: Note) {
        viewModelScope.launch {
            repository.deletePermanently(note)
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            repository.emptyTrash()
        }
    }

    fun updateChecklistItemDone(note: Note, itemId: String, isDone: Boolean) {
        viewModelScope.launch {
            val items = parseChecklist(note.checklistJson).toMutableList()
            val index = items.indexOfFirst { it.id == itemId }
            if (index != -1) {
                items[index] = items[index].copy(isDone = isDone)
                val newJson = serializeChecklist(items)
                repository.updateNote(
                    note.copy(
                        checklistJson = newJson,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    companion object {
        fun parseChecklist(jsonStr: String): List<ChecklistItem> {
            if (jsonStr.isBlank()) return emptyList()
            val result = mutableListOf<ChecklistItem>()
            try {
                val array = JSONArray(jsonStr)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    result.add(
                        ChecklistItem(
                            id = obj.optString("id", i.toString()),
                            text = obj.optString("text", ""),
                            isDone = obj.optBoolean("isDone", false)
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return result
        }

        fun serializeChecklist(items: List<ChecklistItem>): String {
            if (items.isEmpty()) return ""
            val array = JSONArray()
            items.forEach { item ->
                val obj = JSONObject()
                obj.put("id", item.id)
                obj.put("text", item.text)
                obj.put("isDone", item.isDone)
                array.put(obj)
            }
            return array.toString()
        }
    }
}
