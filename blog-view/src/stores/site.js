import { defineStore } from "pinia";
import { computed, ref } from "vue";
import { siteConfig } from "@/config/site";

const STORAGE_KEY = "blog-view-theme";

function getInitialDarkMode() {
  const stored = window.localStorage.getItem(STORAGE_KEY);

  if (stored === "dark") {
    return true;
  }

  if (stored === "light") {
    return false;
  }

  return window.matchMedia("(prefers-color-scheme: dark)").matches;
}

export const useSiteStore = defineStore("site", () => {
  const darkMode = ref(getInitialDarkMode());
  const site = ref(siteConfig);
  const themeLabel = computed(() => (darkMode.value ? "浅色模式" : "深色模式"));

  function applyTheme() {
    document.documentElement.classList.toggle("dark", darkMode.value);
    window.localStorage.setItem(
      STORAGE_KEY,
      darkMode.value ? "dark" : "light",
    );
  }

  function toggleTheme() {
    darkMode.value = !darkMode.value;
    applyTheme();
  }

  applyTheme();

  return {
    darkMode,
    site,
    themeLabel,
    toggleTheme,
  };
});
