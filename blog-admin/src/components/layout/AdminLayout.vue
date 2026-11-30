<script setup>
import { watch } from "vue";
import { useRoute } from "vue-router";
import AdminSidebar from "./AdminSidebar.vue";
import AdminTopbar from "./AdminTopbar.vue";
import { useLayoutStore } from "@/stores/layout";

const route = useRoute();
const layoutStore = useLayoutStore();

watch(
  () => route.fullPath,
  () => {
    layoutStore.mobileOpen = false;
  },
);
</script>

<template>
  <div
    class="admin-shell"
    :class="{
      'is-collapsed': layoutStore.collapsed,
      'is-mobile-open': layoutStore.mobileOpen,
    }"
  >
    <AdminSidebar />
    <div class="admin-shell__workspace">
      <AdminTopbar />
      <main class="admin-main">
        <RouterView v-slot="{ Component, route: currentRoute }">
          <Transition name="admin-page" mode="out-in">
            <component :is="Component" :key="currentRoute.fullPath" />
          </Transition>
        </RouterView>
      </main>
    </div>
    <div
      v-if="layoutStore.mobileOpen"
      class="admin-mask"
      @click="layoutStore.mobileOpen = false"
    ></div>
  </div>
</template>

<style scoped>
.admin-shell {
  display: grid;
  min-height: 100vh;
  grid-template-columns: 228px minmax(0, 1fr);
  transition: grid-template-columns 0.2s ease;
}

.admin-shell.is-collapsed {
  grid-template-columns: 76px minmax(0, 1fr);
}

.admin-shell__workspace {
  min-width: 0;
}

.admin-main {
  padding: 1rem;
}

.admin-mask {
  display: none;
}

.admin-page-enter-active,
.admin-page-leave-active {
  transition:
    opacity 0.16s ease,
    transform 0.16s ease;
}

.admin-page-enter-from,
.admin-page-leave-to {
  opacity: 0;
  transform: translateY(5px);
}

@media (max-width: 900px) {
  .admin-shell,
  .admin-shell.is-collapsed {
    display: block;
  }

  .admin-shell :deep(.admin-sidebar) {
    position: fixed;
    z-index: 120;
    top: 0;
    bottom: 0;
    left: 0;
    width: 228px;
    transform: translateX(-100%);
    transition: transform 0.2s ease;
  }

  .admin-shell:has(.admin-sidebar) :deep(.admin-sidebar) {
    transform: translateX(-100%);
  }

  .admin-shell.is-mobile-open :deep(.admin-sidebar) {
    transform: translateX(0);
  }

  .admin-mask {
    position: fixed;
    z-index: 110;
    inset: 0;
    display: block;
    background: rgb(8 18 25 / 42%);
  }
}
</style>
