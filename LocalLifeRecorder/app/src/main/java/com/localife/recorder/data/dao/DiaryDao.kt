package com.localife.recorder.data.dao

import androidx.room.*
import com.localife.recorder.data.entity.Diary
import kotlinx.coroutines.flow.Flow

/**
 * 日记数据访问对象
 * 定义对 diaries 表的所有数据库操作
 */
@Dao
interface DiaryDao {
    
    /**
     * 插入日记
     * @param diary 日记实体
     * @return 插入的日记 ID
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(diary: Diary): Long
    
    /**
     * 更新日记
     * @param diary 日记实体
     */
    @Update
    suspend fun update(diary: Diary)
    
    /**
     * 删除日记
     * @param diary 日记实体
     */
    @Delete
    suspend fun delete(diary: Diary)
    
    /**
     * 获取所有日记（按日期倒序）
     * @return Flow 形式的日记列表，支持响应式更新
     */
    @Query("SELECT * FROM diaries ORDER BY date DESC")
    fun getAllDiaries(): Flow<List<Diary>>
    
    /**
     * 根据 ID 获取日记
     * @param id 日记 ID
     * @return 日记实体
     */
    @Query("SELECT * FROM diaries WHERE id = :id")
    suspend fun getDiaryById(id: Long): Diary?
}
