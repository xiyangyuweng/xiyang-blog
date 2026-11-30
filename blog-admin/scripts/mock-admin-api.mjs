import http from "node:http";

let loggedIn = false;
let nextBlogId = 4;
let nextCategoryId = 4;
let nextTagId = 5;
let nextLinkId = 3;

const profile = {
  adminUserId: 1,
  loginUserName: "admin",
  nickName: "管理员",
};

let blogs = [
  {
    blogId: 1,
    blogTitle: "从接口契约开始搭建 Vue 3 前端",
    blogSubUrl: "vue3-api-contract",
    blogCoverImage: "/favicon.svg",
    blogCategoryId: 1,
    blogCategoryName: "前端工程",
    blogTags: "Vue 3,接口联调",
    blogStatus: 1,
    blogViews: 238,
    enableComment: 1,
    createTime: "2026-11-11 10:20:00",
    blogContent: "# 从接口契约开始\n\n先固定数据边界，再开始写页面。",
  },
  {
    blogId: 2,
    blogTitle: "Spring Session 与验证码登录",
    blogSubUrl: "spring-session-login",
    blogCoverImage: "/favicon.svg",
    blogCategoryId: 2,
    blogCategoryName: "后端实践",
    blogTags: "Spring Boot,Session",
    blogStatus: 1,
    blogViews: 156,
    enableComment: 1,
    createTime: "2026-11-09 09:10:00",
    blogContent: "# Spring Session\n\n后台登录需要携带 Cookie。",
  },
  {
    blogId: 3,
    blogTitle: "管理端信息密度设计",
    blogSubUrl: "admin-density",
    blogCoverImage: "/favicon.svg",
    blogCategoryId: 3,
    blogCategoryName: "产品设计",
    blogTags: "设计,后台",
    blogStatus: 0,
    blogViews: 0,
    enableComment: 0,
    createTime: "2026-11-08 15:30:00",
    blogContent: "# 管理端设计\n\n减少装饰，突出操作效率。",
  },
];

let categories = [
  {
    categoryId: 1,
    categoryName: "前端工程",
    categoryIcon: "/favicon.svg",
    categoryRank: 3,
    createTime: "2026-01-01 10:00:00",
  },
  {
    categoryId: 2,
    categoryName: "后端实践",
    categoryIcon: "/favicon.svg",
    categoryRank: 2,
    createTime: "2026-01-01 10:00:00",
  },
  {
    categoryId: 3,
    categoryName: "产品设计",
    categoryIcon: "/favicon.svg",
    categoryRank: 1,
    createTime: "2026-01-01 10:00:00",
  },
];

let tags = [
  { tagId: 1, tagName: "Vue 3", createTime: "2026-01-01" },
  { tagId: 2, tagName: "Spring Boot", createTime: "2026-01-01" },
  { tagId: 3, tagName: "Session", createTime: "2026-01-01" },
  { tagId: 4, tagName: "设计", createTime: "2026-01-01" },
];

let comments = [
  {
    commentId: 1,
    blogId: 1,
    commentator: "Lin",
    email: "lin@example.com",
    commentBody: "文章结构很清楚，期待后续更新。",
    commentCreateTime: "2026-11-11 12:00:00",
    commentStatus: 0,
    replyBody: "",
  },
  {
    commentId: 2,
    blogId: 2,
    commentator: "Chen",
    email: "chen@example.com",
    commentBody: "Session 和 Cookie 这部分解释得比较直观。",
    commentCreateTime: "2026-11-10 18:30:00",
    commentStatus: 1,
    replyBody: "谢谢，后面会补充跨域说明。",
  },
];

let links = [
  {
    linkId: 1,
    linkType: 0,
    linkName: "Vue.js",
    linkUrl: "https://vuejs.org/",
    linkDescription: "渐进式 JavaScript 框架",
    linkRank: 2,
    createTime: "2026-01-01",
  },
  {
    linkId: 2,
    linkType: 1,
    linkName: "Spring",
    linkUrl: "https://spring.io/",
    linkDescription: "Java 应用开发框架",
    linkRank: 1,
    createTime: "2026-01-01",
  },
];

let configs = {
  websiteName: "xiyang的博客",
  websiteDescription: "记录技术、生活与长期主义",
  websiteLogo: "/favicon.svg",
  websiteIcon: "/favicon.svg",
  yourAvatar: "/favicon.svg",
  yourName: "xiyang",
  yourEmail: "",
  footerAbout: "一个安静的角落，用来收藏代码、文字和长期主义。",
  footerICP: "",
  footerCopyRight: "© 2026 xiyang的博客",
  footerPoweredBy: "Vue 3 + Spring Boot",
  footerPoweredByURL: "##",
};

function send(response, data, status = 200) {
  response.writeHead(status, {
    "Content-Type": "application/json; charset=utf-8",
    "Access-Control-Allow-Origin": "http://localhost:5174",
    "Access-Control-Allow-Credentials": "true",
  });
  response.end(
    JSON.stringify({
      resultCode: status,
      message: status === 200 ? "SUCCESS" : "请先登录",
      data,
    }),
  );
}

function page(list, url) {
  const current = Math.max(1, Number(url.searchParams.get("page")) || 1);
  const size = Math.max(1, Number(url.searchParams.get("limit")) || 10);
  const start = (current - 1) * size;

  return {
    list: list.slice(start, start + size),
    totalCount: list.length,
    pageSize: size,
    totalPage: Math.ceil(list.length / size),
    currPage: current,
  };
}

async function readBody(request) {
  const chunks = [];

  for await (const chunk of request) {
    chunks.push(chunk);
  }

  return Buffer.concat(chunks).toString("utf8");
}

function isLoggedIn(request) {
  return loggedIn || request.headers.cookie?.includes("mockAdminSession=1");
}

const server = http.createServer(async (request, response) => {
  const url = new URL(request.url, "http://localhost:18081");
  const path = decodeURIComponent(url.pathname);
  const method = request.method;

  if (
    path === "/common/kaptcha" ||
    path === "/api/common/kaptcha"
  ) {
    response.writeHead(200, {
      "Content-Type": "image/svg+xml",
      "Cache-Control": "no-store",
    });
    response.end(
      '<svg xmlns="http://www.w3.org/2000/svg" width="124" height="40"><rect width="124" height="40" fill="#eef5f9"/><text x="17" y="28" font-size="22" fill="#28627e" font-family="monospace" letter-spacing="4">8A6K</text></svg>',
    );
    return;
  }

  if (path === "/api/admin/login" && method === "POST") {
    loggedIn = true;
    response.setHeader("Set-Cookie", "mockAdminSession=1; Path=/; HttpOnly");
    send(response, profile);
    return;
  }

  if (path === "/api/admin/logout" && method === "POST") {
    loggedIn = false;
    response.setHeader("Set-Cookie", "mockAdminSession=; Max-Age=0; Path=/");
    send(response, true);
    return;
  }

  if (!isLoggedIn(request)) {
    send(response, null, 401);
    return;
  }

  if (path === "/api/admin/profile" && method === "GET") {
    send(response, profile);
    return;
  }

  if (path === "/api/admin/blogs" && method === "GET") {
    const keyword = url.searchParams.get("keyword")?.toLowerCase();
    const status = url.searchParams.get("blogStatus");
    let result = blogs;

    if (keyword) {
      result = result.filter(
        (item) =>
          item.blogTitle.toLowerCase().includes(keyword) ||
          item.blogCategoryName.toLowerCase().includes(keyword),
      );
    }

    if (status !== null && status !== "") {
      result = result.filter(
        (item) => String(item.blogStatus) === String(status),
      );
    }

    send(response, page(result, url));
    return;
  }

  const blogMatch = path.match(/^\/api\/admin\/blogs\/(\d+)$/);
  if (blogMatch && method === "GET") {
    const blog = blogs.find(
      (item) => item.blogId === Number(blogMatch[1]),
    );
    send(response, blog || null, blog ? 200 : 404);
    return;
  }

  if (path === "/api/admin/blogs" && method === "POST") {
    const payload = JSON.parse(await readBody(request));
    const blog = {
      ...payload,
      blogId: nextBlogId++,
      blogViews: 0,
      createTime: new Date().toISOString(),
    };
    blogs.unshift(blog);
    send(response, blog.blogId);
    return;
  }

  if (blogMatch && method === "PUT") {
    const id = Number(blogMatch[1]);
    const payload = JSON.parse(await readBody(request));
    blogs = blogs.map((item) =>
      item.blogId === id ? { ...item, ...payload } : item,
    );
    send(response, true);
    return;
  }

  if (blogMatch && method === "DELETE") {
    const id = Number(blogMatch[1]);
    blogs = blogs.filter((item) => item.blogId !== id);
    send(response, true);
    return;
  }

  if (path === "/api/admin/categories" && method === "GET") {
    send(response, page(categories, url));
    return;
  }

  if (path === "/api/admin/categories" && method === "POST") {
    const payload = JSON.parse(await readBody(request));
    categories.unshift({
      ...payload,
      categoryId: nextCategoryId++,
      createTime: new Date().toISOString(),
    });
    send(response, true);
    return;
  }

  const categoryMatch = path.match(/^\/api\/admin\/categories\/(\d+)$/);
  if (categoryMatch && method === "PUT") {
    const id = Number(categoryMatch[1]);
    const payload = JSON.parse(await readBody(request));
    categories = categories.map((item) =>
      item.categoryId === id ? { ...item, ...payload } : item,
    );
    send(response, true);
    return;
  }

  if (categoryMatch && method === "DELETE") {
    const id = Number(categoryMatch[1]);
    categories = categories.filter((item) => item.categoryId !== id);
    send(response, true);
    return;
  }

  if (path === "/api/admin/tags" && method === "GET") {
    send(response, page(tags, url));
    return;
  }

  if (path === "/api/admin/tags" && method === "POST") {
    const params = new URLSearchParams(await readBody(request));
    tags.unshift({
      tagId: nextTagId++,
      tagName: params.get("tagName") || "",
      createTime: new Date().toISOString(),
    });
    send(response, true);
    return;
  }

  const tagMatch = path.match(/^\/api\/admin\/tags\/(\d+)$/);
  if (tagMatch && method === "DELETE") {
    const id = Number(tagMatch[1]);
    tags = tags.filter((item) => item.tagId !== id);
    send(response, true);
    return;
  }

  if (path === "/api/admin/comments" && method === "GET") {
    const status = url.searchParams.get("commentStatus");
    let result = comments;

    if (status !== null && status !== "") {
      result = result.filter(
        (item) => String(item.commentStatus) === String(status),
      );
    }

    send(response, page(result, url));
    return;
  }

  if (path === "/api/admin/comments/checkDone" && method === "POST") {
    const ids = JSON.parse(await readBody(request));
    comments = comments.map((item) =>
      ids.includes(item.commentId)
        ? { ...item, commentStatus: 1 }
        : item,
    );
    send(response, true);
    return;
  }

  if (path === "/api/admin/comments/reply" && method === "POST") {
    const params = new URLSearchParams(await readBody(request));
    const id = Number(params.get("commentId"));
    comments = comments.map((item) =>
      item.commentId === id
        ? { ...item, replyBody: params.get("replyBody") || "" }
        : item,
    );
    send(response, true);
    return;
  }

  const commentMatch = path.match(/^\/api\/admin\/comments\/(\d+)$/);
  if (commentMatch && method === "DELETE") {
    const id = Number(commentMatch[1]);
    comments = comments.filter((item) => item.commentId !== id);
    send(response, true);
    return;
  }

  if (path === "/api/admin/links" && method === "GET") {
    send(response, page(links, url));
    return;
  }

  if (path === "/api/admin/links" && method === "POST") {
    const payload = JSON.parse(await readBody(request));
    links.unshift({
      ...payload,
      linkId: nextLinkId++,
      createTime: new Date().toISOString(),
    });
    send(response, true);
    return;
  }

  const linkMatch = path.match(/^\/api\/admin\/links\/(\d+)$/);
  if (linkMatch && method === "PUT") {
    const id = Number(linkMatch[1]);
    const payload = JSON.parse(await readBody(request));
    links = links.map((item) =>
      item.linkId === id ? { ...item, ...payload } : item,
    );
    send(response, true);
    return;
  }

  if (linkMatch && method === "DELETE") {
    const id = Number(linkMatch[1]);
    links = links.filter((item) => item.linkId !== id);
    send(response, true);
    return;
  }

  if (path === "/api/admin/configurations" && method === "GET") {
    send(response, configs);
    return;
  }

  if (
    path.startsWith("/api/admin/configurations/") &&
    method === "POST"
  ) {
    const params = new URLSearchParams(await readBody(request));
    params.forEach((value, key) => {
      configs[key] = value;
    });
    send(response, true);
    return;
  }

  if (path === "/api/admin/upload/file" && method === "POST") {
    await readBody(request);
    send(response, "/favicon.svg");
    return;
  }

  send(response, null, 404);
});

server.listen(18081, "127.0.0.1", () => {
  console.log("Mock admin API listening on http://127.0.0.1:18081");
});
