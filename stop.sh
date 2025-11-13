#!/bin/bash
# 后端停止脚本（Linux）
# 使用方法：./stop.sh

# 设置颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 获取脚本所在目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$SCRIPT_DIR/backend"
PID_FILE="$BACKEND_DIR/student-management.pid"

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}学生管理系统 - 后端停止脚本${NC}"
echo -e "${GREEN}========================================${NC}"

# 检查PID文件是否存在
if [ ! -f "$PID_FILE" ]; then
    echo -e "${YELLOW}PID文件不存在，应用可能未运行${NC}"
    exit 1
fi

PID=$(cat "$PID_FILE")

# 检查进程是否存在
if ! ps -p "$PID" > /dev/null 2>&1; then
    echo -e "${YELLOW}进程不存在 (PID: $PID)，清理PID文件${NC}"
    rm -f "$PID_FILE"
    exit 1
fi

echo -e "${YELLOW}正在停止应用 (PID: $PID)...${NC}"

# 发送SIGTERM信号
kill "$PID"

# 等待进程结束
for i in {1..30}; do
    if ! ps -p "$PID" > /dev/null 2>&1; then
        echo -e "${GREEN}应用已停止${NC}"
        rm -f "$PID_FILE"
        exit 0
    fi
    sleep 1
done

# 如果30秒后仍未停止，强制杀死
if ps -p "$PID" > /dev/null 2>&1; then
    echo -e "${YELLOW}应用未响应，强制停止...${NC}"
    kill -9 "$PID"
    sleep 1
    
    if ! ps -p "$PID" > /dev/null 2>&1; then
        echo -e "${GREEN}应用已强制停止${NC}"
        rm -f "$PID_FILE"
        exit 0
    else
        echo -e "${RED}无法停止应用${NC}"
        exit 1
    fi
fi

