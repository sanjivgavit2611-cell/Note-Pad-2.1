package com.example.data

import kotlinx.coroutines.flow.Flow

class NoteRepository(private val noteDao: NoteDao) {
    val activeNotes: Flow<List<Note>> = noteDao.getAllActiveNotes()
    val archivedNotes: Flow<List<Note>> = noteDao.getArchivedNotes()
    val trashNotes: Flow<List<Note>> = noteDao.getTrashNotes()

    fun getNoteById(id: Long): Flow<Note?> = noteDao.getNoteById(id)

    fun searchNotes(query: String): Flow<List<Note>> = noteDao.searchNotes(query)

    suspend fun insertNote(note: Note): Long = noteDao.insertNote(note)

    suspend fun updateNote(note: Note) = noteDao.updateNote(note)

    suspend fun moveToTrash(note: Note) {
        noteDao.updateNote(note.copy(isTrashing = true, updatedAt = System.currentTimeMillis()))
    }

    suspend fun restoreFromTrash(note: Note) {
        noteDao.updateNote(note.copy(isTrashing = false, updatedAt = System.currentTimeMillis()))
    }

    suspend fun deletePermanently(note: Note) = noteDao.deleteNotePermanently(note)

    suspend fun emptyTrash() = noteDao.emptyTrash()

    suspend fun populateInitialDataIfEmpty() {
        if (noteDao.getNotesCount() == 0) {
            val now = System.currentTimeMillis()
            val sampleNotes = listOf(
                Note(
                    title = "Welcome to Glass Notepad ✦",
                    content = "Experience a fully offline notepad app crafted with frosted glass aesthetics. Tap to view or edit, color-code your thoughts, and pin notes to your interactive Glass Widget!",
                    category = "Ideas",
                    isPinned = true,
                    colorIndex = 1, // Sapphire
                    createdAt = now,
                    updatedAt = now
                ),
                Note(
                    title = "Glass Quick Widget Guide 📌",
                    content = "Switch to the 'Glass Widget' tab at the top to customize your desktop style widget! Pick frosted glass opacities, backdrop themes, and check off items directly on screen.",
                    category = "Quick Note",
                    isPinned = true,
                    colorIndex = 2, // Emerald
                    createdAt = now - 3600000,
                    updatedAt = now - 3600000
                ),
                Note(
                    title = "Weekend Grocery Checklist 🛒",
                    content = "Weekly restock items for kitchen and studio",
                    category = "Tasks",
                    isPinned = false,
                    colorIndex = 3, // Amber
                    checklistJson = """[{"id":"1","text":"Almond milk & Oat cream","isDone":true},{"id":"2","text":"Fresh organic berries","isDone":true},{"id":"3","text":"Espresso roast coffee beans","isDone":false},{"id":"4","text":"Dark chocolate bars 85%","isDone":false}]""",
                    createdAt = now - 7200000,
                    updatedAt = now - 7200000
                ),
                Note(
                    title = "Offline App Ideas & Features 💡",
                    content = "1. Room local persistence for 100% privacy\n2. Dynamic Glassmorphism cards with specular highlights\n3. Instant search & Category filter chips\n4. Dark & Light Glass themes",
                    category = "Ideas",
                    isPinned = false,
                    colorIndex = 4, // Amethyst
                    createdAt = now - 10800000,
                    updatedAt = now - 10800000
                )
            )
            sampleNotes.forEach { noteDao.insertNote(it) }
        }
    }
}
