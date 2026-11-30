import { computed, ref } from "vue";
import { defineStore } from "pinia";

const THEME_KEY = "blog-admin-theme";

function initialDark() {
  const stored = localStorage.getItem(THEME_KEY);

  if (stored === "dark") {
    return true;
  }

  if (stored === "light") {
    return false;
  }

  return window.matchMedia("(prefers-color-scheme: dark)").matches;
}

export const useLayoutStore = defineStore("layout", () => {
  const collapsed = ref(false);
  const mobileOpen = ref(false);
  const dark = ref(initialDark());
  const themeLabel = computed(() => (dark.value ? "浅色模式" : "深色模式"));

  function applyTheme() {
    document.documentElement.classList.toggle("dark", dark.value);
    localStorage.setItem(THEME_KEY, dark.value ? "dark" : "light");
  }

  function toggleTheme() {
    dark.value = !dark.value;
    applyTheme();
  }

  function toggleSidebar() {
    collapsed.value = !collapsed.value;
  }

  applyTheme();

  return {
    collapsed,
    mobileOpen,
    dark,
    themeLabel,
    toggleTheme,
    toggleSidebar,
  };
});
