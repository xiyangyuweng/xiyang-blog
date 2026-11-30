export function normalizePage(value, fallback = 1) {
  const page = Number.parseInt(value, 10);
  return Number.isInteger(page) && page > 0 ? page : fallback;
}

export function normalizePageResult(data) {
  return {
    totalCount: Number(data?.totalCount) || 0,
    pageSize: Number(data?.pageSize) || 10,
    totalPage: Number(data?.totalPage) || 0,
    currPage: normalizePage(data?.currPage),
    list: Array.isArray(data?.list) ? data.list : [],
  };
}
