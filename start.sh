#!/bin/bash
# 后端启动脚本（Linux）
# 使用方法：./start.sh [prod|dev]
# 默认使用dev环境

# 设置颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 获取脚本所在目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$SCRIPT_DIR/backend"
JAR_FILE="$BACKEND_DIR/target/student-management-1.0.0.jar"
PID_FILE="$BACKEND_DIR/student-management.pid"
LOG_FILE="$BACKEND_DIR/logs/application.log"

# 环境参数（默认dev）
ENV=${1:-dev}

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}学生管理系统 - 后端启动脚本${NC}"
echo -e "${GREEN}========================================${NC}"

# 检查Java环境
if ! command -v java &> /dev/null; then
    echo -e "${RED}错误: 未找到Java环境，请先安装JDK 1.8+${NC}"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1,2)
echo -e "${YELLOW}Java版本: $JAVA_VERSION${NC}"

# 检查JAR文件是否存在
if [ ! -f "$JAR_FILE" ]; then
    echo -e "${YELLOW}JAR文件不存在，开始构建项目...${NC}"
    cd "$BACKEND_DIR"
    
    if ! command -v mvn &> /dev/null; then
        echo -e "${RED}错误: 未找到Maven，请先安装Maven 3.6+${NC}"
        exit 1
    fi
    
    echo -e "${YELLOW}正在编译和打包项目...${NC}"
    mvn clean package -DskipTests
    
    if [ $? -ne 0 ]; then
        echo -e "${RED}错误: 项目构建失败${NC}"
        exit 1
    fi
    
    echo -e "${GREEN}项目构建成功${NC}"
fi

# 检查是否已经运行
if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    if ps -p "$PID" > /dev/null 2>&1; then
        echo -e "${YELLOW}应用已经在运行中 (PID: $PID)${NC}"
        echo -e "${YELLOW}如需重启，请先执行: ./stop.sh${NC}"
        exit 1
    else
        echo -e "${YELLOW}清理旧的PID文件...${NC}"
        rm -f "$PID_FILE"
    fi
fi

# 创建日志目录
mkdir -p "$BACKEND_DIR/logs"

# 设置JVM参数
JVM_OPTS="-Xms512m -Xmx1024m"
JVM_OPTS="$JVM_OPTS -XX:+UseG1GC"
JVM_OPTS="$JVM_OPTS -XX:MaxGCPauseMillis=200"
JVM_OPTS="$JVM_OPTS -XX:+HeapDumpOnOutOfMemoryError"
JVM_OPTS="$JVM_OPTS -XX:HeapDumpPath=$BACKEND_DIR/logs/heapdump.hprof"

# 根据环境设置Spring Profile
if [ "$ENV" == "prod" ]; then
    SPRING_PROFILE="prod"
    echo -e "${GREEN}启动环境: 生产环境 (prod)${NC}"
else
    SPRING_PROFILE=""
    echo -e "${GREEN}启动环境: 开发环境 (dev)${NC}"
fi

# 启动应用
echo -e "${YELLOW}正在启动应用...${NC}"
cd "$BACKEND_DIR"

if [ -n "$SPRING_PROFILE" ]; then
    nohup java $JVM_OPTS -jar "$JAR_FILE" --spring.profiles.active=$SPRING_PROFILE > "$LOG_FILE" 2>&1 &
else
    nohup java $JVM_OPTS -jar "$JAR_FILE" > "$LOG_FILE" 2>&1 &
fi

PID=$!
echo $PID > "$PID_FILE"

# 等待应用启动
sleep 3

# 检查应用是否启动成功
if ps -p "$PID" > /dev/null 2>&1; then
    echo -e "${GREEN}应用启动成功！${NC}"
    echo -e "${GREEN}PID: $PID${NC}"
    echo -e "${GREEN}日志文件: $LOG_FILE${NC}"
    echo -e "${GREEN}查看日志: tail -f $LOG_FILE${NC}"
    echo -e "${GREEN}停止应用: ./stop.sh${NC}"
else
    echo -e "${RED}应用启动失败，请查看日志: $LOG_FILE${NC}"
    rm -f "$PID_FILE"
    exit 1
fi

