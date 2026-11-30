import { createRouter, createWebHistory } from "vue-router";
import AppLayout from "@/components/layout/AppLayout.vue";
import { siteConfig } from "@/config/site";

const routes = [
  {
    path: "/",
    component: AppLayout,
    redirect: "/home",
    children: [
      {
        path: "home",
        name: "Home",
        component: () => import("@/views/HomeView.vue"),
        meta: { title: "首页" },
      },
      {
        path: "category",
        name: "Category",
        component: () => import("@/views/CategoryView.vue"),
        meta: { title: "分类" },
      },
      {
        path: "tag",
        name: "Tag",
        component: () => import("@/views/TagView.vue"),
        meta: { title: "标签" },
      },
      {
        path: "article-list",
        name: "ArticleList",
        component: () => import("@/views/ArticleListView.vue"),
        meta: { title: "文章列表" },
      },
      {
        path: "article/:id",
        name: "Article",
        component: () => import("@/views/ArticleView.vue"),
        meta: { title: "文章详情" },
      },
      {
        path: "links",
        name: "Links",
        component: () => import("@/views/LinksView.vue"),
        meta: { title: "友链" },
      },
      {
        path: ":pathMatch(.*)*",
        name: "NotFound",
        component: () => import("@/views/NotFoundView.vue"),
        meta: { title: "页面不存在" },
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition;
    }

    if (to.name === "Home") {
      return { top: 0 };
    }

    return { top: 0, behavior: "smooth" };
  },
});

router.afterEach((to) => {
  document.title = to.meta.title
    ? `${to.meta.title} | ${siteConfig.name}`
    : siteConfig.name;
});

export default router;
