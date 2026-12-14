# Docker 部署说明

截至 2026-12-15，原站域名已通过 ICP 备案，`xiyangyuweng.top` 和 `www.xiyangyuweng.top` 已启用 HTTPS。`blog-view` 处理公网请求，内部通过 `blog-net` 转发到 `blog-admin:80` 和 `blog-api:8080`。MySQL 容器名为 `mysql-dev`。

- 新服务器：从第 1 步开始。以下使用 Ubuntu、Bash 和 root 用户。
- 已有 HTTP 博客：从 [第 7 步](#https) 开始，保留原容器用于回退。**不要重新初始化数据库。**
- 已有有效证书，只更新前台：直接看 [更新与回退](#update)。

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
│   ├── nginx.conf                 # 初次签发用的 HTTP 配置
│   ├── https.conf                 # 仓库 blog-view/nginx.d/default.conf 的副本
│   ├── 50-reload-blog-view        # Certbot 续期脚本
│   ├── nginx.d/                   # 运行时配置目录，只放生效的 default.conf
│   └── dist/
└── blog_upload/
```

仓库里的 [生产配置](../blog-view/nginx.d/default.conf) 上传时先另存为 `blog_view/https.conf`，不要在证书签发前覆盖运行中的配置。[续期脚本](../blog-view/50-reload-blog-view) 和配置文件使用 LF 换行。换域名时同步修改两份 Nginx 配置、证书路径、跳转目标、续期脚本、后台的 `VITE_PUBLIC_SITE_URL` 和下文命令。没有 `www` 解析就不要申请该名称。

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

## 6. 启动后端和管理后台

仅首次部署时执行。已在 `blog-net` 运行的容器无需重建。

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
```

<a id="https"></a>

## 7. 首次启用 HTTPS

### 7.1 准备验证目录

两个域名都应解析到这台服务器。确认公网可访问 TCP 80 和 443。Let’s Encrypt 通过 80 端口读取验证文件，HTTPS 用 443。此处采用 [HTTP-01](https://letsencrypt.org/zh-cn/docs/challenge-types/)，无需手动添加 DNS TXT 记录。

```bash
cd /root/workspace/xiyang_web/blog_view
docker ps --format 'table {{.Names}}\t{{.Ports}}'
ss -lnt '( sport = :80 or sport = :443 )'
apt-get install -y --no-install-recommends certbot
certbot certificates
```

如果已有证书，先看 `Certificate Path` 和 `Private Key Path`，检查有效期与域名。确认证书可用后按 [7.2](#run-view) 的已有证书分支操作。证书目录可能带 `-0001`，配置和续期脚本必须用实际路径。

**已有 HTTP 站点时**，在上传新文件前备份原配置、容器信息和启动参数。以下命令只在原容器还叫 `blog-view` 时执行。备份目录仅 root 可读。

```bash
backup=$(mktemp -d /root/blog-view-before-https.XXXXXXXX)
docker inspect blog-view > "$backup/inspect.json"
docker cp blog-view:/etc/nginx/conf.d/default.conf "$backup/active.conf"
sha256sum "$backup/active.conf" "$backup/inspect.json"
echo "$backup"
```

备份后按第 2 步上传 `nginx.conf`、`https.conf`、`50-reload-blog-view`。确认现有镜像包含要保留的前台文件；仅切换 HTTPS 不需要重建镜像。

<a id="run-view"></a>

### 7.2 准备前台容器

在 `blog_view` 下执行。先创建宿主机目录；证书目录如果已经存在，保持原权限。

```bash
cd /root/workspace/xiyang_web/blog_view
mkdir -p nginx.d /var/www/certbot/.well-known/acme-challenge
mkdir -p -m 700 /etc/letsencrypt/live /etc/letsencrypt/archive
```

选择一份配置放入 `nginx.d/default.conf`：

- **还没有证书**：执行 `cp nginx.conf nginx.d/default.conf`。使用本仓库带验证路径的 [HTTP 配置](../blog-view/nginx.conf)。此时不能加载含证书路径的 HTTPS 配置。
- **已经有有效证书**：核对 `https.conf` 中的路径和域名，执行 `cp https.conf nginx.d/default.conf`。启动后跳过 7.3、7.4，检查续期和公网访问。原来使用其他验证方式的证书，需先核对其续期配置。

启动前可以用同一镜像和挂载测试配置。后台与 API 必须已启动，否则 Nginx 无法解析上游容器名。

```bash
docker run --rm --network blog-net \
  -v "$PWD/nginx.d:/etc/nginx/conf.d:ro" \
  -v /var/www/certbot:/var/www/certbot:ro \
  -v /etc/letsencrypt/live:/etc/letsencrypt/live:ro \
  -v /etc/letsencrypt/archive:/etc/letsencrypt/archive:ro \
  --entrypoint nginx blog-view:1.0 -t
```

检查通过后，如果旧容器占着 80 端口，先确认 `blog-view-before-https` 名称可用，再执行 `docker stop blog-view` 和 `docker rename blog-view blog-view-before-https`。新部署跳过这两条。接着启动前台：

```bash
docker run -d --name blog-view --network blog-net --restart unless-stopped \
  -p 80:80 -p 443:443 \
  -v /root/workspace/xiyang_web/blog_view/nginx.d:/etc/nginx/conf.d:ro \
  -v /var/www/certbot:/var/www/certbot:ro \
  -v /etc/letsencrypt/live:/etc/letsencrypt/live:ro \
  -v /etc/letsencrypt/archive:/etc/letsencrypt/archive:ro \
  blog-view:1.0
```

`live` 里的证书链接指向 `archive` 中的实际文件，两个目录要按原路径一起挂载。`:ro` 只限制容器写入，宿主机上的 Certbot 仍可更新文件。证书和私钥均不放进镜像或 Git。

### 7.3 验证域名并签发证书

第一条在服务器执行，两个 `curl` 建议从外网执行。两次都必须读到 `blog-http01-ok`。只看到 200 不够，Vue 首页也可能返回 200。

```bash
printf '%s\n' 'blog-http01-ok' > /var/www/certbot/.well-known/acme-challenge/blog-check
curl -fsS http://xiyangyuweng.top/.well-known/acme-challenge/blog-check
curl -fsS http://www.xiyangyuweng.top/.well-known/acme-challenge/blog-check
```

在服务器删除刚才的测试文件，申请一张覆盖两个域名的证书。按终端提示完成首次账户注册。

```bash
rm /var/www/certbot/.well-known/acme-challenge/blog-check
certbot certonly --webroot -w /var/www/certbot \
  --cert-name xiyangyuweng.top \
  -d xiyangyuweng.top -d www.xiyangyuweng.top
certbot certificates
```

确认 `fullchain.pem` 和 `privkey.pem` 的实际路径与 `https.conf` 一致。

### 7.4 验证 HTTPS 再跳转

先同时提供 HTTP 和 HTTPS。以下命令适用于本仓库的两份配置：保留原 HTTP 站点，从 `https.conf` 去掉第一个负责跳转的 `server` 块，只追加监听 443 的部分。

```bash
cd /root/workspace/xiyang_web/blog_view
{
  cat nginx.conf
  printf '\n'
  sed '1,/^}$/d' https.conf
} > nginx.d/default.conf
docker exec blog-view nginx -t && docker exec blog-view nginx -s reload
```

看到 `test is successful` 后，从公网验证两个域名，不加 `-k`：

```bash
curl -fI https://xiyangyuweng.top/
curl -fI https://www.xiyangyuweng.top/
curl -fI https://xiyangyuweng.top/admin/
curl -fsS https://xiyangyuweng.top/api/public/blogs/page/1
```

首页、后台均为 200，文章接口返回 JSON 且 `resultCode` 为 200 后，再在服务器切换为正式配置：

```bash
cp nginx.d/default.conf dual.conf
cp https.conf nginx.d/default.conf
docker exec blog-view nginx -t && docker exec blog-view nginx -s reload
```

## 8. 自动续期和检查

在服务器的 `blog_view` 目录安装 [部署钩子](../blog-view/50-reload-blog-view)。Certbot 更新证书后，脚本检查对应证书目录，先检查 Nginx 配置，再让容器重新读取证书。

```bash
install -o root -g root -m 0755 50-reload-blog-view \
  /etc/letsencrypt/renewal-hooks/deploy/50-reload-blog-view
systemctl enable --now certbot.timer
systemctl list-timers certbot.timer
certbot renew --cert-name xiyangyuweng.top --dry-run --run-deploy-hooks
```

预期看到 `all simulated renewals succeeded` 和 `Reloaded blog-view after certificate renewal.`。模拟续期可能有随机延迟。之后从外网检查：

```bash
curl -I 'http://www.xiyangyuweng.top/admin/?t=1'
curl -I https://xiyangyuweng.top/
curl -I https://www.xiyangyuweng.top/admin/
curl -fsS https://xiyangyuweng.top/api/public/blogs/page/1
curl -sS -o /dev/null -w '%{http_code} %{content_type}\n' https://xiyangyuweng.top/common/kaptcha
```

首条应返回 308，`Location` 为 `https://xiyangyuweng.top/admin/?t=1`。确认首页和后台返回 200、接口返回 JSON、验证码为 200 和 `image/png`。登录和图片上传需另行在浏览器实测。

<a id="update"></a>

## 9. 更新与回退

- **只改 Nginx 配置**：先备份当前的 `nginx.d/default.conf` 到挂载目录外。上传新版后执行 `docker exec blog-view nginx -t && docker exec blog-view nginx -s reload`。检查失败先恢复备份。无需重建镜像。
- **只更新前台**：替换 `dist/`，按第 4 步重新构建前台。保留服务器上已生效的 `nginx.d/`，确认旧容器已停用、改名后，使用 [7.2 的启动命令](#run-view) 创建前台。不要再用只有 `-p 80:80` 的旧命令，也无需重新签发证书。按第 8 步验证。
- **更新后台或 API**：保留原网络、挂载和启动参数。重建后容器 IP 可能变化，检查并重载前台 Nginx，重新解析上游地址。
- **回退**：若只需暂停跳转，把 7.4 保存的 `dual.conf` 复制回 `nginx.d/default.conf`，检查并重载。若新容器无法启动，停用并改名保留新容器，将原容器恢复为 `blog-view` 并启动。若原容器也挂载同一目录，先恢复原配置。原 HTTP 容器只能恢复 HTTP 服务。

不要删除 MySQL 数据卷、上传目录或证书目录。数据库需单独备份。

## 常见问题

| 表现 | 优先检查 |
| --- | --- |
| `/admin/` 返回 500，日志出现内部重定向循环 | 后台页面是否放到 `/usr/share/nginx/html/admin/` |
| API 500，日志显示 `Unknown database` | 是否已导入 SQL，以及数据库名称大小写 |
| 502 | 上游容器状态、Docker 网络及容器重建后 Nginx 是否重新解析 |
| 验证码生成失败 | 后端镜像的 `fontconfig` 和字体依赖 |
| 重建后图片丢失 | `/blog_api/upload` 是否挂载到宿主机持久目录 |
| 首页显示旧内容 | 新 `dist` 是否已进入新镜像，以及浏览器缓存 |
| 验证文件读到 HTML | 检查 `/.well-known/acme-challenge/` 和 `/var/www/certbot` 挂载 |
| `cannot load certificate` | 核对实际证书路径，以及 `live` 和 `archive` 两个挂载 |
| 服务器本机 HTTPS 正常，公网超时 | 检查 443 端口映射、安全组和防火墙 |
| 更新证书后浏览器仍看到旧证书 | 检查续期脚本权限、容器名和 Nginx 重载结果 |
