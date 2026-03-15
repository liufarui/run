# 本地生活记录助手

一个纯本地运行的 Android 生活记录应用，无网络请求，所有数据仅存储在本地。

## 功能模块

### 1. 极简记账
- 收支录入（金额、分类、日期、备注）
- 记录列表（按日期倒序）
- 月度统计（总收入、总支出）

### 2. 心情日记
- 日记编辑（内容、心情标签、日期）
- 日记列表（显示心情、标题预览）
- 日记详情（查看/编辑）

### 3. 习惯打卡
- 习惯创建（名称、每日打卡）
- 习惯列表（连续天数、今日状态）
- 打卡操作（自动计算连续天数）

## 技术栈

- **语言**: Kotlin
- **最低版本**: Android 10 (API 29)
- **数据库**: Room
- **架构**: MVVM + Repository 模式
- **UI 组件**: Material Design + RecyclerView + BottomNavigationView

## 项目结构

```
app/
├── src/main/
│   ├── java/com/localife/recorder/
│   │   ├── data/
│   │   │   ├── entity/          # Room 实体类
│   │   │   │   ├── AccountRecord.kt    # 记账记录
│   │   │   │   ├── Diary.kt            # 日记
│   │   │   │   ├── Habit.kt            # 习惯
│   │   │   │   └── CheckInRecord.kt    # 打卡记录
│   │   │   ├── dao/           # 数据访问对象
│   │   │   │   ├── AccountRecordDao.kt
│   │   │   │   ├── DiaryDao.kt
│   │   │   │   ├── HabitDao.kt
│   │   │   │   └── CheckInRecordDao.kt
│   │   │   ├── database/      # 数据库管理
│   │   │   │   └── AppDatabase.kt
│   │   │   └── repository/    # 数据仓库
│   │   │       ├── AccountRepository.kt
│   │   │       ├── DiaryRepository.kt
│   │   │       └── HabitRepository.kt
│   │   ├── ui/
│   │   │   ├── adapter/       # RecyclerView 适配器
│   │   │   │   ├── AccountRecordAdapter.kt
│   │   │   │   ├── DiaryAdapter.kt
│   │   │   │   └── HabitAdapter.kt
│   │   │   ├── fragment/      # Fragment 页面
│   │   │   │   ├── AccountFragment.kt  # 记账模块
│   │   │   │   ├── DiaryFragment.kt    # 日记模块
│   │   │   │   └── HabitFragment.kt    # 打卡模块
│   │   │   └── MainActivity.kt         # 主 Activity
│   │   └── utils/             # 工具类（暂无）
│   ├── res/
│   │   ├── layout/            # 布局文件
│   │   ├── menu/              # 菜单资源
│   │   ├── drawable/          # 图片资源
│   │   └── values/            # 字符串、颜色、样式
│   └── AndroidManifest.xml
└── build.gradle.kts
```

## 快速开始

### 环境要求
- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17
- Android SDK API 34

### 构建步骤

1. **使用 Android Studio**
   ```
   - 打开 Android Studio
   - File -> Open -> 选择项目目录
   - 等待 Gradle 同步完成
   - 点击 Run 按钮运行
   ```

2. **使用命令行（Mac/Linux）**
   ```bash
   # 进入项目目录
   cd LocalLifeRecorder
   
   # 赋予脚本执行权限
   chmod +x build_apk.sh
   
   # 运行打包脚本
   ./build_apk.sh
   ```

3. **使用命令行（通用）**
   ```bash
   # 清理并构建 Debug 版本
   ./gradlew clean assembleDebug
   
   # APK 输出位置
   # app/build/outputs/apk/debug/app-debug.apk
   ```

## 数据库设计

### account_records (记账记录表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键，自增 |
| amount | Double | 金额 |
| type | Int | 类型：1-收入，2-支出 |
| category | Int | 分类：1-餐饮，2-交通，3-购物，4-其他 |
| date | Long | 日期（时间戳） |
| remark | String | 备注 |
| createTime | Long | 创建时间 |

### diaries (日记表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键，自增 |
| title | String | 标题（自动生成） |
| content | String | 内容 |
| mood | Int | 心情：1-开心，2-难过，3-平静，4-烦躁，5-惊喜 |
| date | Long | 日期（时间戳） |
| createTime/updateTime | Long | 创建/更新时间 |

### habits (习惯表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键，自增 |
| name | String | 习惯名称 |
| frequency | Int | 频率：1-每天 |
| createDate | Long | 创建日期 |
| isActive | Boolean | 是否启用 |

### check_in_records (打卡记录表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键，自增 |
| habitId | Long | 外键，关联 habits.id |
| checkInDate | Long | 打卡日期 |
| createTime | Long | 创建时间 |

## 特性

✅ 纯本地运行，无网络权限
✅ Room 数据库存储，数据安全
✅ Material Design 简洁界面
✅ 底部导航切换模块
✅ 响应式 UI（Flow + LiveData）
✅ 中文注释，代码清晰

## 截图

（运行应用后查看实际效果）

## 许可证

本项目仅供学习参考
