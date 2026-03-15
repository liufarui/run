package com.localife.recorder.data.dao

import androidx.room.*
import com.localife.recorder.data.entity.Habit
import kotlinx.coroutines.flow.Flow

/**
 * 习惯数据访问对象
 * 定义对 habits 表的所有数据库操作
 */
@Dao
interface HabitDao {
    
    /**
     * 插入习惯
     * @param habit 习惯实体
     * @return 插入的习惯 ID
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(habit: Habit): Long
    
    /**
     * 更新习惯
     * @param habit 习惯实体
     */
    @Update
    suspend fun update(habit: Habit)
    
    /**
     * 删除习惯
     * @param habit 习惯实体
     */
    @Delete
    suspend fun delete(habit: Habit)
    
    /**
     * 获取所有习惯（按创建日期倒序）
     * @return Flow 形式的习惯列表，支持响应式更新
     */
    @Query("SELECT * FROM habits ORDER BY createDate DESC")
    fun getAllHabits(): Flow<List<Habit>>
    
    /**
     * 根据 ID 获取习惯
     * @param id 习惯 ID
     * @return 习惯实体
     */
    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getHabitById(id: Long): Habit?
}
