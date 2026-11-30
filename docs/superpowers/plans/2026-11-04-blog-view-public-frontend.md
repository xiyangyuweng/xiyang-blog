# Blog View Public Frontend Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Status:** Completed and verified on 2026-11-04.

**Goal:** Build the public Vue 3 blog frontend at `xiyang.blog/blog-view` against the existing Spring Boot API.

**Architecture:** A Vite SPA with Vue Router, Pinia, Axios, Element Plus and SCSS. API access is isolated under `src/api`, visual building blocks under `src/components`, route screens under `src/views`, and site-level configuration under `src/config`.

**Tech Stack:** Vue 3, Vite, JavaScript, Vue Router, Pinia, Axios, Element Plus, Tailwind CSS, SCSS, Vitest, Vue Test Utils.

**Spec:** `docs/superpowers/specs/2026-11-04-blog-view-public-frontend-design.md`

## Global Constraints

- Target directory is `E:\project\My web\xiyang.blog\blog-view`.
- Frontend dev port is `5173`.
- Backend API port is `8080`.
- Vite proxy must forward `/api` to `http://localhost:8080` without removing `/api`.
- Axios must set `withCredentials: true`.
- Comments and admin features are excluded.
- All UI copy is Chinese.
- Primary color is `#49b1f5`.
- Do not copy unrelated features from the reference repository.

---

### Task 1: Scaffold And Test Harness

**Files:**
- Create: `package.json`
- Create: `vite.config.js`
- Create: `vitest.config.js`
- Create: `index.html`
- Create: `postcss.config.cjs`
- Create: `tailwind.config.cjs`

**Interfaces:**
- Produces: `npm run dev`, `npm run build`, `npm run test`.
- Produces: Vite dev proxy for `/api`.

- [ ] **Step 1: Create Vite and Vitest configuration.**
- [ ] **Step 2: Install dependencies.**
- [ ] **Step 3: Run `npm run test -- --run` and confirm the harness starts.**

### Task 2: API Contract Tests And Client

**Files:**
- Create: `src/api/request.js`
- Create: `src/api/blog.js`
- Create: `src/utils/query.js`
- Test: `src/api/blog.test.js`
- Test: `src/utils/query.test.js`

**Interfaces:**
- Produces: `getBlogPage(page)`, `getBlogDetail(id)`, `getCategories()`, `getTags()`, `getLinks()`, `getCategoryBlogs(name, page)`, `getTagBlogs(name, page)`, `searchBlogs(keyword, page)`.
- Produces: `readListQuery(routeQuery)` returning `{ type, value, page }`.

- [ ] **Step 1: Write failing tests for path encoding and page normalization.**

```js
expect(buildListRequest({ type: "search", value: "Vue 3", page: "2" }))
  .toEqual({ path: "/public/search/Vue%203", params: { page: 2 } });
```

- [ ] **Step 2: Run `npm run test -- --run` and confirm failure.**
- [ ] **Step 3: Implement the request builders and Axios wrapper.**
- [ ] **Step 4: Run tests and confirm pass.**

### Task 3: App Shell And Visual Foundation

**Files:**
- Create: `src/main.js`
- Create: `src/App.vue`
- Create: `src/router/index.js`
- Create: `src/config/site.js`
- Create: `src/styles/base.scss`
- Create: `src/styles/markdown.scss`
- Create: `src/components/layout/AppHeader.vue`
- Create: `src/components/layout/AppFooter.vue`
- Create: `src/components/layout/AppLayout.vue`
- Create: `src/stores/site.js`

**Interfaces:**
- Produces: global routing and fixed header layout.
- Produces: `useSiteStore()` with theme and site metadata.

- [ ] **Step 1: Implement route skeleton and test it.**
- [ ] **Step 2: Implement header, footer, dark mode and mobile drawer.**
- [ ] **Step 3: Add global CSS variables that match the reference palette.**
- [ ] **Step 4: Run tests and build.**

### Task 4: Home Hero And Article Feed

**Files:**
- Create: `src/views/HomeView.vue`
- Create: `src/components/home/HeroSection.vue`
- Create: `src/components/home/ArticleCard.vue`
- Create: `src/components/home/ArticleSkeleton.vue`
- Create: `src/components/home/SidebarPanel.vue`
- Create: `src/components/ui/EmptyState.vue`
- Create: `src/components/ui/SourceMark.vue`

**Interfaces:**
- Consumes: `getBlogPage(page)`.
- Consumes: `getCategories()`, `getTags()`.
- Produces: home feed pagination with 9 items per backend page.
- Produces: sidebar counts from live API data.

- [ ] **Step 1: Write a component test asserting that a title and category label render.**
- [ ] **Step 2: Run the test and confirm failure.**
- [ ] **Step 3: Implement the hero, cards, skeleton and sidebar.**
- [ ] **Step 4: Run tests and build.**

### Task 5: Category, Tag, Search And Links

**Files:**
- Create: `src/views/CategoryView.vue`
- Create: `src/views/TagView.vue`
- Create: `src/views/ArticleListView.vue`
- Create: `src/views/LinksView.vue`
- Create: `src/components/ui/PageBanner.vue`
- Test: `src/utils/query.test.js`

**Interfaces:**
- Consumes: all list APIs.
- Produces: query-driven article lists and grouped link display.

- [ ] **Step 1: Write failing query normalization tests for category, tag and search.**
- [ ] **Step 2: Implement category and tag overview pages.**
- [ ] **Step 3: Implement the shared article list page.**
- [ ] **Step 4: Implement grouped links using keys `0`, `1` and `2`.**
- [ ] **Step 5: Run tests and build.**

### Task 6: Article Detail And Error State

**Files:**
- Create: `src/views/ArticleView.vue`
- Create: `src/views/NotFoundView.vue`
- Create: `src/components/article/ArticleMeta.vue`
- Create: `src/components/article/ArticleToc.vue`
- Create: `src/styles/markdown.scss`

**Interfaces:**
- Consumes: `getBlogDetail(id)`.
- Produces: safe rendering of backend HTML with article metadata and optional TOC.

- [ ] **Step 1: Write a failing test for invalid article IDs.**
- [ ] **Step 2: Implement detail loading, error handling and 404.**
- [ ] **Step 3: Add Markdown/HTML content styles.**
- [ ] **Step 4: Run tests and build.**

### Task 7: Backend And Browser Verification

**Files:**
- Create: `.env.example`
- Create: `README.md`

**Interfaces:**
- Produces: documented local start commands.

- [ ] **Step 1: Start the backend on port 8080.**
- [ ] **Step 2: Query each public endpoint and verify wrapper fields.**
- [ ] **Step 3: Start the frontend on port 5173.**
- [ ] **Step 4: Verify desktop and mobile layouts in the browser.**
- [ ] **Step 5: Run the production build and tests.**
