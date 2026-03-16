package com.example.notepad.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * 日期时间工具类
 */
object DateTimeUtil {

    private const val MILLIS_IN_MINUTE = 60_000L
    private const val MILLIS_IN_HOUR = 3_600_000L
    private const val MILLIS_IN_DAY = 86_400_000L
    private const val MILLIS_IN_WEEK = 604_800_000L

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    /**
     * 格式化相对时间
     * 返回友好的时间描述，如"刚刚"、"5分钟前"、"昨天"等
     */
    fun formatRelativeTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp

        return when {
            diff < MILLIS_IN_MINUTE -> "刚刚"
            diff < MILLIS_IN_HOUR -> "${diff / MILLIS_IN_MINUTE}分钟前"
            diff < MILLIS_IN_DAY -> "${diff / MILLIS_IN_HOUR}小时前"
            diff < MILLIS_IN_DAY * 2 -> {
                val calendar = Calendar.getInstance()
                calendar.timeInMillis = timestamp
                val noteCalendar = Calendar.getInstance()
                noteCalendar.timeInMillis = timestamp
                
                if (calendar.get(Calendar.DAY_OF_YEAR) == 
                    calendar.apply { add(Calendar.DAY_OF_YEAR, -1) }.get(Calendar.DAY_OF_YEAR)) {
                    "昨天 ${timeFormat.format(Date(timestamp))}"
                } else {
                    dateTimeFormat.format(Date(timestamp))
                }
            }
            diff < MILLIS_IN_WEEK -> "${diff / MILLIS_IN_DAY}天前"
            else -> dateTimeFormat.format(Date(timestamp))
        }
    }

    /**
     * 格式化完整日期时间
     */
    fun formatDateTime(timestamp: Long): String {
        return dateTimeFormat.format(Date(timestamp))
    }

    /**
     * 格式化日期
     */
    fun formatDate(timestamp: Long): String {
        return dateFormat.format(Date(timestamp))
    }

    /**
     * 格式化时间
     */
    fun formatTime(timestamp: Long): String {
        return timeFormat.format(Date(timestamp))
    }

    /**
     * 判断是否是今天
     */
    fun isToday(timestamp: Long): Boolean {
        val calendar = Calendar.getInstance()
        val today = calendar.get(Calendar.DAY_OF_YEAR)
        calendar.timeInMillis = timestamp
        return calendar.get(Calendar.DAY_OF_YEAR) == today
    }

    /**
     * 判断是否是昨天
     */
    fun isYesterday(timestamp: Long): Boolean {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = calendar.get(Calendar.DAY_OF_YEAR)
        calendar.timeInMillis = timestamp
        return calendar.get(Calendar.DAY_OF_YEAR) == yesterday
    }

    /**
     * 获取今天的开始时间戳
     */
    fun getTodayStart(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    /**
     * 获取本周的开始时间戳
     */
    fun getWeekStart(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}
