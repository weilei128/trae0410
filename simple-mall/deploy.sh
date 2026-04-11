#!/bin/bash

PROJECT_DIR="/root/simple-mall"
IMAGE_NAME="simple-mall"
CONTAINER_NAME="simple-mall-container"
PORTS=(10011 10012 10013)

echo "========================================"
echo "简易商城部署脚本"
echo "========================================"

cd $PROJECT_DIR || { echo "项目目录不存在"; exit 1; }

echo ""
echo "[1/6] 检查并构建项目..."
if command -v mvn &> /dev/null; then
    mvn clean package -DskipTests
else
    echo "Maven未安装，跳过构建"
fi

if [ ! -f "target/simple-mall-1.0.0.jar" ]; then
    echo "错误：JAR文件不存在，请先构建项目"
    exit 1
fi

echo ""
echo "[2/6] 检查镜像名称..."
FINAL_IMAGE_NAME=$IMAGE_NAME
counter=1

while docker images --format "{{.Repository}}" | grep -q "^${FINAL_IMAGE_NAME}$"; do
    if [ $counter -lt 10 ]; then
        FINAL_IMAGE_NAME="${IMAGE_NAME}0${counter}"
    else
        FINAL_IMAGE_NAME="${IMAGE_NAME}${counter}"
    fi
    ((counter++))
done

echo "将使用镜像名称: $FINAL_IMAGE_NAME"

echo ""
echo "[3/6] 构建Docker镜像..."
docker build -t $FINAL_IMAGE_NAME .

if [ $? -ne 0 ]; then
    echo "错误：Docker镜像构建失败"
    exit 1
fi

echo ""
echo "[4/6] 检查可用端口..."
SELECTED_PORT=""
for port in "${PORTS[@]}"; do
    if ! netstat -tuln 2>/dev/null | grep -q ":${port} " && ! ss -tuln 2>/dev/null | grep -q ":${port} "; then
        SELECTED_PORT=$port
        echo "选中端口: $SELECTED_PORT"
        break
    fi
done

if [ -z "$SELECTED_PORT" ]; then
    echo "错误：所有端口 (10011, 10012, 10013) 都被占用"
    exit 1
fi

echo ""
echo "[5/6] 停止并删除旧容器..."
OLD_CONTAINER=$(docker ps -a --filter "name=$CONTAINER_NAME" --format "{{.ID}}")
if [ -n "$OLD_CONTAINER" ]; then
    docker stop $OLD_CONTAINER 2>/dev/null
    docker rm $OLD_CONTAINER 2>/dev/null
    echo "已删除旧容器"
fi

echo ""
echo "[6/6] 启动新容器..."
docker run -d \
    --name $CONTAINER_NAME \
    -p $SELECTED_PORT:$SELECTED_PORT \
    -e SERVER_PORT=$SELECTED_PORT \
    -v $PROJECT_DIR/data:/app/data \
    $FINAL_IMAGE_NAME \
    --server.port=$SELECTED_PORT

if [ $? -ne 0 ]; then
    echo "错误：容器启动失败"
    exit 1
fi

sleep 3

echo ""
echo "========================================"
echo "部署成功!"
echo "========================================"
echo "镜像名称: $FINAL_IMAGE_NAME"
echo "容器名称: $CONTAINER_NAME"
echo "服务端口: $SELECTED_PORT"
echo "访问地址: http://$(hostname -I | awk '{print $1}'):$SELECTED_PORT"
echo "========================================"

docker logs $CONTAINER_NAME --tail 20
