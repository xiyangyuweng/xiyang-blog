import { createRouter, createWebHistory } from "vue-router";
import AdminLayout from "@/components/layout/AdminLayout.vue";
import { useAuthStore } from "@/stores/auth";

const routes = [
  {
    path: "/",
    component: AdminLayout,
    redirect: "/dashboard",
    meta: { requiresAuth: true },
    children: [
      {
        path: "dashboard",
        name: "Dashboard",
        component: () => import("@/views/DashboardView.vue"),
        meta: { title: "概览", requiresAuth: true },
      },
      {
        path: "articles",
        name: "Articles",
        component: () => import("@/views/articles/ArticleListView.vue"),
        meta: { title: "文章管理", requiresAuth: true },
      },
      {
        path: "articles/new",
        name: "ArticleCreate",
        component: () => import("@/views/articles/ArticleEditorView.vue"),
        meta: { title: "新建文章", requiresAuth: true },
      },
      {
        path: "articles/:id/edit",
        name: "ArticleEdit",
        component: () => import("@/views/articles/ArticleEditorView.vue"),
        meta: { title: "编辑文章", requiresAuth: true },
      },
      {
        path: "categories",
        name: "Categories",
        component: () => import("@/views/CategoriesView.vue"),
        meta: { title: "分类管理", requiresAuth: true },
      },
      {
        path: "tags",
        name: "Tags",
        component: () => import("@/views/TagsView.vue"),
        meta: { title: "标签管理", requiresAuth: true },
      },
      {
        path: "comments",
        name: "Comments",
        component: () => import("@/views/CommentsView.vue"),
        meta: { title: "评论管理", requiresAuth: true },
      },
      {
        path: "links",
        name: "Links",
        component: () => import("@/views/LinksView.vue"),
        meta: { title: "友链管理", requiresAuth: true },
      },
      {
        path: "settings",
        name: "Settings",
        component: () => import("@/views/SettingsView.vue"),
        meta: { title: "站点设置", requiresAuth: true },
      },
      {
        path: "account",
        name: "Account",
        component: () => import("@/views/AccountView.vue"),
        meta: { title: "账号设置", requiresAuth: true },
      },
    ],
  },
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/LoginView.vue"),
    meta: { title: "登录" },
  },
  {
    path: "/:pathMatch(.*)*",
    name: "NotFound",
    component: () => import("@/views/NotFoundView.vue"),
    meta: { title: "页面不存在" },
  },
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior() {
    return { top: 0 };
  },
});

router.beforeEach(async (to) => {
  const authStore = useAuthStore();

  if (!authStore.initialized) {
    await authStore.fetchProfile();
  }

  if (to.name === "Login" && authStore.isAuthenticated) {
    return { name: "Dashboard" };
  }

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    return {
      name: "Login",
      query: { redirect: to.fullPath },
    };
  }

  return true;
});

router.afterEach((to) => {
  document.title = to.meta.title
    ? `${to.meta.title} | xiyang的博客`
    : "xiyang的博客";
});

export default router;
