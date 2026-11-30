<script setup>
defineProps({
  title: {
    type: String,
    required: true,
  },
  description: {
    type: String,
    default: "",
  },
});
</script>

<template>
  <header class="page-heading">
    <div>
      <h2>{{ title }}</h2>
      <p v-if="description">{{ description }}</p>
    </div>
    <div class="page-heading__actions">
      <slot name="actions" />
    </div>
  </header>
</template>

<style scoped>
.page-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 1rem;
}

.page-heading h2 {
  color: var(--title);
  font-size: clamp(1.35rem, 2.4vw, 1.8rem);
  font-weight: 680;
  letter-spacing: -0.02em;
}

.page-heading p {
  margin-top: 0.35rem;
  color: var(--meta);
  font-size: 0.78rem;
}

.page-heading__actions {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  gap: 0.5rem;
}

@media (max-width: 600px) {
  .page-heading {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
