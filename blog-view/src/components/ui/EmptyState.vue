<script setup>
import { FileQuestion } from "@lucide/vue";

defineProps({
  title: {
    type: String,
    default: "这里还没有内容",
  },
  description: {
    type: String,
    default: "换个分类或关键词再试试。",
  },
});
</script>

<template>
  <div class="empty-state">
    <FileQuestion :size="34" />
    <strong>{{ title }}</strong>
    <p>{{ description }}</p>
  </div>
</template>

<style scoped>
.empty-state {
  display: grid;
  min-height: 260px;
  place-items: center;
  align-content: center;
  gap: 0.7rem;
  padding: 2rem;
  color: var(--meta);
  text-align: center;
}

.empty-state strong {
  color: var(--title);
  font-size: 1rem;
}

.empty-state p {
  max-width: 320px;
  font-size: 0.85rem;
  line-height: 1.7;
}
</style>
