import { normalizePage } from "@/api/blog";

const SUPPORTED_TYPES = new Set(["category", "tag", "search"]);

export function normalizeArticleListQuery(query = {}) {
  const type = SUPPORTED_TYPES.has(query.type) ? query.type : "search";
  const value = String(query.value ?? "").trim();

  return {
    type,
    value,
    page: normalizePage(query.page),
  };
}
