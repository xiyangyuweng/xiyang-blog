<script setup>
import { Inbox } from "@lucide/vue";

defineProps({
  title: {
    type: String,
    default: "暂无数据",
  },
  description: {
    type: String,
    default: "",
  },
});
</script>

<template>
  <div class="admin-empty">
    <Inbox :size="28" />
    <strong>{{ title }}</strong>
    <p v-if="description">{{ description }}</p>
  </div>
</template>

<style scoped>
.admin-empty {
  display: grid;
  min-height: 220px;
  place-items: center;
  align-content: center;
  gap: 0.55rem;
  color: var(--meta);
  text-align: center;
}

.admin-empty strong {
  color: var(--title);
  font-size: 0.9rem;
}

.admin-empty p {
  max-width: 360px;
  font-size: 0.76rem;
  line-height: 1.65;
}
</style>
