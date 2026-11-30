import http from "./request";

const LIST_TYPES = {
  home: "home",
  category: "category",
  tag: "tag",
  search: "search",
};

export function normalizePage(value, fallback = 1) {
  const page = Number.parseInt(value, 10);
  return Number.isInteger(page) && page > 0 ? page : fallback;
}

export function normalizeBlogId(value) {
  if (!/^\d+$/.test(String(value ?? ""))) {
    return null;
  }

  const blogId = Number(value);
  return Number.isSafeInteger(blogId) && blogId > 0 ? blogId : null;
}

export function buildBlogListRequest({
  type = LIST_TYPES.home,
  value = "",
  page = 1,
} = {}) {
  const normalizedType = Object.prototype.hasOwnProperty.call(
    LIST_TYPES,
    type,
  )
    ? type
    : LIST_TYPES.home;
  const normalizedPage = normalizePage(page);
  const encodedValue = encodeURIComponent(String(value ?? "").trim());

  if (normalizedType === LIST_TYPES.category) {
    return {
      path: `/public/category/${encodedValue}`,
      params: { page: normalizedPage },
    };
  }

  if (normalizedType === LIST_TYPES.tag) {
    return {
      path: `/public/tag/${encodedValue}`,
      params: { page: normalizedPage },
    };
  }

  if (normalizedType === LIST_TYPES.search) {
    return {
      path: `/public/search/${encodedValue}`,
      params: { page: normalizedPage },
    };
  }

  return {
    path: `/public/blogs/page/${normalizedPage}`,
    params: {},
  };
}

export async function getBlogPage(page = 1) {
  const request = buildBlogListRequest({ type: "home", page });
  return http.get(request.path, { params: request.params });
}

export async function getBlogDetail(blogId) {
  return http.get(`/public/blogs/${blogId}`);
}

export async function getCategories() {
  return http.get("/public/categories");
}

export async function getTags() {
  return http.get("/public/tags");
}

export async function getLinks() {
  return http.get("/public/links");
}

export async function getCategoryBlogs(categoryName, page = 1) {
  const request = buildBlogListRequest({
    type: "category",
    value: categoryName,
    page,
  });
  return http.get(request.path, { params: request.params });
}

export async function getTagBlogs(tagName, page = 1) {
  const request = buildBlogListRequest({
    type: "tag",
    value: tagName,
    page,
  });
  return http.get(request.path, { params: request.params });
}

export async function searchBlogs(keyword, page = 1) {
  const request = buildBlogListRequest({
    type: "search",
    value: keyword,
    page,
  });
  return http.get(request.path, { params: request.params });
}

export async function getArticleList({ type, value, page }) {
  if (type === "category") {
    return getCategoryBlogs(value, page);
  }

  if (type === "tag") {
    return getTagBlogs(value, page);
  }

  if (!String(value ?? "").trim()) {
    return {
      resultCode: 200,
      message: "请输入搜索关键字",
      data: {
        totalCount: 0,
        pageSize: 9,
        totalPage: 0,
        currPage: 1,
        list: [],
      },
    };
  }

  return searchBlogs(value, page);
}
