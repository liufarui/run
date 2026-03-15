#!/bin/bash

# ============================================================
# 本地生活记录助手 - APK 自动打包脚本
# 适用于 Mac/Linux 系统
# ============================================================

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 打印带颜色的消息
print_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 获取脚本所在目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_DIR="$SCRIPT_DIR"

print_info "项目目录：$PROJECT_DIR"

# 检查 Java 环境
print_info "检查 Java 环境..."
if ! command -v java &> /dev/null; then
    print_error "未找到 Java，请先安装 JDK 17 或以上版本"
    exit 1
fi

java_version=$(java -version 2>&1 | head -n 1)
print_info "Java 版本：$java_version"

# 检查 Android SDK 环境
print_info "检查 Android SDK 环境..."
if [ -z "$ANDROID_HOME" ]; then
    print_warning "ANDROID_HOME 环境变量未设置"
    print_warning "请确保已安装 Android SDK 并设置 ANDROID_HOME 环境变量"
    print_warning "Mac 用户可以在 ~/.zshrc 或 ~/.bash_profile 中添加："
    print_warning "export ANDROID_HOME=\$HOME/Library/Android/sdk"
    print_warning "export PATH=\$PATH:\$ANDROID_HOME/tools:\$ANDROID_HOME/platform-tools"
    
    # 尝试自动检测 Mac 上的 Android SDK
    if [ -d "$HOME/Library/Android/sdk" ]; then
        export ANDROID_HOME="$HOME/Library/Android/sdk"
        print_info "已自动检测到 Android SDK: $ANDROID_HOME"
    else
        print_error "未找到 Android SDK，请先安装 Android Studio 或 Android SDK"
        exit 1
    fi
else
    print_info "Android SDK 路径：$ANDROID_HOME"
fi

# 检查 Gradle
print_info "检查 Gradle..."
cd "$PROJECT_DIR"

# 使用 Gradle Wrapper（推荐）
if [ -f "./gradlew" ]; then
    print_info "使用 Gradle Wrapper"
    GRADLE_CMD="./gradlew"
elif command -v gradle &> /dev/null; then
    print_warning "未找到 Gradle Wrapper，使用系统 Gradle"
    GRADLE_CMD="gradle"
else
    print_error "未找到 Gradle，请安装 Gradle 或使用 Gradle Wrapper"
    exit 1
fi

# 清理之前的构建
print_info "清理之前的构建..."
$GRADLE_CMD clean

# 构建 Debug 版本
print_info "开始构建 Debug 版本..."
$GRADLE_CMD assembleDebug

# 检查构建结果
if [ $? -eq 0 ]; then
    print_info "✓ 构建成功！"
    
    # 查找生成的 APK
    APK_PATH=$(find "$PROJECT_DIR/app/build/outputs/apk/debug" -name "*.apk" -type f | head -n 1)
    
    if [ -n "$APK_PATH" ]; then
        print_info "APK 文件位置：$APK_PATH"
        
        # 复制到项目根目录方便查找
        cp "$APK_PATH" "$PROJECT_DIR/app-debug-latest.apk"
        print_info "已复制 APK 到：$PROJECT_DIR/app-debug-latest.apk"
        
        # 显示 APK 信息
        print_info "\n=== APK 信息 ==="
        ls -lh "$APK_PATH"
        echo ""
        print_info "可以使用以下命令安装到模拟器或真机："
        print_info "adb install $APK_PATH"
    else
        print_warning "未找到生成的 APK 文件"
    fi
else
    print_error "✗ 构建失败，请检查错误信息"
    exit 1
fi

# 构建 Release 版本（可选）
echo ""
read -p "是否继续构建 Release 版本？(y/n) " -n 1 -r
echo ""
if [[ $REPLY =~ ^[Yy]$ ]]; then
    print_info "开始构建 Release 版本..."
    $GRADLE_CMD assembleRelease
    
    if [ $? -eq 0 ]; then
        print_info "✓ Release 版本构建成功！"
        
        # 查找生成的 APK
        APK_PATH=$(find "$PROJECT_DIR/app/build/outputs/apk/release" -name "*.apk" -type f | head -n 1)
        
        if [ -n "$APK_PATH" ]; then
            print_info "Release APK 文件位置：$APK_PATH"
            cp "$APK_PATH" "$PROJECT_DIR/app-release-latest.apk"
            print_info "已复制 APK 到：$PROJECT_DIR/app-release-latest.apk"
        fi
    else
        print_warning "Release 版本构建失败（可能是签名配置问题）"
        print_warning "Debug 版本可以正常安装和测试"
    fi
fi

print_info "\n=== 构建完成 ==="
print_info "APK 文件位于 app/build/outputs/apk/ 目录下"
