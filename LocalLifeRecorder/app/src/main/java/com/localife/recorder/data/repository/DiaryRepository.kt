package com.localife.recorder.data.repository

import com.localife.recorder.data.dao.DiaryDao
import com.localife.recorder.data.entity.Diary
import kotlinx.coroutines.flow.Flow

/**
 * 日记数据仓库
 */
class DiaryRepository(private val dao: DiaryDao) {
    
    // 获取所有日记
    val allDiaries: Flow<List<Diary>> = dao.getAllDiaries()
    
    /**
     * 插入日记
     */
    suspend fun insert(diary: Diary): Long {
        return dao.insert(diary)
    }
    
    /**
     * 更新日记
     */
    suspend fun update(diary: Diary) {
        dao.update(diary)
    }
    
    /**
     * 删除日记
     */
    suspend fun delete(diary: Diary) {
        dao.delete(diary)
    }
    
    /**
     * 根据 ID 获取日记
     */
    suspend fun getDiaryById(id: Long): Diary? {
        return dao.getDiaryById(id)
    }
}
