<div align="center">

# xiyang 的博客

写下技术实践，也记录代码之外的生活。

![Vue 3](https://img.shields.io/badge/Vue-3-42b883?logo=vuedotjs&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4-6db33f?logo=springboot&logoColor=white)
![Java 21](https://img.shields.io/badge/Java-21-e76f00)
![MySQL 8](https://img.shields.io/badge/MySQL-8-4479a1?logo=mysql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Nginx-2496ed?logo=docker&logoColor=white)

[访问博客](https://xiyangyuweng.top/) · [开始使用](#开始使用) · [Docker 部署](docs/DEPLOYMENT.md) · [HTTPS 配置](docs/DEPLOYMENT.md#https) · [博客前台](blog-view/README.md) · [管理后台](blog-admin/README.md)

</div>

一个前后端分离的个人博客项目，包含博客前台、管理后台和 Java API。前台提供文章阅读与分类检索，后台负责内容维护，Nginx 将三个模块连接为同一个网站入口。

> **上线记录（2026-12-15）**：域名已通过 ICP 备案。[主域名](https://xiyangyuweng.top/) 和 [www](https://www.xiyangyuweng.top/) 均已启用 HTTPS。公网已验证首页、管理后台入口、验证码和文章接口，Certbot 模拟续期及 Nginx 热加载已通过。

## 功能

| 模块 | 已实现内容 |
| --- | --- |
| 博客前台 | 文章列表与详情、分类、标签、搜索、友链、主题切换、站点运行天数 |
| 管理后台 | 登录与验证码、仪表盘、文章编辑、分类与标签、评论管理、友链、站点设置、账户与图片上传 |
| 服务端 | REST API、MyBatis 数据访问、Session 登录校验、验证码生成、Markdown 处理、图片上传与访问 |
| 部署 | Nginx 统一入口、HTTPS、Let's Encrypt 自动续期、Docker 网络通信、上传目录持久化 |

## 技术栈

| 层次 | 使用的技术 |
| --- | --- |
| 前端 | Vue 3、Vite、Vue Router、Pinia、Axios |
| 界面与编辑 | Element Plus、Tailwind CSS、Sass、md-editor-v3 |
| 后端 | Java 21、Spring Boot 4、MyBatis、Hutool Captcha、CommonMark |
| 数据与部署 | MySQL 8、Docker、Nginx |
| 测试 | Vitest、Vue Test Utils、Spring Boot Test |

## 项目结构

```text
.
├── blog-view/                  # Vue 3 博客前台
│   ├── nginx.conf              # 初次签发证书前的 HTTP 入口
│   ├── nginx.d/default.conf    # 生产环境的 HTTPS 入口
│   └── 50-reload-blog-view     # 续期成功后检查并重载 Nginx
├── blog-admin/                 # Vue 3 管理后台
├── blog-api/                   # Spring Boot + MyBatis API
│   └── src/main/resources/
│       └── application.properties.example
├── database/
│   └── init.example.sql        # 脱敏后的初始化脚本，无预置管理员
└── docs/
    └── DEPLOYMENT.md           # 构建、初始化、Docker 部署和更新
```

## 访问结构

```mermaid
flowchart LR
    Browser[浏览器] -->|HTTPS 443| View[blog-view / Nginx]
    Browser -->|HTTP 80| HTTP[证书验证或 308 跳转]
    HTTP -->|验证文件| ACME[Certbot 验证目录]
    View -->|/| Public[博客静态页面]
    View -->|/admin/| Admin[blog-admin / Nginx]
    View -->|/api/ · /common/ · /upload/| API[blog-api / Spring Boot]
    API --> DB[(MySQL)]
    API --> Upload[宿主机上传目录]
```

生产构建中前台使用 `/`，后台使用 `/admin/`，两个前端都通过相对地址 `/api` 请求后端。

公网 HTTPS 由 `blog-view` 处理。HTTP 请求会保留路径和查询参数，跳转到主域名的 HTTPS 地址，证书验证路径除外。首次部署先用 [HTTP 配置](blog-view/nginx.conf) 申请证书，已有证书时直接挂载 [生产配置](blog-view/nginx.d/default.conf)。更新前台时请保留 [端口和挂载参数](docs/DEPLOYMENT.md#run-view)。

## 开始使用

准备 Java 21、Maven、Node.js 22 和 MySQL 8。以下命令从仓库根目录执行，终端示例使用 PowerShell。

```bash
git clone https://github.com/xiyangyuweng/xiyang-blog.git
cd xiyang-blog
```

### 初始化数据库

将 `database/init.example.sql` 导入 MySQL。脚本会创建 `My_blog_db`，并删除重建同名表，仅用于首次初始化或可丢弃的开发数据库。

```sql
SOURCE /你的绝对路径/database/init.example.sql;
```

公开初始化脚本不包含原站点的管理员账户。首次使用时，在 MySQL 中用自己的用户名和密码创建管理员：

```sql
USE My_blog_db;
INSERT INTO tb_admin_user
    (login_user_name, login_password, nick_name, locked)
VALUES
    ('your_admin_name', MD5('replace_with_your_own_password'), '站长', 0);
```

上面的用户名和密码是填写位置，执行前务必替换。当前项目沿用 MD5 密码存储实现，密码哈希升级属于后续改进项。

### 启动后端

```powershell
Copy-Item blog-api/src/main/resources/application.properties.example blog-api/src/main/resources/application.properties
$env:SPRING_DATASOURCE_PASSWORD="你的本地数据库密码"
cd blog-api
mvn spring-boot:run
```

后端默认使用 `localhost:3306/My_blog_db`，端口为 `8080`。可通过 `SPRING_DATASOURCE_URL`、`SPRING_DATASOURCE_USERNAME` 和 `SPRING_DATASOURCE_PASSWORD` 覆盖数据库配置。

上传目录定义在 `blog-api/src/main/java/com/xiyang/my_blog/config/Constants.java`，当前为容器路径 `/blog_api/upload/`；Windows 本地运行时按需设置为可写的本地目录，部署前与 Docker 挂载路径对齐。

### 启动两个前端

分别打开两个终端，从仓库根目录执行：

```powershell
cd blog-view
npm ci
npm run dev
```

```powershell
cd blog-admin
npm ci
npm run dev
```

| 服务 | 本地地址 |
| --- | --- |
| 博客前台 | http://localhost:5173/ |
| 管理后台 | http://localhost:5174/ |
| 后端 API | http://localhost:8080/ |

两个前端的 Vite 开发代理默认指向后端 `8080`。独立预览界面时可使用各模块的 Mock API，具体见模块 README。

## 测试与构建

在两个前端目录分别执行：

```bash
npm run test -- --run
npm run build
```

后端在 `blog-api` 目录执行：

```bash
mvn test
mvn -DskipTests package
```

前端输出到各自的 `dist/`，后端输出到 `blog-api/target/`。完整部署步骤见 [Docker 部署说明](docs/DEPLOYMENT.md)。

