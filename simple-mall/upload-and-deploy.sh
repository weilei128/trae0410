#!/bin/bash

set -e

SERVER_IP="49.235.161.106"
SERVER_USER="root"
PROJECT_DIR="/Users/weilei/Desktop/trae0410/trae0410/trae0410-GLM/simple-mall"
REMOTE_DIR="/root/simple-mall"

echo "========================================"
echo "简易商城部署脚本"
echo "========================================"

echo ""
echo "[1/5] 上传项目文件到服务器..."
ssh ${SERVER_USER}@${SERVER_IP} "mkdir -p ${REMOTE_DIR}/data ${REMOTE_DIR}/target"

scp -r ${PROJECT_DIR}/src ${SERVER_USER}@${SERVER_IP}:${REMOTE_DIR}/
scp -r ${PROJECT_DIR}/data ${SERVER_USER}@${SERVER_IP}:${REMOTE_DIR}/
scp ${PROJECT_DIR}/pom.xml ${SERVER_USER}@${SERVER_IP}:${REMOTE_DIR}/
scp ${PROJECT_DIR}/Dockerfile ${SERVER_USER}@${SERVER_IP}:${REMOTE_DIR}/
scp ${PROJECT_DIR}/deploy.sh ${SERVER_USER}@${SERVER_IP}:${REMOTE_DIR}/
scp ${PROJECT_DIR}/target/simple-mall-1.0.0.jar ${SERVER_USER}@${SERVER_IP}:${REMOTE_DIR}/target/

echo ""
echo "[2/5] 在服务器上执行部署..."
ssh ${SERVER_USER}@${SERVER_IP} "chmod +x ${REMOTE_DIR}/deploy.sh && cd ${REMOTE_DIR} && ./deploy.sh"

echo ""
echo "========================================"
echo "部署完成!"
echo "========================================"
