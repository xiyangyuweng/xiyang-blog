import http from "node:http";

const articles = [
  {
    blogId: 1,
    blogTitle: "从接口契约开始搭建一个可持续维护的 Vue 3 前端",
    blogSubUrl: "vue3-api-contract",
    blogCoverImage: "",
    blogCategoryId: 1,
    blogCategoryIcon: "",
    blogCategoryName: "前端工程",
    createTime: "2026-11-04",
  },
  {
    blogId: 2,
    blogTitle: "Spring Boot 与 Vite 本地联调：代理、跨域和 Session",
    blogSubUrl: "spring-vite-session",
    blogCoverImage: "",
    blogCategoryId: 2,
    blogCategoryIcon: "",
    blogCategoryName: "后端实践",
    createTime: "2026-11-02",
  },
  {
    blogId: 3,
    blogTitle: "把个人博客做成长期项目，而不是一次性作业",
    blogSubUrl: "long-term-blog",
    blogCoverImage: "",
    blogCategoryId: 3,
    blogCategoryIcon: "",
    blogCategoryName: "产品思考",
    createTime: "2026-10-28",
  },
  {
    blogId: 4,
    blogTitle: "在有限时间里维护一个清晰的知识库",
    blogSubUrl: "knowledge-base",
    blogCoverImage: "",
    blogCategoryId: 4,
    blogCategoryIcon: "",
    blogCategoryName: "学习方法",
    createTime: "2026-10-21",
  },
  {
    blogId: 5,
    blogTitle: "使用 Tailwind 时，如何避免页面看起来像模板",
    blogSubUrl: "tailwind-design",
    blogCoverImage: "",
    blogCategoryId: 1,
    blogCategoryIcon: "",
    blogCategoryName: "前端工程",
    createTime: "2026-10-16",
  },
  {
    blogId: 6,
    blogTitle: "REST 接口设计中的边界感",
    blogSubUrl: "rest-boundaries",
    blogCoverImage: "",
    blogCategoryId: 2,
    blogCategoryIcon: "",
    blogCategoryName: "后端实践",
    createTime: "2026-10-09",
  },
  {
    blogId: 7,
    blogTitle: "用真实数据驱动个人网站的视觉设计",
    blogSubUrl: "data-driven-design",
    blogCoverImage: "",
    blogCategoryId: 3,
    blogCategoryIcon: "",
    blogCategoryName: "产品思考",
    createTime: "2026-09-27",
  },
  {
    blogId: 8,
    blogTitle: "一次重构里，怎样判断哪些功能该删掉",
    blogSubUrl: "refactor-scope",
    blogCoverImage: "",
    blogCategoryId: 3,
    blogCategoryIcon: "",
    blogCategoryName: "产品思考",
    createTime: "2026-09-18",
  },
];

const categories = [
  { categoryId: 1, categoryName: "前端工程", categoryIcon: "" },
  { categoryId: 2, categoryName: "后端实践", categoryIcon: "" },
  { categoryId: 3, categoryName: "产品思考", categoryIcon: "" },
  { categoryId: 4, categoryName: "学习方法", categoryIcon: "" },
];

const tags = [
  { tagId: 1, tagName: "Vue 3", tagCount: 8 },
  { tagId: 2, tagName: "Spring Boot", tagCount: 6 },
  { tagId: 3, tagName: "TypeScript", tagCount: 4 },
  { tagId: 4, tagName: "设计", tagCount: 7 },
  { tagId: 5, tagName: "接口联调", tagCount: 3 },
  { tagId: 6, tagName: "工程化", tagCount: 5 },
  { tagId: 7, tagName: "写作", tagCount: 2 },
  { tagId: 8, tagName: "长期主义", tagCount: 4 },
];

const links = {
  0: [
    {
      linkId: 1,
      linkType: 0,
      linkName: "Vue.js",
      linkUrl: "https://vuejs.org/",
      linkDescription: "渐进式 JavaScript 框架",
    },
    {
      linkId: 2,
      linkType: 0,
      linkName: "Spring",
      linkUrl: "https://spring.io/",
      linkDescription: "Java 应用开发框架",
    },
  ],
  1: [
    {
      linkId: 3,
      linkType: 1,
      linkName: "MDN Web Docs",
      linkUrl: "https://developer.mozilla.org/",
      linkDescription: "可靠的前端技术文档",
    },
    {
      linkId: 4,
      linkType: 1,
      linkName: "GitHub",
      linkUrl: "https://github.com/",
      linkDescription: "代码托管与开源协作",
    },
  ],
  2: [],
};

const detail = {
  blogId: 1,
  blogTitle: articles[0].blogTitle,
  blogCategoryId: 1,
  commentCount: 0,
  blogCategoryIcon: "",
  blogCategoryName: "前端工程",
  blogCoverImage: "",
  blogViews: 238,
  blogTags: ["Vue 3", "接口联调", "工程化"],
  blogContent: `
    <p>一个前端项目真正开始稳定，不是页面第一次跑通的时候，而是接口字段、分页规则和错误状态都被明确下来之后。</p>
    <h2>先固定数据边界</h2>
    <p>页面的视觉可以持续调整，但接口返回的结构必须尽早稳定。否则每个组件都会各自猜测字段，最后很难维护。</p>
    <pre><code>GET /api/public/blogs/page/1
{
  "data": {
    "list": [],
    "totalCount": 0,
    "pageSize": 8,
    "currPage": 1
  }
}</code></pre>
    <h2>让空状态也像产品</h2>
    <p>真实项目不可能永远有数据。加载中、空列表、请求失败和 404 都应该被视为正常界面，而不是临时补丁。</p>
    <blockquote>先让正确的内容自然呈现，再讨论动画和装饰。</blockquote>
    <h3>统一请求入口</h3>
    <p>把路径拼接、参数规范化和响应错误处理放到 API 层，页面只关心业务数据。</p>
    <h2>最后再处理细节</h2>
    <p>移动端折叠、深色模式、焦点样式和减少动画偏好，都是同一个界面系统的一部分。</p>
  `,
  enableComment: 0,
  createTime: "2026-11-04 10:20:00",
};

function pageData(list) {
  return {
    list,
    totalCount: 18,
    pageSize: 8,
    currPage: 1,
    totalPage: 3,
  };
}

function send(response, data, status = 200) {
  response.writeHead(status, {
    "Content-Type": "application/json; charset=utf-8",
    "Access-Control-Allow-Origin": "http://localhost:5173",
    "Access-Control-Allow-Credentials": "true",
  });
  response.end(
    JSON.stringify({ resultCode: status, message: "SUCCESS", data }),
  );
}

const server = http.createServer((request, response) => {
  const url = new URL(request.url, "http://localhost:18080");
  const path = decodeURIComponent(url.pathname);

  if (
    path === "/api/public/blogs" ||
    path.startsWith("/api/public/blogs/page/")
  ) {
    send(response, pageData(articles));
    return;
  }

  if (path === "/api/public/categories") {
    send(response, categories);
    return;
  }

  if (path === "/api/public/tags") {
    send(response, tags);
    return;
  }

  if (path === "/api/public/links") {
    send(response, links);
    return;
  }

  if (path === "/api/public/blogs/1") {
    send(response, detail);
    return;
  }

  if (path.startsWith("/api/public/category/")) {
    send(response, pageData([articles[0], articles[4]]));
    return;
  }

  if (path.startsWith("/api/public/tag/")) {
    send(response, pageData([articles[0], articles[2], articles[6]]));
    return;
  }

  if (path.startsWith("/api/public/search/")) {
    send(response, pageData([articles[0], articles[1]]));
    return;
  }

  send(response, null, 404);
});

server.listen(18080, "127.0.0.1", () => {
  console.log("Mock API listening on http://127.0.0.1:18080");
});
