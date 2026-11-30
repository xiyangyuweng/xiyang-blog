<script setup>
import { computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  ExternalLink,
  LogOut,
  Menu,
  Moon,
  Sun,
  UserRound,
} from "@lucide/vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { useAuthStore } from "@/stores/auth";
import { useLayoutStore } from "@/stores/layout";

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();
const layoutStore = useLayoutStore();
const title = computed(() => route.meta.title || "管理后台");
const publicSiteUrl =
  import.meta.env.VITE_PUBLIC_SITE_URL || "http://localhost:5173";

async function handleCommand(command) {
  if (command === "account") {
    router.push("/account");
    return;
  }

  if (command === "logout") {
    await ElMessageBox.confirm("确认退出当前账号？", "退出登录", {
      confirmButtonText: "退出",
      cancelButtonText: "取消",
      type: "warning",
    });
    await authStore.logout();
    ElMessage.success("已退出");
    router.replace("/login");
  }
}
</script>

<template>
  <header class="admin-topbar">
    <div class="admin-topbar__left">
      <button
        class="admin-topbar__icon mobile-menu"
        type="button"
        aria-label="打开菜单"
        @click="layoutStore.mobileOpen = true"
      >
        <Menu :size="20" />
      </button>
      <div>
        <h1>{{ title }}</h1>
        <p>博客管理后台</p>
      </div>
    </div>

    <div class="admin-topbar__right">
      <a
        class="admin-topbar__public"
        :href="publicSiteUrl"
        target="_blank"
        rel="noopener noreferrer"
      >
        查看站点
        <ExternalLink :size="14" />
      </a>
      <button
        class="admin-topbar__icon"
        type="button"
        :title="layoutStore.themeLabel"
        :aria-label="layoutStore.themeLabel"
        @click="layoutStore.toggleTheme"
      >
        <Sun v-if="layoutStore.dark" :size="18" />
        <Moon v-else :size="18" />
      </button>
      <el-dropdown trigger="click" @command="handleCommand">
        <button class="admin-user" type="button">
          <span>{{ authStore.profile?.nickName?.slice(0, 1) || "管" }}</span>
          <b>{{ authStore.profile?.nickName || "管理员" }}</b>
        </button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="account">
              <UserRound :size="15" />
              账号设置
            </el-dropdown-item>
            <el-dropdown-item command="logout" divided>
              <LogOut :size="15" />
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<style scoped>
.admin-topbar {
  position: sticky;
  z-index: 80;
  top: 0;
  display: flex;
  min-height: 68px;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  padding: 0 1rem;
  border-bottom: 1px solid var(--line);
  background: color-mix(in srgb, var(--surface) 92%, transparent);
  backdrop-filter: blur(14px);
}

.admin-topbar__left,
.admin-topbar__right {
  display: flex;
  align-items: center;
  gap: 0.65rem;
}

.admin-topbar__left h1 {
  color: var(--title);
  font-size: 1rem;
  font-weight: 650;
}

.admin-topbar__left p {
  margin-top: 0.12rem;
  color: var(--meta);
  font-size: 0.68rem;
}

.admin-topbar__icon {
  display: grid;
  width: 34px;
  height: 34px;
  flex-shrink: 0;
  place-items: center;
  border: 1px solid var(--line);
  border-radius: 7px;
  background: var(--surface);
  color: var(--text);
  cursor: pointer;
}

.admin-topbar__icon:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.mobile-menu {
  display: none;
}

.admin-topbar__public {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  color: var(--meta);
  font-size: 0.76rem;
}

.admin-topbar__public:hover {
  color: var(--primary);
}

.admin-user {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  border: 0;
  background: transparent;
  color: var(--title);
  cursor: pointer;
}

.admin-user > span {
  display: grid;
  width: 30px;
  height: 30px;
  place-items: center;
  border-radius: 50%;
  background: var(--primary);
  color: #fff;
  font-size: 0.75rem;
}

.admin-user b {
  max-width: 110px;
  overflow: hidden;
  font-size: 0.78rem;
  text-overflow: ellipsis;
  white-space: nowrap;
}

:deep(.el-dropdown-menu__item) {
  gap: 0.45rem;
}

@media (max-width: 900px) {
  .mobile-menu {
    display: grid;
  }
}

@media (max-width: 600px) {
  .admin-topbar {
    padding: 0 0.75rem;
  }

  .admin-topbar__public,
  .admin-topbar__left p,
  .admin-user b {
    display: none;
  }
}
</style>
