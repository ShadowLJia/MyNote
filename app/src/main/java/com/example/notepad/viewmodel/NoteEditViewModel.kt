package com.example.notepad.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.notepad.data.model.Category
import com.example.notepad.data.model.Note
import com.example.notepad.data.repository.NoteRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * 笔记编辑页ViewModel
 */
class NoteEditViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NoteRepository.getInstance(application)

    val categories: List<Category> = repository.getAllCategories()

    // 当前笔记ID
    private var currentNoteId: String? = null
    
    // 原始笔记状态（用于判断是否有更改）
    private val _originalNote = MutableStateFlow<Note?>(null)

    // 标题
    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    // 内容
    private val _content = MutableStateFlow("")
    val content: StateFlow<String> = _content.asStateFlow()

    // 选中的分类
    private val _selectedCategory = MutableStateFlow("personal")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // 是否置顶
    private val _isPinned = MutableStateFlow(false)
    val isPinned: StateFlow<Boolean> = _isPinned.asStateFlow()

    // 是否正在加载
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // 是否有更改
    val hasChanges: StateFlow<Boolean> = kotlinx.coroutines.flow.combine(
        _title,
        _content,
        _selectedCategory,
        _isPinned,
        _originalNote
    ) { title, content, category, isPinned, originalNote ->
        if (originalNote == null) {
            // 新笔记：检查是否有内容
            title.isNotBlank() || content.isNotBlank()
        } else {
            // 编辑笔记：检查是否有变化
            title != originalNote.title ||
            content != originalNote.content ||
            category != originalNote.categoryId ||
            isPinned != originalNote.isPinned
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    // 保存事件
    private val _saveEvent = MutableSharedFlow<Unit>()
    val saveEvent: SharedFlow<Unit> = _saveEvent.asSharedFlow()

    /**
     * 加载笔记
     */
    fun loadNote(noteId: String?) {
        currentNoteId = noteId
        
        if (noteId != null) {
            val note = repository.getNoteById(noteId)
            if (note != null) {
                _originalNote.value = note
                _title.value = note.title
                _content.value = note.content
                _selectedCategory.value = note.categoryId
                _isPinned.value = note.isPinned
            }
        } else {
            // 新笔记，重置为默认值
            _originalNote.value = null
            _title.value = ""
            _content.value = ""
            _selectedCategory.value = "personal"
            _isPinned.value = false
        }
    }

    /**
     * 更新标题
     */
    fun updateTitle(newTitle: String) {
        _title.value = newTitle
    }

    /**
     * 更新内容
     */
    fun updateContent(newContent: String) {
        _content.value = newContent
    }

    /**
     * 选择分类
     */
    fun selectCategory(categoryId: String) {
        _selectedCategory.value = categoryId
    }

    /**
     * 切换置顶状态
     */
    fun togglePin() {
        _isPinned.value = !_isPinned.value
    }

    /**
     * 保存笔记
     */
    fun saveNote() {
        viewModelScope.launch {
            _isLoading.value = true

            val noteId = currentNoteId
            val original = _originalNote.value
            val note = if (noteId != null) {
                // 更新现有笔记
                Note(
                    id = noteId,
                    title = _title.value,
                    content = _content.value,
                    categoryId = _selectedCategory.value,
                    isPinned = _isPinned.value,
                    createdAt = original?.createdAt ?: System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                // 创建新笔记
                Note(
                    title = _title.value,
                    content = _content.value,
                    categoryId = _selectedCategory.value,
                    isPinned = _isPinned.value
                )
            }

            if (noteId != null) {
                repository.updateNote(note)
            } else {
                repository.addNote(note)
            }

            _isLoading.value = false
            _saveEvent.emit(Unit)
        }
    }

    /**
     * 删除笔记
     */
    fun deleteNote() {
        currentNoteId?.let { repository.deleteNote(it) }
    }
}
