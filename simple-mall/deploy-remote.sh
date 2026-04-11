#!/bin/bash

# 远程服务器部署脚本
# 在服务器上执行此脚本

# 配置
IMAGE_NAME="simple-mall"
BASE_IMAGE_NAME="simple-mall"
PORTS=(10011 10012 10013)

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${GREEN}========== 简易商城远程部署脚本 ==========${NC}"

# 函数：获取可用的镜像名称
get_available_image_name() {
    local base_name=$1
    local final_name=$base_name
    local counter=1

    while docker images --format "{{.Repository}}" | grep -q "^${final_name}$"; do
        echo -e "${YELLOW}镜像 ${final_name} 已存在，尝试下一个名称...${NC}" >&2
        final_name="${base_name}$(printf "%02d" $counter)"
        counter=$((counter + 1))
    done

    echo "$final_name"
}

# 函数：检查端口是否可用
check_port_available() {
    local port=$1
    if ! netstat -tuln 2>/dev/null | grep -q ":$port "; then
        if ! ss -tuln 2>/dev/null | grep -q ":$port "; then
            return 0
        fi
    fi
    return 1
}

# 函数：获取可用端口
get_available_port() {
    for port in "${PORTS[@]}"; do
        if check_port_available $port; then
            echo $port
            return 0
        else
            echo -e "${YELLOW}端口 $port 已被占用，尝试下一个端口...${NC}" >&2
        fi
    done
    return 1
}

# 检查 Docker 是否安装
if ! command -v docker &> /dev/null; then
    echo -e "${RED}Docker 未安装！请先安装 Docker。${NC}"
    exit 1
fi

# 步骤1: 确定镜像名称
echo -e "${GREEN}[1/4] 检查镜像名称...${NC}"
FINAL_IMAGE_NAME=$(get_available_image_name "$BASE_IMAGE_NAME")
echo -e "${GREEN}将使用镜像名称: ${FINAL_IMAGE_NAME}${NC}"

# 步骤2: 构建 Docker 镜像
echo -e "${GREEN}[2/4] 正在构建 Docker 镜像...${NC}"
docker build -t "$FINAL_IMAGE_NAME" .
if [ $? -ne 0 ]; then
    echo -e "${RED}Docker 镜像构建失败！${NC}"
    exit 1
fi
echo -e "${GREEN}Docker 镜像构建成功！${NC}"

# 步骤3: 确定可用端口
echo -e "${GREEN}[3/4] 检查可用端口...${NC}"
AVAILABLE_PORT=$(get_available_port)
if [ $? -ne 0 ]; then
    echo -e "${RED}端口 ${PORTS[*]} 都已被占用！${NC}"
    exit 1
fi
echo -e "${GREEN}将使用端口: ${AVAILABLE_PORT}${NC}"

# 步骤4: 停止并删除旧容器（使用相同镜像的）
echo -e "${GREEN}[4/4] 清理旧容器并启动新容器...${NC}"

# 停止使用目标端口的容器
OLD_PORT_CONTAINERS=$(docker ps -q --filter "publish=$AVAILABLE_PORT")
if [ -n "$OLD_PORT_CONTAINERS" ]; then
    echo -e "${YELLOW}停止占用端口 $AVAILABLE_PORT 的容器...${NC}"
    docker stop $OLD_PORT_CONTAINERS >/dev/null 2>&1
    docker rm $OLD_PORT_CONTAINERS >/dev/null 2>&1
fi

# 停止使用相同镜像的容器
OLD_IMAGE_CONTAINERS=$(docker ps -aq --filter "ancestor=$FINAL_IMAGE_NAME")
if [ -n "$OLD_IMAGE_CONTAINERS" ]; then
    echo -e "${YELLOW}停止使用镜像 $FINAL_IMAGE_NAME 的容器...${NC}"
    docker stop $OLD_IMAGE_CONTAINERS >/dev/null 2>&1
    docker rm $OLD_IMAGE_CONTAINERS >/dev/null 2>&1
fi

# 启动新容器
CONTAINER_NAME="${FINAL_IMAGE_NAME}-container"
echo -e "${GREEN}启动容器: $CONTAINER_NAME${NC}"

docker run -d \
    --name "$CONTAINER_NAME" \
    -p "$AVAILABLE_PORT:$AVAILABLE_PORT" \
    -e "SERVER_PORT=$AVAILABLE_PORT" \
    --restart unless-stopped \
    "$FINAL_IMAGE_NAME"

if [ $? -ne 0 ]; then
    echo -e "${RED}容器启动失败！${NC}"
    exit 1
fi

# 等待容器启动
sleep 3

# 检查容器状态
CONTAINER_STATUS=$(docker inspect -f '{{.State.Status}}' "$CONTAINER_NAME" 2>/dev/null)
if [ "$CONTAINER_STATUS" != "running" ]; then
    echo -e "${RED}容器启动后未正常运行！${NC}"
    echo -e "${YELLOW}查看日志: docker logs $CONTAINER_NAME${NC}"
    exit 1
fi

echo ""
echo -e "${GREEN}========== 部署成功！==========${NC}"
echo -e "镜像名称: ${GREEN}${FINAL_IMAGE_NAME}${NC}"
echo -e "容器名称: ${GREEN}${CONTAINER_NAME}${NC}"
echo -e "访问地址: ${GREEN}http://$(curl -s ifconfig.me 2>/dev/null || hostname -I | awk '{print $1}'):${AVAILABLE_PORT}${NC}"
echo ""
echo -e "${YELLOW}查看日志: docker logs -f ${CONTAINER_NAME}${NC}"
echo -e "${YELLOW}停止容器: docker stop ${CONTAINER_NAME}${NC}"
echo -e "${YELLOW}重启容器: docker restart ${CONTAINER_NAME}${NC}"
