package com.localife.recorder.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.localife.recorder.R
import com.localife.recorder.data.database.AppDatabase
import com.localife.recorder.data.repository.AccountRepository
import com.localife.recorder.data.repository.DiaryRepository
import com.localife.recorder.data.repository.HabitRepository
import com.localife.recorder.ui.fragment.AccountFragment
import com.localife.recorder.ui.fragment.DiaryFragment
import com.localife.recorder.ui.fragment.HabitFragment

/**
 * 主 Activity
 * 负责展示底部导航栏和切换 Fragment
 */
class MainActivity : AppCompatActivity() {
    
    // 数据库实例
    private lateinit var database: AppDatabase
    
    // Fragment 实例（延迟初始化）
    private lateinit var accountFragment: AccountFragment
    private lateinit var diaryFragment: DiaryFragment
    private lateinit var habitFragment: HabitFragment
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // 初始化数据库
        database = AppDatabase.getInstance(this)
        
        // 初始化底部导航
        setupBottomNavigation()
        
        // 初始化 Fragment
        setupFragments()
        
        // 默认显示记账页面
        if (savedInstanceState == null) {
            switchFragment(AccountFragment::class.java, "account")
        }
    }
    
    /**
     * 设置底部导航栏
     */
    private fun setupBottomNavigation() {
        val bottomNavigation: BottomNavigationView = findViewById(R.id.bottom_navigation)
        
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_account -> {
                    switchFragment(AccountFragment::class.java, "account")
                    true
                }
                R.id.nav_diary -> {
                    switchFragment(DiaryFragment::class.java, "diary")
                    true
                }
                R.id.nav_habit -> {
                    switchFragment(HabitFragment::class.java, "habit")
                    true
                }
                else -> false
            }
        }
    }
    
    /**
     * 初始化 Fragment 实例，并注入 Repository
     */
    private fun setupFragments() {
        // 初始化各个 Repository
        val accountRepository = AccountRepository(database.accountRecordDao())
        val diaryRepository = DiaryRepository(database.diaryDao())
        val habitRepository = HabitRepository(database.habitDao(), database.checkInRecordDao())
        
        // 创建 Fragment 实例并注入依赖
        accountFragment = AccountFragment.newInstance(accountRepository)
        diaryFragment = DiaryFragment.newInstance(diaryRepository)
        habitFragment = HabitFragment.newInstance(habitRepository)
    }
    
    /**
     * 切换 Fragment
     * @param fragmentClass Fragment 类
     * @param tag Fragment 标签
     */
    private fun switchFragment(fragmentClass: Class<out Fragment>, tag: String) {
        val fragment = when (tag) {
            "account" -> accountFragment
            "diary" -> diaryFragment
            "habit" -> habitFragment
            else -> accountFragment
        }
        
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment, tag)
            .commit()
    }
}
