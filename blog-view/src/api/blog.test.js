import { describe, expect, it } from "vitest";
import {
  buildBlogListRequest,
  normalizeBlogId,
  normalizePage,
} from "./blog";

describe("normalizePage", () => {
  it("uses the first page for invalid values", () => {
    expect(normalizePage("abc")).toBe(1);
    expect(normalizePage(0)).toBe(1);
    expect(normalizePage(-3)).toBe(1);
  });

  it("keeps positive integer pages", () => {
    expect(normalizePage("4")).toBe(4);
  });
});

describe("buildBlogListRequest", () => {
  it("builds the home pagination path", () => {
    expect(buildBlogListRequest({ type: "home", page: "2" })).toEqual({
      path: "/public/blogs/page/2",
      params: {},
    });
  });

  it("encodes category names and clamps the page", () => {
    expect(
      buildBlogListRequest({
        type: "category",
        value: "前端 / Vue",
        page: "0",
      }),
    ).toEqual({
      path: "/public/category/%E5%89%8D%E7%AB%AF%20%2F%20Vue",
      params: { page: 1 },
    });
  });

  it("encodes tag and search values", () => {
    expect(
      buildBlogListRequest({
        type: "tag",
        value: "Vue 3",
        page: "3",
      }),
    ).toEqual({
      path: "/public/tag/Vue%203",
      params: { page: 3 },
    });

    expect(
      buildBlogListRequest({
        type: "search",
        value: "接口 联调",
        page: "1",
      }),
    ).toEqual({
      path: "/public/search/%E6%8E%A5%E5%8F%A3%20%E8%81%94%E8%B0%83",
      params: { page: 1 },
    });
  });
});

describe("normalizeBlogId", () => {
  it("keeps positive numeric article IDs", () => {
    expect(normalizeBlogId("12")).toBe(12);
  });

  it("rejects empty, negative and decimal article IDs", () => {
    expect(normalizeBlogId("")).toBeNull();
    expect(normalizeBlogId("-1")).toBeNull();
    expect(normalizeBlogId("1.5")).toBeNull();
  });
});
