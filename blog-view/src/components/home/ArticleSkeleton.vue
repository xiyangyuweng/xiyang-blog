<template>
  <div class="skeleton-card" aria-hidden="true">
    <div class="skeleton-card__cover"></div>
    <div class="skeleton-card__body">
      <span class="skeleton-card__line skeleton-card__line--short"></span>
      <span class="skeleton-card__line skeleton-card__line--title"></span>
      <span class="skeleton-card__line"></span>
      <span class="skeleton-card__line skeleton-card__line--short"></span>
    </div>
  </div>
</template>

<style scoped>
.skeleton-card {
  display: flex;
  min-height: 16rem;
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: var(--card-bg);
}

.skeleton-card__cover,
.skeleton-card__line {
  background: var(--surface-soft);
  animation: skeleton-pulse 1.5s ease-in-out infinite;
}

.skeleton-card__cover {
  width: 40%;
}

.skeleton-card__body {
  display: flex;
  width: 60%;
  flex-direction: column;
  justify-content: center;
  gap: 1rem;
  padding: 2rem;
}

.skeleton-card__line {
  display: block;
  width: 100%;
  height: 12px;
  border-radius: 4px;
}

.skeleton-card__line--short {
  width: 34%;
}

.skeleton-card__line--title {
  width: 78%;
  height: 24px;
}

@keyframes skeleton-pulse {
  0%,
  100% {
    opacity: 0.48;
  }

  50% {
    opacity: 0.92;
  }
}

@media (max-width: 767px) {
  .skeleton-card {
    min-height: 28rem;
    flex-direction: column;
  }

  .skeleton-card__cover,
  .skeleton-card__body {
    width: 100%;
  }

  .skeleton-card__cover {
    height: 12rem;
  }
}
</style>
