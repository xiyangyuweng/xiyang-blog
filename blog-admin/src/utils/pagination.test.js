import { describe, expect, it } from "vitest";
import { normalizePage, normalizePageResult } from "./pagination";

describe("normalizePage", () => {
  it("clamps invalid and non-positive pages to one", () => {
    expect(normalizePage("bad")).toBe(1);
    expect(normalizePage(0)).toBe(1);
    expect(normalizePage(-2)).toBe(1);
  });

  it("keeps positive integer pages", () => {
    expect(normalizePage("3")).toBe(3);
  });
});

describe("normalizePageResult", () => {
  it("provides stable defaults for missing page data", () => {
    expect(normalizePageResult()).toEqual({
      totalCount: 0,
      pageSize: 10,
      totalPage: 0,
      currPage: 1,
      list: [],
    });
  });
});
