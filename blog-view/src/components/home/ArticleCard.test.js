import { mount } from "@vue/test-utils";
import { describe, expect, it } from "vitest";
import ArticleCard from "./ArticleCard.vue";

describe("ArticleCard", () => {
  it("renders the article title, category and date", () => {
    const wrapper = mount(ArticleCard, {
      props: {
        article: {
          blogId: 7,
          blogTitle: "Spring Boot 接口联调",
          blogCategoryName: "后端",
          blogCategoryIcon: "",
          blogCoverImage: "",
          createTime: "2026-11-04",
        },
      },
      global: {
        stubs: {
          RouterLink: {
            template: "<a><slot /></a>",
          },
        },
      },
    });

    expect(wrapper.text()).toContain("Spring Boot 接口联调");
    expect(wrapper.text()).toContain("后端");
    expect(wrapper.text()).toContain("2026-11-04");
  });
});
