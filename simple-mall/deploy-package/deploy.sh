#!/bin/bash

IMAGE_NAME="simple-mall"
PORTS=(10011 10012 10013)
DATA_DIR="/opt/simple-mall/data"

echo "=== 开始部署简易商城 ==="

mkdir -p $DATA_DIR

echo ""
echo "1. 检测可用端口..."
SELECTED_PORT=""
for PORT in "${PORTS[@]}"; do
    if ! netstat -tlnp 2>/dev/null | grep -q :$PORT; then
        SELECTED_PORT=$PORT
        echo "   端口 $PORT 可用，将使用此端口"
        break
    else
        echo "   端口 $PORT 已被占用"
    fi
done

if [ -z "$SELECTED_PORT" ]; then
    echo "   错误：所有指定端口均已被占用！"
    exit 1
fi

echo ""
echo "2. 检查现有镜像并生成新镜像名称..."
VERSION=0
FINAL_IMAGE_NAME=$IMAGE_NAME
while true; do
    if docker images --format '{{.Repository}}' | grep -q "^${FINAL_IMAGE_NAME}$"; then
        VERSION=$((VERSION + 1))
        FINAL_IMAGE_NAME=$(printf "%s%02d" "$IMAGE_NAME" "$VERSION")
    else
        break
    fi
done
echo "   新镜像名称: $FINAL_IMAGE_NAME"

echo ""
echo "3. 清理旧容器..."
OLD_CONTAINERS=$(docker ps -a --filter "name=simple-mall*" -q)
if [ ! -z "$OLD_CONTAINERS" ]; then
    docker stop $OLD_CONTAINERS 2>/dev/null
    docker rm $OLD_CONTAINERS 2>/dev/null
    echo "   已清理旧容器"
fi

echo ""
echo "4. 构建Docker镜像..."
docker build -t $FINAL_IMAGE_NAME .
if [ $? -ne 0 ]; then
    echo "   镜像构建失败！"
    exit 1
fi
echo "   镜像构建成功: $FINAL_IMAGE_NAME"

echo ""
echo "5. 启动容器..."
docker run -d \
    --name $FINAL_IMAGE_NAME \
    -p $SELECTED_PORT:10011 \
    -v $DATA_DIR:/app/data \
    --restart=always \
    $FINAL_IMAGE_NAME

if [ $? -eq 0 ]; then
    echo ""
    echo "=== 部署成功 ==="
    echo "服务地址: http://localhost:$SELECTED_PORT"
    echo "容器名称: $FINAL_IMAGE_NAME"
    echo "暴露端口: $SELECTED_PORT"
    echo ""
    echo "等待3秒后检查服务状态..."
    sleep 3
    docker ps --filter "name=$FINAL_IMAGE_NAME"
else
    echo "   容器启动失败！"
    exit 1
fi
