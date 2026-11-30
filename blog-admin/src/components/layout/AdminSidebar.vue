<script setup>
import {
  BookOpen,
  ChevronLeft,
  ChevronRight,
  CircleUserRound,
  FolderTree,
  Gauge,
  Link2,
  MessageSquareText,
  Settings,
  Tags,
} from "@lucide/vue";
import { useLayoutStore } from "@/stores/layout";

const layoutStore = useLayoutStore();

const navItems = [
  { to: "/dashboard", label: "概览", icon: Gauge },
  { to: "/articles", label: "文章", icon: BookOpen },
  { to: "/categories", label: "分类", icon: FolderTree },
  { to: "/tags", label: "标签", icon: Tags },
  { to: "/comments", label: "评论", icon: MessageSquareText },
  { to: "/links", label: "友链", icon: Link2 },
  { to: "/settings", label: "设置", icon: Settings },
  { to: "/account", label: "账号", icon: CircleUserRound },
];
</script>

<template>
  <aside
    class="admin-sidebar"
    :class="{ 'is-collapsed': layoutStore.collapsed }"
    :style="{ transform: layoutStore.mobileOpen ? 'translateX(0)' : undefined }"
  >
    <nav class="admin-sidebar__nav" aria-label="后台导航">
      <RouterLink
        v-for="item in navItems"
        :key="item.to"
        :to="item.to"
        class="admin-sidebar__link"
      >
        <component :is="item.icon" :size="18" />
        <span v-if="!layoutStore.collapsed">{{ item.label }}</span>
        <span
          v-else
          class="admin-sidebar__tooltip"
          role="tooltip"
        >
          {{ item.label }}
        </span>
      </RouterLink>
    </nav>

    <button
      class="admin-sidebar__collapse"
      type="button"
      :title="layoutStore.collapsed ? '展开侧栏' : '收起侧栏'"
      :aria-label="layoutStore.collapsed ? '展开侧栏' : '收起侧栏'"
      @click="layoutStore.toggleSidebar"
    >
      <ChevronRight v-if="layoutStore.collapsed" :size="18" />
      <ChevronLeft v-else :size="18" />
      <span v-if="!layoutStore.collapsed">收起</span>
    </button>
  </aside>
</template>

<style scoped>
.admin-sidebar {
  position: sticky;
  top: 0;
  display: flex;
  height: 100vh;
  flex-direction: column;
  overflow: visible;
  background: var(--sidebar);
  color: #d8e6ee;
}

.admin-sidebar__nav {
  display: grid;
  gap: 0.32rem;
  padding: 1rem 0.7rem;
}

.admin-sidebar__link {
  position: relative;
  display: flex;
  min-height: 42px;
  align-items: center;
  gap: 0.72rem;
  padding: 0 0.8rem;
  border-radius: 7px;
  color: rgb(216 230 238 / 68%);
  font-size: 0.86rem;
  transition:
    background-color 0.18s ease,
    color 0.18s ease;
}

.admin-sidebar__link:hover {
  background: var(--sidebar-soft);
  color: #fff;
}

.admin-sidebar__link.router-link-active {
  background: var(--primary);
  color: #fff;
}

.is-collapsed .admin-sidebar__link {
  justify-content: center;
  padding: 0;
}

.admin-sidebar__tooltip {
  position: absolute;
  z-index: 20;
  left: 58px;
  display: none;
  padding: 0.35rem 0.55rem;
  border-radius: 5px;
  background: #0e1b23;
  color: #fff;
  font-size: 0.72rem;
  white-space: nowrap;
}

.is-collapsed .admin-sidebar__link:hover .admin-sidebar__tooltip {
  display: block;
}

.admin-sidebar__collapse {
  display: flex;
  min-height: 48px;
  margin-top: auto;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  border: 0;
  border-top: 1px solid rgb(255 255 255 / 8%);
  background: transparent;
  color: rgb(216 230 238 / 58%);
  cursor: pointer;
  font-size: 0.76rem;
}

.admin-sidebar__collapse:hover {
  color: #fff;
}

@media (max-width: 900px) {
  .admin-sidebar {
    position: fixed;
  }
}
</style>
