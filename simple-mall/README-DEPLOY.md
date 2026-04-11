# 简易商城部署说明

## 服务器信息
- IP: 49.235.161.106
- SSH 端口: 22
- 用户名: root
- 认证方式: SSH 密钥

## 部署步骤

### 1. 上传项目到服务器

```bash
# 在本地项目目录执行，将项目上传到服务器
scp -r /Users/weilei/Desktop/trae0410/trae0410/trae0410-kimi/simple-mall root@49.235.161.106:/root/
```

### 2. SSH 登录服务器

```bash
ssh -p 22 root@49.235.161.106
```

### 3. 在服务器上执行部署

```bash
cd /root/simple-mall
chmod +x deploy-remote.sh
./deploy-remote.sh
```

### 4. 部署脚本功能说明

部署脚本会自动完成以下操作：

1. **镜像名称检查**: 如果 `simple-mall` 镜像已存在，会自动添加后缀 `01`, `02` 等
2. **端口检查**: 依次检查端口 10011, 10012, 10013，使用第一个可用端口
3. **构建镜像**: 使用 Dockerfile 构建 Docker 镜像
4. **启动容器**: 使用可用端口启动容器

### 5. 访问应用

部署成功后，根据脚本输出访问：
```
http://49.235.161.106:端口号
```

## 功能说明

### 1. 登录验证码
- 登录页面显示图片验证码
- 后端验证验证码正确性

### 2. 管理员功能
- 数据概览：总销售额、总订单数、商品数量、用户数量
- 月度销售趋势图表
- 畅销商品 TOP10 图表
- 商品管理：查看库存、添加、编辑、删除商品
- 订单记录：查看所有购买记录

### 3. 测试账号
- 普通用户: user1/user123 或 user2/user123
- 管理员: admin/admin123

## 常用命令

```bash
# 查看容器日志
docker logs -f simple-mall-container

# 停止容器
docker stop simple-mall-container

# 重启容器
docker restart simple-mall-container

# 查看运行中的容器
docker ps

# 查看所有镜像
docker images
```
