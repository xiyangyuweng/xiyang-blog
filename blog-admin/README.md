# 管理后台 · Blog Admin

Vue 3 + Element Plus 管理后台，支持文章、分类、标签、评论、友链与站点配置维护。项目概览见 [仓库首页](../README.md)，容器部署见 [部署说明](../docs/DEPLOYMENT.md)。

生产环境按 `/admin/` 构建，Docker 中的文件目录为 `/usr/share/nginx/html/admin/`。开发环境使用下方独立端口。

Vue 3 admin frontend for `../blog-api`.

## Start

Start the Spring Boot backend on port `8080`, then run:

```powershell
cd blog-admin
npm install --cache .npm-cache
npm run dev
```

Open `http://localhost:5174`.

## Mock preview

The management UI can be reviewed without changing the database:

```powershell
npm run mock:api
$env:VITE_PROXY_TARGET="http://localhost:18081"
npm run dev
```

The mock login accepts any username, password and captcha value.

## Commands

```powershell
npm run test -- --run
npm run build
npm run preview
```

## Notes

- All API calls include the browser Session cookie.
- Login, password, configuration and comment reply requests use URL-encoded form data.
- Article, category and friend-link writes use JSON.
- Uploads use multipart form data with field name `file`.
- The public blog is expected at `http://localhost:5173`.
