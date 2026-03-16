package com.example.notepad.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.notepad.data.model.Category
import com.example.notepad.data.model.Note
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 笔记数据仓库
 * 使用SharedPreferences进行数据持久化
 */
class NoteRepository(context: Context) {

    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    private val gson = Gson()
    
    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    init {
        loadNotes()
    }

    /**
     * 从SharedPreferences加载笔记数据
     */
    private fun loadNotes() {
        val json = sharedPreferences.getString(KEY_NOTES, null)
        val noteList: List<Note> = if (json != null) {
            val type = object : TypeToken<List<Note>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } else {
            emptyList()
        }
        _notes.value = noteList
    }

    /**
     * 保存笔记数据到SharedPreferences
     */
    private fun saveNotes(notes: List<Note>) {
        val json = gson.toJson(notes)
        sharedPreferences.edit()
            .putString(KEY_NOTES, json)
            .apply()
    }

    /**
     * 获取所有笔记（按置顶和更新时间排序）
     */
    fun getAllNotes(): List<Note> {
        return _notes.value.sortedWith(
            compareByDescending<Note> { it.isPinned }
                .thenByDescending { it.updatedAt }
        )
    }

    /**
     * 根据分类获取笔记
     */
    fun getNotesByCategory(categoryId: String): List<Note> {
        return _notes.value
            .filter { it.categoryId == categoryId }
            .sortedWith(
                compareByDescending<Note> { it.isPinned }
                    .thenByDescending { it.updatedAt }
            )
    }

    /**
     * 搜索笔记
     */
    fun searchNotes(query: String): List<Note> {
        if (query.isBlank()) return getAllNotes()
        
        val lowerQuery = query.lowercase()
        return _notes.value
            .filter { 
                it.title.lowercase().contains(lowerQuery) ||
                it.content.lowercase().contains(lowerQuery)
            }
            .sortedWith(
                compareByDescending<Note> { it.isPinned }
                    .thenByDescending { it.updatedAt }
            )
    }

    /**
     * 根据ID获取笔记
     */
    fun getNoteById(id: String): Note? {
        return _notes.value.find { it.id == id }
    }

    /**
     * 添加笔记
     */
    fun addNote(note: Note) {
        val currentNotes = _notes.value.toMutableList()
        currentNotes.add(0, note)
        _notes.value = currentNotes
        saveNotes(currentNotes)
    }

    /**
     * 更新笔记
     */
    fun updateNote(note: Note) {
        val currentNotes = _notes.value.toMutableList()
        val index = currentNotes.indexOfFirst { it.id == note.id }
        if (index != -1) {
            currentNotes[index] = note
            _notes.value = currentNotes
            saveNotes(currentNotes)
        }
    }

    /**
     * 删除笔记
     */
    fun deleteNote(noteId: String) {
        val currentNotes = _notes.value.toMutableList()
        currentNotes.removeAll { it.id == noteId }
        _notes.value = currentNotes
        saveNotes(currentNotes)
    }

    /**
     * 切换笔记置顶状态
     */
    fun togglePin(noteId: String) {
        val currentNotes = _notes.value.toMutableList()
        val index = currentNotes.indexOfFirst { it.id == noteId }
        if (index != -1) {
            val note = currentNotes[index]
            currentNotes[index] = note.copy(
                isPinned = !note.isPinned,
                updatedAt = System.currentTimeMillis()
            )
            _notes.value = currentNotes
            saveNotes(currentNotes)
        }
    }

    /**
     * 获取分类统计
     */
    fun getCategoryStats(): Map<String, Int> {
        return _notes.value.groupBy { it.categoryId }
            .mapValues { it.value.size }
    }

    /**
     * 获取所有分类
     */
    fun getAllCategories(): List<Category> {
        return Category.DEFAULT_CATEGORIES
    }

    /**
     * 清空所有笔记
     */
    fun clearAllNotes() {
        _notes.value = emptyList()
        sharedPreferences.edit()
            .remove(KEY_NOTES)
            .apply()
    }

    /**
     * 导出笔记数据为JSON字符串
     */
    fun exportNotes(): String {
        return gson.toJson(_notes.value)
    }

    /**
     * 从JSON字符串导入笔记数据
     */
    fun importNotes(json: String): Boolean {
        return try {
            val type = object : TypeToken<List<Note>>() {}.type
            val importedNotes: List<Note> = gson.fromJson(json, type)
            _notes.value = importedNotes
            saveNotes(importedNotes)
            true
        } catch (e: Exception) {
            false
        }
    }

    companion object {
        const val PREFS_NAME = "notepad_prefs"
        const val KEY_NOTES = "notes"

        @Volatile
        private var INSTANCE: NoteRepository? = null

        fun getInstance(context: Context): NoteRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: NoteRepository(context.applicationContext).also { 
                    INSTANCE = it 
                }
            }
        }
    }
}
