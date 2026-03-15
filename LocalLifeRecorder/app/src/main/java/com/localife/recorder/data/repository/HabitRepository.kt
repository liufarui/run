package com.localife.recorder.data.repository

import com.localife.recorder.data.dao.CheckInRecordDao
import com.localife.recorder.data.dao.HabitDao
import com.localife.recorder.data.entity.CheckInRecord
import com.localife.recorder.data.entity.Habit
import kotlinx.coroutines.flow.Flow

/**
 * 习惯数据仓库
 */
class HabitRepository(
    private val habitDao: HabitDao,
    private val checkInDao: CheckInRecordDao
) {
    
    // 获取所有习惯
    val allHabits: Flow<List<Habit>> = habitDao.getAllHabits()
    
    /**
     * 插入习惯
     */
    suspend fun insertHabit(habit: Habit): Long {
        return habitDao.insert(habit)
    }
    
    /**
     * 更新习惯
     */
    suspend fun updateHabit(habit: Habit) {
        habitDao.update(habit)
    }
    
    /**
     * 删除习惯
     */
    suspend fun deleteHabit(habit: Habit) {
        habitDao.delete(habit)
    }
    
    /**
     * 获取习惯的打卡记录
     */
    fun getCheckInRecords(habitId: Long): Flow<List<CheckInRecord>> {
        return checkInDao.getRecordsByHabitId(habitId)
    }
    
    /**
     * 检查今日是否已打卡
     * @param habitId 习惯 ID
     * @param startOfDay 当日起始时间戳
     * @param endOfDay 当日结束时间戳
     */
    suspend fun isTodayChecked(habitId: Long, startOfDay: Long, endOfDay: Long): Boolean {
        return checkInDao.getTodayCheckIn(habitId, startOfDay, endOfDay) != null
    }
    
    /**
     * 打卡
     */
    suspend fun checkIn(habitId: Long, checkInDate: Long): Long {
        val record = CheckInRecord(
            habitId = habitId,
            checkInDate = checkInDate
        )
        return checkInDao.insert(record)
    }
    
    /**
     * 获取连续打卡天数
     * 算法：从今天开始往前推，统计连续的打卡天数
     */
    suspend fun getConsecutiveDays(habitId: Long): Int {
        val records = checkInDao.getAllRecordsByHabitId(habitId)
        if (records.isEmpty()) return 0
        
        var consecutiveDays = 0
        var currentDate = System.currentTimeMillis()
        
        // 将当前时间设置为当天 23:59:59
        val calendar = java.util.Calendar.getInstance()
        calendar.time = java.util.Date(currentDate)
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 23)
        calendar.set(java.util.Calendar.MINUTE, 59)
        calendar.set(java.util.Calendar.SECOND, 59)
        currentDate = calendar.timeInMillis
        
        // 遍历打卡记录，计算连续天数
        for (record in records) {
            val recordCalendar = java.util.Calendar.getInstance()
            recordCalendar.time = java.util.Date(record.checkInDate)
            
            val currentDayCalendar = java.util.Calendar.getInstance()
            currentDayCalendar.time = java.util.Date(currentDate)
            
            // 比较是否是同一天
            if (recordCalendar.get(java.util.Calendar.YEAR) == currentDayCalendar.get(java.util.Calendar.YEAR) &&
                recordCalendar.get(java.util.Calendar.DAY_OF_YEAR) == currentDayCalendar.get(java.util.Calendar.DAY_OF_YEAR)) {
                consecutiveDays++
                // 将 currentDate 设置为前一天
                currentDayCalendar.add(java.util.Calendar.DAY_OF_YEAR, -1)
                currentDate = currentDayCalendar.timeInMillis
            } else {
                break
            }
        }
        
        return consecutiveDays
    }
    
    /**
     * 根据 ID 获取习惯
     */
    suspend fun getHabitById(id: Long): Habit? {
        return habitDao.getHabitById(id)
    }
}
