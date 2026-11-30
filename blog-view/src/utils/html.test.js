import { describe, expect, it } from "vitest";
import { sanitizeArticleHtml } from "./html";

describe("sanitizeArticleHtml", () => {
  it("removes scripts, embedded frames and event handlers", () => {
    const result = sanitizeArticleHtml(
      '<p onclick="alert(1)">正文</p><script>alert(1)</script><iframe src="x"></iframe>',
    );

    expect(result).toContain("<p>正文</p>");
    expect(result).not.toContain("script");
    expect(result).not.toContain("iframe");
    expect(result).not.toContain("onclick");
  });

  it("removes javascript links", () => {
    const result = sanitizeArticleHtml(
      '<a href="javascript:alert(1)">危险链接</a>',
    );

    expect(result).toBe("<a>危险链接</a>");
  });

  it("keeps safe article markup", () => {
    const result = sanitizeArticleHtml(
      '<h2>标题</h2><p><strong>正文</strong></p><img src="https://example.com/a.png" alt="图">',
    );

    expect(result).toContain("<h2>标题</h2>");
    expect(result).toContain("<strong>正文</strong>");
    expect(result).toContain('src="https://example.com/a.png"');
  });
});
