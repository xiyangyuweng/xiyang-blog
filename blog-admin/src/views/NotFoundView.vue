<script setup>
import { ArrowLeft } from "@lucide/vue";
</script>

<template>
  <div class="not-found">
    <strong>404</strong>
    <p>页面不存在。</p>
    <RouterLink to="/dashboard">
      <ArrowLeft :size="16" />
      返回管理后台
    </RouterLink>
  </div>
</template>

<style scoped>
.not-found {
  display: grid;
  min-height: 100vh;
  place-items: center;
  align-content: center;
  gap: 0.7rem;
  background: var(--workspace);
}

.not-found strong {
  color: var(--title);
  font-size: 4rem;
  letter-spacing: -0.06em;
}

.not-found p {
  color: var(--meta);
}

.not-found a {
  display: inline-flex;
  margin-top: 0.5rem;
  align-items: center;
  gap: 0.4rem;
  color: var(--primary);
}
</style>
