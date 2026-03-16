package com.example.notepad.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 笔记分类数据模型
 * 
 * @param id 分类唯一标识
 * @param name 分类名称
 * @param color 分类颜色（十六进制格式，如 #FF5722）
 */
@Parcelize
data class Category(
    val id: String,
    val name: String,
    val color: String
) : Parcelable {
    companion object {
        /**
         * 预设分类列表
         */
        val DEFAULT_CATEGORIES = listOf(
            Category(id = "personal", name = "个人", color = "#4CAF50"),
            Category(id = "work", name = "工作", color = "#2196F3"),
            Category(id = "study", name = "学习", color = "#FF9800"),
            Category(id = "other", name = "其他", color = "#9E9E9E")
        )

        /**
         * 根据ID获取分类
         */
        fun getById(id: String): Category {
            return DEFAULT_CATEGORIES.find { it.id == id } ?: DEFAULT_CATEGORIES.last()
        }
    }
}
