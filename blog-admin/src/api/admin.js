import http from "./request";
import { encodeForm } from "./auth";

const formHeaders = {
  headers: {
    "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8",
  },
};

export async function getArticles(params = {}) {
  return http.get("/admin/blogs", { params });
}

export async function getArticle(id) {
  return http.get(`/admin/blogs/${id}`);
}

export async function createArticle(payload) {
  return http.post("/admin/blogs", payload);
}

export async function updateArticle(id, payload) {
  return http.put(`/admin/blogs/${id}`, payload);
}

export async function deleteArticle(id) {
  return http.delete(`/admin/blogs/${id}`);
}

export async function getCategories(params = {}) {
  return http.get("/admin/categories", { params });
}

export async function createCategory(payload) {
  return http.post("/admin/categories", payload);
}

export async function updateCategory(id, payload) {
  return http.put(`/admin/categories/${id}`, payload);
}

export async function deleteCategory(id) {
  return http.delete(`/admin/categories/${id}`);
}

export async function getTags(params = {}) {
  return http.get("/admin/tags", { params });
}

export async function createTag(tagName) {
  return http.post(
    "/admin/tags",
    encodeForm({ tagName }),
    formHeaders,
  );
}

export async function deleteTag(id) {
  return http.delete(`/admin/tags/${id}`);
}

export async function getComments(params = {}) {
  return http.get("/admin/comments", { params });
}

export async function approveComments(ids) {
  return http.post("/admin/comments/checkDone", ids);
}

export async function replyComment(commentId, replyBody) {
  return http.post(
    "/admin/comments/reply",
    encodeForm({ commentId, replyBody }),
    formHeaders,
  );
}

export async function deleteComment(id) {
  return http.delete(`/admin/comments/${id}`);
}

export async function getLinks(params = {}) {
  return http.get("/admin/links", { params });
}

export async function createLink(payload) {
  return http.post("/admin/links", payload);
}

export async function updateLink(id, payload) {
  return http.put(`/admin/links/${id}`, payload);
}

export async function deleteLink(id) {
  return http.delete(`/admin/links/${id}`);
}

export async function getConfigs() {
  return http.get("/admin/configurations");
}

export async function updateWebsiteConfig(payload) {
  return http.post(
    "/admin/configurations/website",
    encodeForm(payload),
    formHeaders,
  );
}

export async function updateUserConfig(payload) {
  return http.post(
    "/admin/configurations/userInfo",
    encodeForm(payload),
    formHeaders,
  );
}

export async function updateFooterConfig(payload) {
  return http.post(
    "/admin/configurations/footer",
    encodeForm(payload),
    formHeaders,
  );
}

export async function uploadImage(file) {
  const formData = new FormData();
  formData.append("file", file);

  return http.post("/admin/upload/file", formData, {
    headers: { "Content-Type": "multipart/form-data" },
  });
}
