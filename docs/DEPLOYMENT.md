# Docker 部署说明

本文对应当前的三个容器部署方式：`blog-view` 监听宿主机 80 端口，转发 `/admin/` 到 `blog-admin`，转发 API、验证码和图片请求到 `blog-api`。已有 MySQL 容器名为 `mysql-dev`。

## 1. 本地构建

两个前端目录分别执行 `npm ci` 和 `npm run build`。后台 `.env.production` 必须设置 `VITE_BASE_PATH=/admin/`，API 使用 `/api`。

后端先从 `application.properties.example` 创建 `application.properties`。公开部署包应使用模板中的环境变量配置，避免把真实数据库密码写进 JAR。然后执行：

```bash
mvn -DskipTests package
```

将 `target/blog-api-0.0.1-SNAPSHOT.jar` 重命名为 `api.jar`。当前后端 Dockerfile 还要求同目录存在 `jdk-21.0.13.0.3_linux-x64_bin.tar.gz`，它应解压为 `jdk-21.0.13.0.3` 目录，且服务器应为 x86_64 架构。

## 2. 服务器目录

本地目录使用连字符，以下服务器目录使用下划线，上传时按对应关系放置：

```text
/root/workspace/xiyang_web/
├── blog_api/
│   ├── Dockerfile
│   ├── api.jar
│   ├── jdk-21.0.13.0.3_linux-x64_bin.tar.gz
│   └── init.example.sql
├── blog_admin/
│   ├── dockerfile
│   ├── nginx.conf
│   └── dist/
├── blog_view/
│   ├── dockerfile
│   ├── nginx.conf
│   └── dist/
└── blog_upload/
```

当前前端 Dockerfile 文件名为小写 `dockerfile`，构建时明确使用 `-f dockerfile`。后台文件会复制到容器的 `/usr/share/nginx/html/admin/`，与 Nginx 的 `/admin/index.html` 回退路径一致。

## 3. 首次初始化数据库

如果已有数据库，先备份；不要对正在使用的数据库重复运行初始化脚本，它会删除重建同名表。

```bash
docker cp /root/workspace/xiyang_web/blog_api/init.example.sql mysql-dev:/tmp/init.example.sql
docker exec -it mysql-dev mysql -uroot -p
```

进入 MySQL 后执行：

```sql
SOURCE /tmp/init.example.sql;
USE My_blog_db;
SHOW TABLES;
```

按根 README 的步骤创建自己的管理员账户，然后 `exit;` 退出。原站点私有的 `My_blog_db.sql` 不属于公开发布文件。

## 4. 构建镜像

```bash
cd /root/workspace/xiyang_web/blog_api
docker build -t blog-api:1.0 .

cd /root/workspace/xiyang_web/blog_admin
docker build -f dockerfile -t blog-admin:1.0 .

cd /root/workspace/xiyang_web/blog_view
docker build -f dockerfile -t blog-view:1.0 .
```

如果服务器上的前端文件命名为 `Dockerfile`，将 `-f dockerfile` 改为 `-f Dockerfile`。

## 5. 网络和持久化

```bash
docker network inspect blog-net >/dev/null 2>&1 || docker network create blog-net
docker network connect blog-net mysql-dev
mkdir -p /root/workspace/xiyang_web/blog_upload
```

已经连接网络的提示可以忽略。MySQL 容器必须处于运行状态，容器间使用 `mysql-dev:3306`，而非宿主机映射端口 `3307`。

创建 `/root/workspace/xiyang_web/blog_api/api.env`，填写真实数据库配置：

```dotenv
SPRING_DATASOURCE_URL=jdbc:mysql://mysql-dev:3306/My_blog_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
SPRING_DATASOURCE_USERNAME=your_database_user
SPRING_DATASOURCE_PASSWORD=your_database_password
```

用户名和密码需要替换为实际值，推荐使用有博客数据库权限的专用账号。限制文件权限：

```bash
chmod 600 /root/workspace/xiyang_web/blog_api/api.env
```

## 6. 按顺序启动

以下用于首次创建容器；已有同名容器时按更新步骤处理。先确认宿主机 80 端口未被旧 Nginx 等服务占用。

```bash
docker run -d \
  --name blog-api \
  --network blog-net \
  --restart unless-stopped \
  --env-file /root/workspace/xiyang_web/blog_api/api.env \
  -v /root/workspace/xiyang_web/blog_upload:/blog_api/upload \
  blog-api:1.0

docker run -d \
  --name blog-admin \
  --network blog-net \
  --restart unless-stopped \
  blog-admin:1.0

docker run -d \
  --name blog-view \
  --network blog-net \
  --restart unless-stopped \
  -p 80:80 \
  blog-view:1.0
```

只需要前台公开端口，后端与后台通过 Docker 网络访问。上传文件保存到宿主机挂载目录，重建容器后仍然保留。

## 7. 验证

```bash
docker ps
docker logs --tail 100 blog-api
docker exec blog-view nginx -t
docker exec blog-admin nginx -t
curl -I http://127.0.0.1/
curl -I http://127.0.0.1/admin/
curl -i http://127.0.0.1/api/public/blogs/page/1
```

首页和后台入口应返回 200，文章接口应返回 JSON 成功结果；首次安装没有文章时 `list: []` 是正常结果。还需要在浏览器测试验证码、登录与图片上传。

在安全组和实际启用的防火墙中允许网站端口。域名解析、ICP备案与 TLS 证书分别处理；IP 能访问不代表域名已具备公开访问条件。

## 8. 更新前台或后台

上传新的 `dist`，重新构建相应镜像，停止并删除对应容器，再使用原启动参数创建。删除容器前保存 `docker inspect` 输出，确保保留原来的网络、挂载和端口设置。

后台或后端容器重建后可能分配到新 IP，重启 `blog-view` 使 Nginx 重新解析容器地址：

```bash
docker restart blog-view
```

不要删除 MySQL 数据卷或上传目录。数据库备份应单独安排，源码仓库不能代替数据备份。

## 9. TLS 配置要点

当前仓库的 Nginx 配置为 HTTP。启用 HTTPS 时：

1. 申请覆盖实际域名的证书；DNS 验证需要添加相应 TXT 记录。
2. 把完整证书目录只读挂载到 `blog-view`，私钥不写入镜像或仓库。
3. 为 Nginx 增加 `listen 443 ssl` 和证书路径，并挂载宿主机配置文件。
4. 配置检查通过后，重建前台容器并增加 `-p 443:443`，开放安全组 443。
5. 使用不带 `-k` 的 `curl` 验证证书，再启用 HTTP 到 HTTPS 的跳转。

如使用 Certbot，应挂载完整 `/etc/letsencrypt`，以保留 `live/` 到 `archive/` 的符号链接。手动 DNS 验证不会自动续期，需安排后续验证或采用 DNS API 自动化。证书更新后检查 Nginx 配置并 reload。

## 常见问题

| 表现 | 优先检查 |
| --- | --- |
| `/admin/` 返回 500，日志出现内部重定向循环 | 后台页面是否放到 `/usr/share/nginx/html/admin/` |
| API 500，日志显示 `Unknown database` | 是否已导入 SQL，以及数据库名称大小写 |
| 502 | 上游容器状态、Docker 网络及容器重建后 Nginx 是否重新解析 |
| 验证码生成失败 | 后端镜像的 `fontconfig` 和字体依赖 |
| 重建后图片丢失 | `/blog_api/upload` 是否挂载到宿主机持久目录 |
| 首页显示旧内容 | 新 `dist` 是否已进入新镜像，以及浏览器缓存 |
