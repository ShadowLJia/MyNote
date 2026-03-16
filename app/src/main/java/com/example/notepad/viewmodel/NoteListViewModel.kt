package com.example.notepad.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.notepad.data.model.Category
import com.example.notepad.data.model.Note
import com.example.notepad.data.repository.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * 笔记列表页ViewModel
 */
class NoteListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NoteRepository.getInstance(application)

    val categories: List<Category> = repository.getAllCategories()

    // 选中的分类
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    // 搜索查询
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // 是否正在搜索
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // 笔记列表（根据分类和搜索过滤）
    val notes: StateFlow<List<Note>> = combine(
        repository.notes,
        _selectedCategory,
        _searchQuery
    ) { notes, category, query ->
        var filteredNotes = notes

        // 按分类过滤
        if (category != null) {
            filteredNotes = filteredNotes.filter { it.categoryId == category }
        }

        // 按搜索关键词过滤
        if (query.isNotEmpty()) {
            val lowerQuery = query.lowercase()
            filteredNotes = filteredNotes.filter {
                it.title.lowercase().contains(lowerQuery) ||
                it.content.lowercase().contains(lowerQuery)
            }
        }

        // 排序：置顶优先，然后按更新时间
        filteredNotes.sortedWith(
            compareByDescending<Note> { it.isPinned }
                .thenByDescending { it.updatedAt }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    /**
     * 选择分类
     */
    fun selectCategory(categoryId: String?) {
        _selectedCategory.value = categoryId
    }

    /**
     * 更新搜索查询
     */
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        _isSearching.value = query.isNotEmpty()
    }

    /**
     * 清除搜索
     */
    fun clearSearch() {
        _searchQuery.value = ""
        _isSearching.value = false
    }

    /**
     * 切换笔记置顶状态
     */
    fun togglePin(noteId: String) {
        repository.togglePin(noteId)
    }
}
