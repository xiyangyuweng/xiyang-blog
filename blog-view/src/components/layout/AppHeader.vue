<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  Menu,
  Moon,
  Search,
  Sun,
  X,
} from "@lucide/vue";
import { useSiteStore } from "@/stores/site";

const route = useRoute();
const router = useRouter();
const siteStore = useSiteStore();
const searchValue = ref("");
const mobileOpen = ref(false);
const scrolled = ref(false);
const hidden = ref(false);
let previousScroll = 0;

const isHome = computed(() => route.name === "Home");
const shellClass = computed(() => ({
  "is-solid": scrolled.value || !isHome.value,
  "is-hidden": hidden.value,
  "is-mobile-open": mobileOpen.value,
}));

const navItems = [
  { label: "首页", to: "/home" },
  { label: "分类", to: "/category" },
  { label: "标签", to: "/tag" },
  { label: "友链", to: "/links" },
];

function submitSearch() {
  const value = searchValue.value.trim();

  if (!value) {
    return;
  }

  mobileOpen.value = false;
  router.push({
    path: "/article-list",
    query: { type: "search", value, page: 1 },
  });
}

function onScroll() {
  const nextScroll = window.scrollY;
  scrolled.value = nextScroll > 42;
  hidden.value = nextScroll > 180 && nextScroll > previousScroll;
  previousScroll = nextScroll;
}

watch(
  () => route.fullPath,
  () => {
    mobileOpen.value = false;
  },
);

onMounted(() => {
  onScroll();
  window.addEventListener("scroll", onScroll, { passive: true });
});

onBeforeUnmount(() => {
  window.removeEventListener("scroll", onScroll);
});
</script>

<template>
  <header class="site-header" :class="shellClass">
    <div class="site-header__inner">
      <nav class="desktop-nav" aria-label="主导航">
        <RouterLink
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          class="desktop-nav__link"
        >
          {{ item.label }}
        </RouterLink>
      </nav>

      <div class="desktop-actions">
        <form class="header-search" @submit.prevent="submitSearch">
          <Search :size="16" />
          <input
            v-model="searchValue"
            type="search"
            placeholder="搜索文章"
            aria-label="搜索文章"
          />
        </form>

        <button
          class="icon-button"
          type="button"
          :title="siteStore.themeLabel"
          :aria-label="siteStore.themeLabel"
          @click="siteStore.toggleTheme"
        >
          <Sun v-if="siteStore.darkMode" :size="19" />
          <Moon v-else :size="19" />
        </button>
      </div>

      <div class="mobile-actions">
        <button
          class="icon-button"
          type="button"
          :title="siteStore.themeLabel"
          :aria-label="siteStore.themeLabel"
          @click="siteStore.toggleTheme"
        >
          <Sun v-if="siteStore.darkMode" :size="18" />
          <Moon v-else :size="18" />
        </button>
        <button
          class="icon-button"
          type="button"
          :aria-label="mobileOpen ? '关闭菜单' : '打开菜单'"
          :title="mobileOpen ? '关闭菜单' : '打开菜单'"
          @click="mobileOpen = !mobileOpen"
        >
          <X v-if="mobileOpen" :size="21" />
          <Menu v-else :size="21" />
        </button>
      </div>
    </div>

    <Transition name="mobile">
      <div v-if="mobileOpen" class="mobile-panel">
        <form class="mobile-search" @submit.prevent="submitSearch">
          <Search :size="18" />
          <input
            v-model="searchValue"
            type="search"
            placeholder="搜索文章"
            aria-label="搜索文章"
          />
        </form>
        <nav class="mobile-nav" aria-label="移动端导航">
          <RouterLink
            v-for="item in navItems"
            :key="item.to"
            :to="item.to"
            class="mobile-nav__link"
          >
            {{ item.label }}
          </RouterLink>
        </nav>
      </div>
    </Transition>
  </header>

  <div
    v-if="mobileOpen"
    class="mobile-mask"
    @click="mobileOpen = false"
  ></div>
</template>

<style scoped>
.site-header {
  position: fixed;
  z-index: 100;
  top: 0;
  left: 0;
  width: 100%;
  border-bottom: 1px solid transparent;
  color: #fff;
  transition:
    transform 0.25s ease,
    background-color 0.25s ease,
    border-color 0.25s ease,
    color 0.25s ease;
}

.site-header.is-solid {
  border-color: var(--line);
  background: var(--header-solid);
  color: var(--title);
  backdrop-filter: blur(16px);
}

.site-header.is-hidden {
  transform: translateY(-105%);
}

.site-header.is-mobile-open {
  color: var(--title);
  background: var(--header-solid);
  border-color: var(--line);
  transform: translateY(0);
}

.site-header__inner {
  display: flex;
  width: min(1080px, calc(100% - 40px));
  height: 68px;
  margin: 0 auto;
  align-items: center;
  justify-content: space-between;
  gap: 1.5rem;
}

.desktop-nav {
  display: flex;
  align-items: center;
  gap: 1.8rem;
}

.desktop-nav__link {
  position: relative;
  color: inherit;
  font-size: 0.9rem;
  font-weight: 550;
  opacity: 0.84;
}

.desktop-nav__link::after {
  position: absolute;
  right: 0;
  bottom: -0.55rem;
  left: 0;
  height: 2px;
  background: var(--primary);
  content: "";
  opacity: 0;
  transform: scaleX(0.4);
  transition:
    opacity 0.2s ease,
    transform 0.2s ease;
}

.desktop-nav__link:hover,
.desktop-nav__link.router-link-active {
  color: var(--primary);
  opacity: 1;
}

.desktop-nav__link.router-link-active::after {
  opacity: 1;
  transform: scaleX(1);
}

.desktop-actions {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  gap: 0.65rem;
}

.header-search {
  display: flex;
  width: 180px;
  height: 34px;
  align-items: center;
  gap: 0.5rem;
  padding: 0 0.75rem;
  border: 1px solid rgb(255 255 255 / 28%);
  border-radius: 8px;
  background: rgb(255 255 255 / 12%);
  transition:
    border-color 0.2s ease,
    background-color 0.2s ease;
}

.is-solid .header-search {
  border-color: var(--line);
  background: var(--input-bg);
}

.header-search:focus-within {
  border-color: var(--primary);
}

.header-search input {
  width: 100%;
  min-width: 0;
  border: 0;
  outline: 0;
  background: transparent;
  color: inherit;
  font-size: 0.82rem;
}

.header-search input::placeholder {
  color: currentColor;
  opacity: 0.58;
}

.icon-button {
  display: grid;
  width: 34px;
  height: 34px;
  flex-shrink: 0;
  place-items: center;
  border: 1px solid rgb(255 255 255 / 26%);
  border-radius: 8px;
  background: rgb(255 255 255 / 10%);
  color: inherit;
  cursor: pointer;
  transition:
    color 0.2s ease,
    border-color 0.2s ease,
    background-color 0.2s ease;
}

.is-solid .icon-button,
.is-mobile-open .icon-button {
  border-color: var(--line);
  background: var(--input-bg);
}

.icon-button:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.mobile-actions {
  display: none;
  align-items: center;
  gap: 0.55rem;
}

.mobile-panel {
  display: none;
}

.mobile-mask {
  position: fixed;
  z-index: 90;
  inset: 68px 0 0;
  background: rgb(10 18 26 / 36%);
  backdrop-filter: blur(2px);
}

@media (max-width: 900px) {
  .site-header__inner {
    justify-content: flex-end;
  }

  .desktop-nav,
  .desktop-actions {
    display: none;
  }

  .mobile-actions {
    display: flex;
  }

  .mobile-panel {
    display: block;
    width: min(100% - 32px, 680px);
    margin: 0 auto;
    padding: 0.8rem 0 1.4rem;
  }

  .mobile-search {
    display: flex;
    height: 42px;
    align-items: center;
    gap: 0.55rem;
    padding: 0 0.8rem;
    border: 1px solid var(--line);
    border-radius: 9px;
    background: var(--input-bg);
  }

  .mobile-search input {
    width: 100%;
    border: 0;
    outline: 0;
    background: transparent;
    color: var(--title);
    font-size: 0.9rem;
  }

  .mobile-search input::placeholder {
    color: var(--meta);
    opacity: 1;
  }

  .mobile-nav {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 0.55rem;
    margin-top: 0.8rem;
  }

  .mobile-nav__link {
    display: grid;
    min-height: 42px;
    place-items: center;
    border-radius: 8px;
    background: var(--surface-soft);
    color: var(--title);
    font-size: 0.9rem;
    font-weight: 600;
  }

  .mobile-nav__link.router-link-active {
    background: var(--primary);
    color: #fff;
  }

  .mobile-enter-active,
  .mobile-leave-active {
    transition:
      opacity 0.2s ease,
      transform 0.2s ease;
  }

  .mobile-enter-from,
  .mobile-leave-to {
    opacity: 0;
    transform: translateY(-8px);
  }
}

@media (max-width: 520px) {
  .site-header__inner {
    width: calc(100% - 28px);
    height: 62px;
    justify-content: flex-end;
  }

  .mobile-mask {
    inset-block-start: 62px;
  }

  .mobile-nav {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
