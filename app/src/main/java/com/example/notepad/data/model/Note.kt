package com.example.notepad.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.UUID

/**
 * 笔记数据模型
 * 
 * @param id 笔记唯一标识
 * @param title 笔记标题
 * @param content 笔记内容
 * @param categoryId 分类ID
 * @param createdAt 创建时间戳
 * @param updatedAt 最后更新时间戳
 * @param isPinned 是否置顶
 */
@Parcelize
data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val content: String = "",
    val categoryId: String = "personal",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false
) : Parcelable {
    
    /**
     * 获取笔记预览文本（最多100字符）
     */
    fun getPreview(): String {
        return if (content.length > 100) {
            content.take(100) + "..."
        } else {
            content
        }
    }

    /**
     * 获取分类对象
     */
    fun getCategory(): Category {
        return Category.getById(categoryId)
    }

    /**
     * 更新笔记内容
     */
    fun update(
        newTitle: String = title,
        newContent: String = content,
        newCategoryId: String = categoryId,
        newIsPinned: Boolean = isPinned
    ): Note {
        return copy(
            title = newTitle,
            content = newContent,
            categoryId = newCategoryId,
            updatedAt = System.currentTimeMillis(),
            isPinned = newIsPinned
        )
    }

    /**
     * 笔记是否为空
     */
    fun isEmpty(): Boolean {
        return title.isBlank() && content.isBlank()
    }
}
