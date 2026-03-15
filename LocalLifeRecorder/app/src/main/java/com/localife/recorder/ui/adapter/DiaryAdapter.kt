package com.localife.recorder.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.localife.recorder.R
import com.localife.recorder.data.entity.Diary
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * 日记列表适配器
 */
class DiaryAdapter(
    private val onItemClick: (Diary) -> Unit
) : ListAdapter<Diary, DiaryAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_diary, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvMood: TextView = itemView.findViewById(R.id.tv_mood)
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_title)
        private val tvContentPreview: TextView = itemView.findViewById(R.id.tv_content_preview)
        private val tvDate: TextView = itemView.findViewById(R.id.tv_date)

        fun bind(diary: Diary) {
            // 显示心情（带表情符号）
            val moodEmoji = when (diary.mood) {
                Diary.MOOD_HAPPY -> "😊"
                Diary.MOOD_SAD -> "😢"
                Diary.MOOD_CALM -> "😌"
                Diary.MOOD_ANXIOUS -> "😤"
                Diary.MOOD_SURPRISED -> "😲"
                else -> ""
            }
            tvMood.text = "$moodEmoji ${Diary.getMoodName(diary.mood)}"
            
            // 显示标题
            tvTitle.text = diary.title
            
            // 显示内容预览
            tvContentPreview.text = if (diary.content.length > 30) {
                diary.content.substring(0, 30) + "..."
            } else {
                diary.content
            }
            
            // 格式化日期
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
            tvDate.text = dateFormat.format(java.util.Date(diary.date))
            
            // 点击事件
            itemView.setOnClickListener {
                onItemClick(diary)
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<Diary>() {
        override fun areItemsTheSame(oldItem: Diary, newItem: Diary): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Diary, newItem: Diary): Boolean {
            return oldItem == newItem
        }
    }
}
