#!/bin/bash
# 数据库备份脚本（Linux）
# 使用方法：./backup-db.sh [数据库名] [用户名] [密码] [备份目录]
# 示例：./backup-db.sh student_db root 123456 /backup

# 设置颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 参数设置
DB_NAME=${1:-student_db}
DB_USER=${2:-root}
DB_PASS=${3:-123456}
BACKUP_DIR=${4:-./backup}

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}学生管理系统 - 数据库备份脚本${NC}"
echo -e "${GREEN}========================================${NC}"

# 检查mysqldump命令
if ! command -v mysqldump &> /dev/null; then
    echo -e "${RED}错误: 未找到mysqldump命令，请先安装MySQL客户端${NC}"
    exit 1
fi

# 创建备份目录
mkdir -p "$BACKUP_DIR"

# 生成备份文件名（格式：数据库名_YYYYMMDD_HHMMSS.sql）
TIMESTAMP=$(date +"%Y%m%d_%H%M%S")
BACKUP_FILE="$BACKUP_DIR/${DB_NAME}_${TIMESTAMP}.sql"

echo -e "${YELLOW}数据库: $DB_NAME${NC}"
echo -e "${YELLOW}备份文件: $BACKUP_FILE${NC}"

# 执行备份
echo -e "${YELLOW}正在备份数据库...${NC}"
mysqldump -u"$DB_USER" -p"$DB_PASS" --single-transaction --routines --triggers "$DB_NAME" > "$BACKUP_FILE" 2>&1

if [ $? -eq 0 ]; then
    # 压缩备份文件
    echo -e "${YELLOW}正在压缩备份文件...${NC}"
    gzip "$BACKUP_FILE"
    BACKUP_FILE="${BACKUP_FILE}.gz"
    
    # 获取文件大小
    FILE_SIZE=$(du -h "$BACKUP_FILE" | cut -f1)
    
    echo -e "${GREEN}数据库备份成功！${NC}"
    echo -e "${GREEN}备份文件: $BACKUP_FILE${NC}"
    echo -e "${GREEN}文件大小: $FILE_SIZE${NC}"
    
    # 删除7天前的备份文件
    echo -e "${YELLOW}清理7天前的备份文件...${NC}"
    find "$BACKUP_DIR" -name "${DB_NAME}_*.sql.gz" -type f -mtime +7 -delete
    
    echo -e "${GREEN}备份完成！${NC}"
    exit 0
else
    echo -e "${RED}数据库备份失败！${NC}"
    rm -f "$BACKUP_FILE"
    exit 1
fi

