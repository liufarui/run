package com.localife.recorder.ui.fragment

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.localife.recorder.R
import com.localife.recorder.data.entity.Diary
import com.localife.recorder.data.repository.DiaryRepository
import com.localife.recorder.ui.adapter.DiaryAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * 心情日记模块 Fragment
 */
class DiaryFragment : Fragment() {
    
    companion object {
        private var repository: DiaryRepository? = null
        
        /**
         * 创建 Fragment 实例并注入 Repository
         */
        fun newInstance(repo: DiaryRepository): DiaryFragment {
            repository = repo
            return DiaryFragment()
        }
    }
    
    private lateinit var rvDiaries: RecyclerView
    private lateinit var btnAddDiary: Button
    
    private lateinit var adapter: DiaryAdapter
    private var selectedDate: Long = System.currentTimeMillis()
    private var editingDiaryId: Long? = null
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_diary, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupRecyclerView()
        setupListeners()
        loadData()
    }
    
    private fun initViews(view: View) {
        rvDiaries = view.findViewById(R.id.rv_diaries)
        btnAddDiary = view.findViewById(R.id.btn_add_diary)
    }
    
    private fun setupRecyclerView() {
        adapter = DiaryAdapter { diary ->
            // 点击日记，显示详情和编辑选项
            showDiaryDetailDialog(diary)
        }
        
        rvDiaries.layoutManager = LinearLayoutManager(requireContext())
        rvDiaries.adapter = adapter
    }
    
    private fun setupListeners() {
        btnAddDiary.setOnClickListener {
            showAddDiaryDialog()
        }
    }
    
    private fun loadData() {
        lifecycleScope.launch {
            repository?.allDiaries?.collectLatest { diaries ->
                adapter.submitList(diaries)
            }
        }
    }
    
    /**
     * 显示添加日记对话框
     */
    private fun showAddDiaryDialog() {
        editingDiaryId = null
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_diary, null)
        
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()
        
        setupDialogContent(dialogView, dialog, null)
        dialog.show()
    }
    
    /**
     * 显示日记详情对话框（可编辑）
     */
    private fun showDiaryDetailDialog(diary: Diary) {
        editingDiaryId = diary.id
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_diary, null)
        
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()
        
        // 填充现有数据
        setupDialogContent(dialogView, dialog, diary)
        dialog.show()
    }
    
    /**
     * 设置对话框内容
     */
    private fun setupDialogContent(
        dialogView: View,
        dialog: AlertDialog,
        existingDiary: Diary?
    ) {
        val rgMood: RadioGroup = dialogView.findViewById(R.id.rg_mood)
        val tvDate: TextView = dialogView.findViewById(R.id.tv_date)
        val etContent: TextInputEditText = dialogView.findViewById(R.id.et_content)
        val btnSave: Button = dialogView.findViewById(R.id.btn_save)
        val btnCancel: Button = dialogView.findViewById(R.id.btn_cancel)
        
        // 如果是编辑模式，填充数据
        if (existingDiary != null) {
            // 设置心情
            when (existingDiary.mood) {
                Diary.MOOD_HAPPY -> rgMood.check(R.id.rb_happy)
                Diary.MOOD_SAD -> rgMood.check(R.id.rb_sad)
                Diary.MOOD_CALM -> rgMood.check(R.id.rb_calm)
                Diary.MOOD_ANXIOUS -> rgMood.check(R.id.rb_anxious)
                Diary.MOOD_SURPRISED -> rgMood.check(R.id.rb_surprised)
            }
            
            // 设置日期
            selectedDate = existingDiary.date
            
            // 设置内容
            etContent.setText(existingDiary.content)
            
            // 修改按钮文字
            btnSave.text = "更新"
        } else {
            // 新增模式，默认当天
            selectedDate = System.currentTimeMillis()
        }
        
        updateDateDisplay(tvDate)
        
        // 日期选择
        tvDate.setOnClickListener {
            showDatePicker { date ->
                selectedDate = date
                updateDateDisplay(tvDate)
            }
        }
        
        // 取消按钮
        btnCancel.setOnClickListener {
            dialog.dismiss()
        }
        
        // 保存/更新按钮
        btnSave.setOnClickListener {
            val content = etContent.text.toString().trim()
            if (content.isEmpty()) {
                Toast.makeText(requireContext(), "请输入日记内容", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val mood = when (rgMood.checkedRadioButtonId) {
                R.id.rb_happy -> Diary.MOOD_HAPPY
                R.id.rb_sad -> Diary.MOOD_SAD
                R.id.rb_calm -> Diary.MOOD_CALM
                R.id.rb_anxious -> Diary.MOOD_ANXIOUS
                R.id.rb_surprised -> Diary.MOOD_SURPRISED
                else -> Diary.MOOD_CALM
            }
            
            val title = Diary.generateTitle(content)
            
            lifecycleScope.launch {
                if (editingDiaryId != null && existingDiary != null) {
                    // 更新现有日记
                    val updatedDiary = existingDiary.copy(
                        title = title,
                        content = content,
                        mood = mood,
                        date = selectedDate,
                        updateTime = System.currentTimeMillis()
                    )
                    repository?.update(updatedDiary)
                } else {
                    // 新增日记
                    val newDiary = Diary(
                        title = title,
                        content = content,
                        mood = mood,
                        date = selectedDate
                    )
                    repository?.insert(newDiary)
                }
                
                Toast.makeText(requireContext(), R.string.save_success, Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
    }
    
    private fun showDatePicker(onDateSelected: (Long) -> Unit) {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = selectedDate
        
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth, 0, 0, 0)
                onDateSelected(calendar.timeInMillis)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
    
    private fun updateDateDisplay(tvDate: TextView) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        tvDate.text = "日期：${dateFormat.format(Date(selectedDate))}"
    }
}
