# Blog Admin Frontend Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Status:** Completed and verified on 2026-11-13.

**Goal:** Build an independent Vue 3 admin application at `xiyang.blog/blog-admin`.

**Architecture:** Separate Vite SPA using a compact admin layout, Session authentication, route guards, reusable CRUD screens and an isolated API layer.

**Tech Stack:** Vue 3, Vite, Vue Router, Pinia, Axios, Element Plus, Tailwind CSS, SCSS, Vitest, md-editor-v3, Lucide.

**Spec:** `docs/superpowers/specs/2026-11-13-blog-admin-design.md`

## Global Constraints

- Target directory: `E:\project\My web\xiyang.blog\blog-admin`.
- Dev port: `5174`.
- Backend target: `http://localhost:8080`.
- Use `withCredentials: true` on all Axios requests.
- Login, password, configuration and comment reply endpoints use URL-encoded form data.
- Article, category and link create/update endpoints use JSON.
- Tag creation uses URL-encoded form data.
- Upload uses multipart form data with field name `file`.
- No backend changes unless an interface is proven incorrect.

---

### Task 1: Scaffold And API Contracts

**Files:**
- Create: `package.json`
- Create: `vite.config.js`
- Create: `vitest.config.js`
- Create: `src/api/request.js`
- Create: `src/api/auth.js`
- Create: `src/api/admin.js`
- Test: `src/api/auth.test.js`
- Test: `src/utils/pagination.test.js`
- Test: `src/utils/article.test.js`

**Interfaces:**
- Produces: `encodeForm(data)`, `normalizePage(value)`, `normalizeArticleForm(form)`.
- Produces all admin API methods.

- [ ] Write failing tests for URL encoding, pagination and tag normalization.
- [ ] Run tests and confirm expected failures.
- [ ] Implement request wrappers and normalizers.
- [ ] Run tests and confirm pass.

### Task 2: Authentication And Shell

**Files:**
- Create: `src/main.js`, `src/App.vue`, `src/router/index.js`
- Create: `src/stores/auth.js`, `src/stores/layout.js`
- Create: `src/components/layout/AdminLayout.vue`
- Create: `src/components/layout/AdminSidebar.vue`
- Create: `src/components/layout/AdminTopbar.vue`
- Create: `src/views/LoginView.vue`

**Interfaces:**
- Produces `useAuthStore()` with `login`, `logout`, `fetchProfile`.
- Produces protected route behavior for all admin screens.

- [ ] Implement login form, captcha refresh and Session handling.
- [ ] Implement route guard and 401 handling.
- [ ] Implement desktop sidebar, mobile drawer and top bar.
- [ ] Build and verify.

### Task 3: Dashboard And CRUD Building Blocks

**Files:**
- Create: `src/views/DashboardView.vue`
- Create: `src/components/ui/PageHeader.vue`
- Create: `src/components/ui/EmptyState.vue`
- Create: `src/components/ui/ImageUploader.vue`
- Create: `src/components/ui/StatusTag.vue`

**Interfaces:**
- Produces reusable page headers, empty states, upload and status display.
- Dashboard consumes list endpoint totals.

- [ ] Implement dashboard cards and recent content panels.
- [ ] Implement upload component.
- [ ] Build and verify.

### Task 4: Article Management

**Files:**
- Create: `src/views/articles/ArticleListView.vue`
- Create: `src/views/articles/ArticleEditorView.vue`
- Create: `src/components/articles/ArticleForm.vue`

**Interfaces:**
- Consumes article admin APIs and upload API.
- Produces create/edit/delete flows with Markdown and cover preview.

- [ ] Implement list, pagination and deletion.
- [ ] Implement article form normalization.
- [ ] Implement Markdown editor and upload.
- [ ] Build and verify.

### Task 5: Taxonomy, Comments And Links

**Files:**
- Create: `src/views/CategoriesView.vue`
- Create: `src/views/TagsView.vue`
- Create: `src/views/CommentsView.vue`
- Create: `src/views/LinksView.vue`

**Interfaces:**
- Consumes category, tag, comment and link APIs.
- Produces complete create/edit/delete, approval and reply workflows.

- [ ] Implement category management.
- [ ] Implement tag management.
- [ ] Implement comment moderation and reply.
- [ ] Implement link management.
- [ ] Build and verify.

### Task 6: Settings And Account

**Files:**
- Create: `src/views/SettingsView.vue`
- Create: `src/views/AccountView.vue`

**Interfaces:**
- Consumes configuration and password APIs.
- Produces website, author, footer and password forms.

- [ ] Implement settings groups and form encoding.
- [ ] Implement password change and forced logout.
- [ ] Build and verify.

### Task 7: Integration And Browser QA

**Files:**
- Create: `.env.example`
- Create: `README.md`
- Create: `scripts/mock-admin-api.mjs`

**Interfaces:**
- Produces local setup documentation and test fixture server.

- [ ] Verify all backend admin endpoints.
- [ ] Verify desktop and mobile layouts.
- [ ] Verify login, upload, CRUD and logout.
- [ ] Run tests, production build and dependency audit.
