function splitTags(value) {
  return String(value ?? "")
    .split(/[,，]/)
    .map((tag) => tag.trim())
    .filter(Boolean);
}

export function normalizeTagInput(value) {
  return [...new Set(splitTags(value))].join(",");
}

export function parseTagInput(value) {
  return [...new Set(splitTags(value))];
}

export function normalizeArticleForm(form) {
  return {
    blogTitle: String(form.blogTitle ?? "").trim(),
    blogSubUrl: String(form.blogSubUrl ?? "").trim(),
    blogCoverImage: String(form.blogCoverImage ?? "").trim(),
    blogCategoryId: Number(form.blogCategoryId) || null,
    blogTags: normalizeTagInput(form.blogTags),
    blogStatus: Number(form.blogStatus),
    enableComment: Number(form.enableComment),
    blogContent: String(form.blogContent ?? "").trim(),
  };
}

export function articleToForm(article = {}) {
  return {
    blogTitle: article.blogTitle ?? "",
    blogSubUrl: article.blogSubUrl ?? "",
    blogCoverImage: article.blogCoverImage ?? "",
    blogCategoryId: article.blogCategoryId ?? null,
    blogTags: parseTagInput(article.blogTags).join(","),
    blogStatus: Number(article.blogStatus ?? 0),
    enableComment: Number(article.enableComment ?? 1),
    blogContent: article.blogContent ?? "",
  };
}
