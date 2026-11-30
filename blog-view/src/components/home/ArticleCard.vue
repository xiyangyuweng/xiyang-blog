<script setup>
import { computed } from "vue";
import { CalendarDays, FolderOpen } from "@lucide/vue";

const props = defineProps({
  article: {
    type: Object,
    required: true,
  },
  reverse: {
    type: Boolean,
    default: false,
  },
});

const cover = computed(() => props.article.blogCoverImage || "");
const categoryIcon = computed(
  () => props.article.blogCategoryIcon || "",
);
</script>

<template>
  <RouterLink
    :to="`/article/${article.blogId}`"
    class="article-card group"
    :class="{ 'article-card--reverse': reverse }"
  >
    <div class="article-card__cover">
      <img v-if="cover" :src="cover" :alt="article.blogTitle" />
      <div v-else class="article-card__cover-fallback">
        <span>{{ article.blogTitle?.slice(0, 1) || "文" }}</span>
      </div>
    </div>

    <div class="article-card__body">
      <div class="article-card__eyebrow">
        <img
          v-if="categoryIcon"
          class="article-card__category-icon"
          :src="categoryIcon"
          alt=""
        />
        <FolderOpen v-else :size="15" />
        <span>{{ article.blogCategoryName || "默认分类" }}</span>
      </div>

      <h2 class="article-card__title">{{ article.blogTitle }}</h2>

      <div class="article-card__meta">
        <span>
          <CalendarDays :size="15" />
          {{ article.createTime || "未标注日期" }}
        </span>
        <span class="article-card__read">阅读全文</span>
      </div>
    </div>
  </RouterLink>
</template>

<style scoped>
.article-card {
  display: flex;
  min-height: 16rem;
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: var(--card-bg);
  box-shadow: var(--card-shadow);
  transition:
    transform 0.25s ease,
    box-shadow 0.25s ease;
}

.article-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--card-shadow-hover);
}

.article-card--reverse {
  flex-direction: row-reverse;
}

.article-card__cover {
  width: 40%;
  min-height: 16rem;
  overflow: hidden;
  background: var(--cover-fallback);
}

.article-card__cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.45s ease;
}

.article-card:hover .article-card__cover img {
  transform: scale(1.055);
}

.article-card__cover-fallback {
  display: grid;
  width: 100%;
  height: 100%;
  place-items: center;
  color: rgb(255 255 255 / 78%);
  font-size: 4.5rem;
  font-weight: 700;
  letter-spacing: 0;
}

.article-card__body {
  display: flex;
  width: 60%;
  flex-direction: column;
  justify-content: space-between;
  padding: 1.5rem 1.8rem;
}

.article-card__eyebrow {
  display: flex;
  align-items: center;
  gap: 0.45rem;
  color: var(--primary);
  font-size: 0.85rem;
  font-weight: 600;
}

.article-card__category-icon {
  width: 17px;
  height: 17px;
  object-fit: contain;
}

.article-card__title {
  margin: 0.8rem 0;
  color: var(--title);
  font-size: clamp(1.35rem, 2vw, 1.65rem);
  font-weight: 650;
  line-height: 1.45;
  transition: color 0.2s ease;
}

.article-card:hover .article-card__title {
  color: var(--primary);
}

.article-card__meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  color: var(--meta);
  font-size: 0.86rem;
}

.article-card__meta span {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
}

.article-card__read {
  color: var(--primary);
  opacity: 0;
  transform: translateX(-8px);
  transition:
    opacity 0.2s ease,
    transform 0.2s ease;
}

.article-card:hover .article-card__read {
  opacity: 1;
  transform: translateX(0);
}

@media (max-width: 767px) {
  .article-card,
  .article-card--reverse {
    min-height: 0;
    flex-direction: column;
  }

  .article-card__cover {
    width: 100%;
    min-height: 12rem;
    height: 12rem;
  }

  .article-card__body {
    width: 100%;
    padding: 1.15rem 1.2rem 1.3rem;
  }

  .article-card__title {
    font-size: 1.2rem;
  }
}
</style>
