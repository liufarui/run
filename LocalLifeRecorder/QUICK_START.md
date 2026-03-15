# 快速开始指南

## 在 Android Studio 中运行

### 步骤 1: 打开项目
1. 启动 Android Studio
2. 选择 `File` -> `Open`
3. 选择 `LocalLifeRecorder` 文件夹
4. 点击 `OK`

### 步骤 2: 等待 Gradle 同步
- Android Studio 会自动下载依赖并同步项目
- 首次打开可能需要几分钟
- 查看底部状态栏，等待 "Sync Successful"

### 步骤 3: 运行应用
1. 连接安卓设备或启动模拟器（API 29+）
2. 点击工具栏的绿色运行按钮（▶）
3. 选择目标设备
4. 应用将自动安装并启动

## 命令行构建

### Mac/Linux
```bash
cd /Users/lfr/GitLFR/run/LocalLifeRecorder

# 方式 1: 使用打包脚本（推荐）
./build_apk.sh

# 方式 2: 使用 Gradle 命令
./gradlew clean assembleDebug

# APK 位置
# app/build/outputs/apk/debug/app-debug.apk
```

### Windows
```powershell
cd LocalLifeRecorder

# 使用 Gradle Wrapper
gradlew.bat clean assembleDebug

# APK 位置
# app\build\outputs\apk\debug\app-debug.apk
```

## 安装 APK

### 方式 1: Android Studio
- 构建完成后，右键 APK 文件 -> `Show in Folder`
- 拖拽到模拟器或设备窗口

### 方式 2: ADB 命令
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### 方式 3: 直接传输
- 将 APK 文件传输到手机
- 在文件管理器中点击安装
- 允许"未知来源"安装

## 常见问题

### Q: Gradle 同步失败
**A**: 
1. 检查网络连接
2. File -> Invalidate Caches -> Restart
3. 删除 `.gradle` 文件夹后重新同步

### Q: SDK 版本错误
**A**:
1. 打开 SDK Manager
2. 安装 Android API 34
3. 确保 Build Tools 版本为 34.0.0

### Q: KAPT 注解处理错误
**A**:
1. 确保已启用注解处理
2. File -> Settings -> Build, Execution, Deployment -> Compiler -> Annotation Processors
3. 勾选 "Enable annotation processing"

### Q: Room 数据库编译错误
**A**:
1. Build -> Clean Project
2. Build -> Rebuild Project
3. 如果仍有问题，删除 `build` 文件夹后重新构建

## 项目预览

### 功能模块
- **记账**: 记录收支，查看月度统计
- **日记**: 记录心情，回顾生活
- **打卡**: 培养习惯，追踪进度

### 数据存储
- 所有数据存储在本地 Room 数据库
- 路径：`/data/data/com.localife.recorder/databases/local_life_recorder_db`
- 无网络权限，数据安全

### 界面导航
- 底部 Tab 切换三个模块
- Material Design 简洁风格
- 适配主流手机屏幕

## 下一步

1. 运行应用体验基础功能
2. 根据需求调整 UI 样式
3. 添加更多分类或心情标签
4. 导出数据库备份（可选）

祝使用愉快！
