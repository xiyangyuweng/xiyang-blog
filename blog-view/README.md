# 博客前台 · Blog View

Vue 3 博客阅读界面，提供文章、分类、标签、搜索、友链和主题切换。项目概览见 [仓库首页](../README.md)，容器部署见 [部署说明](../docs/DEPLOYMENT.md)。

Vue 3 public frontend for the Spring Boot blog API in `../blog-api`.

## Local development

```powershell
npm install --cache .npm-cache
npm run dev
```

The frontend runs at `http://localhost:5173` and proxies `/api` to
`http://localhost:8080`.

When the backend database has no public content yet, the visual layout can be
checked with the local fixture API:

```powershell
npm run mock:api
$env:VITE_PROXY_TARGET="http://localhost:18080"
npm run dev
```

## Configuration

Copy `.env.example` to `.env.local` when the backend is not on the default
address. `VITE_API_BASE_URL` is normally left empty so all API requests use the
Vite proxy in development.

Site name, bio, announcement, social links and footer text are configured in
`src/config/site.js` because the backend currently exposes site configuration
only through the authenticated admin API.

## Commands

```powershell
npm run test -- --run
npm run build
npm run preview
```

For production history-mode routing, configure the web server to serve
`index.html` for unmatched frontend routes. Keep `VITE_BASE_PATH=/` when the
site is deployed at the domain root, or change it to a subdirectory such as
`/blog/`.

## Included routes

- `/home`
- `/category`
- `/tag`
- `/article-list`
- `/article/:id`
- `/links`

Comments and the admin interface are intentionally out of scope.
