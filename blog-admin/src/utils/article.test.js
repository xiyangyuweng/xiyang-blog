import { describe, expect, it } from "vitest";
import {
  normalizeArticleForm,
  normalizeTagInput,
  parseTagInput,
} from "./article";

describe("normalizeTagInput", () => {
  it("trims, removes blanks and de-duplicates tags", () => {
    expect(normalizeTagInput(" Vue, Spring ,, Vue ")).toBe(
      "Vue,Spring",
    );
  });
});

describe("parseTagInput", () => {
  it("returns a tag array for editing", () => {
    expect(parseTagInput("Vue, Spring")).toEqual(["Vue", "Spring"]);
  });
});

describe("normalizeArticleForm", () => {
  it("converts form values to backend-compatible types", () => {
    expect(
      normalizeArticleForm({
        blogTitle: "  标题  ",
        blogCategoryId: "2",
        blogTags: " Vue,Spring ",
        blogCoverImage: " /upload/a.png ",
        blogContent: "正文",
        blogStatus: "1",
        enableComment: "0",
        blogSubUrl: " hello ",
      }),
    ).toMatchObject({
      blogTitle: "标题",
      blogCategoryId: 2,
      blogTags: "Vue,Spring",
      blogCoverImage: "/upload/a.png",
      blogStatus: 1,
      enableComment: 0,
      blogSubUrl: "hello",
    });
  });
});
