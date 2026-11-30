# Blog View Public Frontend Design

## Goal

Build a standalone Vue 3 public blog frontend at
`E:\project\My web\xiyang.blog\blog-view` that follows the visual language of
`mrzym99/vue3-blog` and connects to the existing Spring Boot public API.

## Scope

Included:

- Full-screen home hero with dynamic article cover and canvas fallback.
- Paginated article feed.
- Category overview and category article list.
- Tag overview and tag article list.
- Search result list.
- Article detail page with Markdown-rendered HTML from the backend.
- Friend links page.
- Responsive header, mobile drawer, dark mode, loading and empty states.
- API proxy for local development.

Excluded:

- Comments.
- Admin management.
- User accounts and authentication.
- Photo albums, music, chat and other features without public backend APIs.
- Timeline because the backend has no all-articles timeline endpoint.

## Architecture

- Vue 3 with Vite and JavaScript.
- Vue Router for public pages.
- Pinia for site metadata and theme state.
- Axios for API access with `withCredentials: true`.
- Element Plus for cards, pagination, skeleton, drawer and message components.
- Tailwind CSS for layout utilities.
- SCSS and CSS variables for the reference project's visual language.
- Lucide Vue icons in place of the reference project's icon font.

## Routes

| Route | Purpose |
| --- | --- |
| `/home` | Home hero and article feed |
| `/category` | Category overview |
| `/tag` | Tag overview |
| `/article-list?type=category&value=...&page=1` | Category articles |
| `/article-list?type=tag&value=...&page=1` | Tag articles |
| `/article-list?type=search&value=...&page=1` | Search results |
| `/article/:id` | Article detail |
| `/links` | Grouped friend links |
| `/:pathMatch(.*)*` | Not found |

`/` redirects to `/home`.

## API Contract

- `GET /api/public/blogs`
- `GET /api/public/blogs/page/{pageNum}`
- `GET /api/public/blogs/{blogId}`
- `GET /api/public/categories`
- `GET /api/public/tags`
- `GET /api/public/links`
- `GET /api/public/category/{categoryName}?page={page}`
- `GET /api/public/tag/{tagName}?page={page}`
- `GET /api/public/search/{keyword}?page={page}`

The API response wrapper is `{ resultCode, message, data }`.
Paginated data is `{ totalCount, pageSize, totalPage, currPage, list }`.

## Visual System

- Primary blue: `#49b1f5`.
- Secondary blue: `#5cbfef`.
- Light background: `#fff`.
- Dark background: `#282828`.
- Dark card: `#303030`.
- Light card: `#fff`.
- Font stack follows the reference project with Chinese system fonts.
- Home uses a `18/6` desktop split for article feed and sidebar.
- Article cards alternate cover side and use fixed desktop height.
- Header is fixed, transparent at the top and hides while scrolling down.
- Mobile hides the sidebar and uses a drawer menu.

## Site Configuration

The backend has no public configuration endpoint. Values live in
`src/config/site.js`:

- Site name, short name and description.
- Bio and announcement.
- Avatar fallback.
- Start date.
- Social links.
- Footer text.
- Optional hero cover override.

## Error Handling

- HTTP and business errors surface through Element Plus messages.
- Missing category/tag/search results render a clear empty state.
- Missing article renders a dedicated 404 view.
- Cover image failures fall back to a neutral local placeholder treatment.

## Testing

- API path construction and response unwrapping are unit tested with Vitest.
- Route query normalization is unit tested.
- Production build must pass.
- The local dev server is checked in a real browser at desktop and mobile sizes.
- Public API requests are verified against the running Spring Boot backend when
  the local database is available.
