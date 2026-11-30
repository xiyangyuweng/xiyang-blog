# Blog Admin Frontend Design

## Goal

Create an independent Vue 3 admin application at
`E:\project\My web\xiyang.blog\blog-admin` for the existing Spring Boot blog
backend. The public frontend remains in `blog-view`.

## Scope

Included:

- Session-based admin login with image captcha.
- Protected routes and logout.
- Dashboard counts derived from admin list endpoints.
- Article list, create, edit and delete.
- Markdown editor with preview and cover upload.
- Category CRUD.
- Tag list, create and delete.
- Comment moderation, reply and delete.
- Friend link CRUD.
- Website, author, footer and password settings.
- Responsive admin layout with a compact sidebar and top bar.

Excluded:

- Public blog pages.
- New backend endpoints.
- Multi-role permission management.

## Architecture

- Vue 3 + Vite + JavaScript.
- Vue Router + Pinia.
- Axios with `withCredentials: true`.
- Element Plus for forms, tables, dialogs, pagination and feedback.
- Tailwind CSS and SCSS for the application shell.
- `md-editor-v3` for Markdown authoring.
- Lucide icons for navigation and actions.

## Authentication

- The captcha image comes from `/common/kaptcha`.
- Login sends `userName`, `password` and `verifyCode` as URL-encoded form data.
- All admin requests include the browser Session cookie.
- `/api/admin/profile` is the source of truth for an active login.
- A `401` response clears the local profile and returns to login.

## Routes

| Route | Screen |
| --- | --- |
| `/login` | Login |
| `/dashboard` | Overview |
| `/articles` | Article list |
| `/articles/new` | New article |
| `/articles/:id/edit` | Edit article |
| `/categories` | Categories |
| `/tags` | Tags |
| `/comments` | Comments |
| `/links` | Friend links |
| `/settings` | Site settings |
| `/account` | Account and password |

`/` redirects to `/dashboard`.

## API Mapping

- Login: `POST /api/admin/login`
- Logout: `POST /api/admin/logout`
- Profile: `GET /api/admin/profile`
- Password: `POST /api/admin/profile/password`
- Articles: `/api/admin/blogs`
- Categories: `/api/admin/categories`
- Tags: `/api/admin/tags`
- Comments: `/api/admin/comments`
- Links: `/api/admin/links`
- Settings: `/api/admin/configurations`
- Upload: `POST /api/admin/upload/file`

## Visual Direction

- Compact, utilitarian admin workspace.
- Sidebar width around 230px on desktop.
- Light neutral workspace with a dark sidebar.
- Primary accent matches the public blog: `#49b1f5`.
- High-density tables, restrained cards and concise labels.
- Mobile navigation collapses into a drawer.

## Verification

- Unit tests for form encoding, pagination and article form normalization.
- Production build must pass.
- Login, route guards and all CRUD pages tested against a local mock API.
- Final smoke test against the Spring Boot backend.
