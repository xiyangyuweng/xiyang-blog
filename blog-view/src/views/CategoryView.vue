<script setup>
import { onMounted, ref } from "vue";
import { ArrowUpRight, FolderOpen } from "@lucide/vue";
import { getCategories } from "@/api/blog";
import PageBanner from "@/components/ui/PageBanner.vue";
import EmptyState from "@/components/ui/EmptyState.vue";

const categories = ref([]);
const loading = ref(true);

onMounted(async () => {
  try {
    const response = await getCategories();
    categories.value = response.data ?? [];
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <div>
    <PageBanner
      eyebrow="Collections"
      title="分类"
      description="按照主题整理文章，找到你更关心的那一部分。"
    />

    <section class="page-section">
      <div class="page-shell">
        <div v-if="loading" class="category-grid">
          <el-skeleton
            v-for="index in 6"
            :key="index"
            class="content-card category-skeleton"
            animated
          />
        </div>

        <div v-else-if="categories.length" class="category-grid">
          <RouterLink
            v-for="category in categories"
            :key="category.categoryId"
            :to="{
              path: '/article-list',
              query: {
                type: 'category',
                value: category.categoryName,
                page: 1,
              },
            }"
            class="content-card category-card"
          >
            <div class="category-card__icon">
              <img
                v-if="category.categoryIcon"
                :src="category.categoryIcon"
                alt=""
              />
              <FolderOpen v-else :size="25" />
            </div>
            <div>
              <h2>{{ category.categoryName }}</h2>
              <p>查看这个分类下的全部文章</p>
            </div>
            <ArrowUpRight :size="19" class="category-card__arrow" />
          </RouterLink>
        </div>

        <div v-else class="content-card">
          <EmptyState
            title="还没有分类"
            description="后台添加分类后，它们会出现在这里。"
          />
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.category-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.9rem;
}

.category-skeleton {
  height: 116px;
}

.category-card {
  display: flex;
  min-height: 116px;
  align-items: center;
  gap: 1rem;
  padding: 1.15rem;
  transition:
    border-color 0.2s ease,
    transform 0.2s ease,
    box-shadow 0.2s ease;
}

.category-card:hover {
  border-color: rgb(73 177 245 / 48%);
  box-shadow: var(--card-shadow-hover);
  transform: translateY(-3px);
}

.category-card__icon {
  display: grid;
  width: 54px;
  height: 54px;
  flex-shrink: 0;
  place-items: center;
  overflow: hidden;
  border-radius: 9px;
  background: var(--surface-soft);
  color: var(--primary);
}

.category-card__icon img {
  width: 32px;
  height: 32px;
  object-fit: contain;
}

.category-card h2 {
  color: var(--title);
  font-size: 1.1rem;
  font-weight: 650;
}

.category-card p {
  margin-top: 0.4rem;
  color: var(--meta);
  font-size: 0.78rem;
}

.category-card__arrow {
  margin-left: auto;
  color: var(--meta);
  opacity: 0;
  transform: translate(-4px, 4px);
  transition:
    opacity 0.2s ease,
    transform 0.2s ease,
    color 0.2s ease;
}

.category-card:hover .category-card__arrow {
  color: var(--primary);
  opacity: 1;
  transform: translate(0, 0);
}

@media (max-width: 680px) {
  .category-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
