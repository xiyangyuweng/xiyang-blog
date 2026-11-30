import { describe, expect, it } from "vitest";
import { normalizeArticleListQuery } from "./query";

describe("normalizeArticleListQuery", () => {
  it("keeps supported list types and trims values", () => {
    expect(
      normalizeArticleListQuery({
        type: "category",
        value: "  前端  ",
        page: "2",
      }),
    ).toEqual({
      type: "category",
      value: "前端",
      page: 2,
    });
  });

  it("falls back to search for unsupported types", () => {
    expect(
      normalizeArticleListQuery({
        type: "unknown",
        value: "Vue",
        page: "bad",
      }),
    ).toEqual({
      type: "search",
      value: "Vue",
      page: 1,
    });
  });

  it("returns an empty search value when none is supplied", () => {
    expect(normalizeArticleListQuery({})).toEqual({
      type: "search",
      value: "",
      page: 1,
    });
  });
});
