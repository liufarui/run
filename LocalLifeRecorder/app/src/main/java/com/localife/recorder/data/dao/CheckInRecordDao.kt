package com.localife.recorder.data.dao

import androidx.room.*
import com.localife.recorder.data.entity.CheckInRecord
import kotlinx.coroutines.flow.Flow

/**
 * 打卡记录数据访问对象
 * 定义对 check_in_records 表的所有数据库操作
 */
@Dao
interface CheckInRecordDao {
    
    /**
     * 插入打卡记录
     * @param record 打卡记录实体
     * @return 插入的记录 ID
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: CheckInRecord): Long
    
    /**
     * 删除打卡记录
     * @param record 打卡记录实体
     */
    @Delete
    suspend fun delete(record: CheckInRecord)
    
    /**
     * 获取指定习惯的所有打卡记录（按日期倒序）
     * @param habitId 习惯 ID
     * @return Flow 形式的打卡记录列表
     */
    @Query("SELECT * FROM check_in_records WHERE habitId = :habitId ORDER BY checkInDate DESC")
    fun getRecordsByHabitId(habitId: Long): Flow<List<CheckInRecord>>
    
    /**
     * 获取指定习惯的所有打卡记录（按日期倒序）- suspend 版本
     * @param habitId 习惯 ID
     * @return 打卡记录列表
     */
    @Query("SELECT * FROM check_in_records WHERE habitId = :habitId ORDER BY checkInDate DESC")
    suspend fun getAllRecordsByHabitId(habitId: Long): List<CheckInRecord>
    
    /**
     * 查询指定习惯在指定日期的打卡记录
     * @param habitId 习惯 ID
     * @param startOfDay 当日起始时间戳
     * @param endOfDay 当日结束时间戳
     * @return 打卡记录（如果存在表示已打卡）
     */
    @Query("SELECT * FROM check_in_records WHERE habitId = :habitId AND checkInDate >= :startOfDay AND checkInDate <= :endOfDay")
    suspend fun getTodayCheckIn(habitId: Long, startOfDay: Long, endOfDay: Long): CheckInRecord?
    
    /**
     * 获取指定习惯的打卡记录数量
     * @param habitId 习惯 ID
     * @return 打卡记录总数
     */
    @Query("SELECT COUNT(*) FROM check_in_records WHERE habitId = :habitId")
    suspend fun getCheckInCount(habitId: Long): Int
}
