<script setup>
import { onMounted, ref } from "vue";
import { Hash } from "@lucide/vue";
import { getTags } from "@/api/blog";
import PageBanner from "@/components/ui/PageBanner.vue";
import EmptyState from "@/components/ui/EmptyState.vue";

const tags = ref([]);
const loading = ref(true);

onMounted(async () => {
  try {
    const response = await getTags();
    tags.value = response.data ?? [];
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <div>
    <PageBanner
      eyebrow="Topics"
      title="标签"
      description="沿着关键词浏览文章，适合从一个问题延伸到整条知识路径。"
    />

    <section class="page-section">
      <div class="page-shell">
        <div v-if="loading" class="tag-grid">
          <el-skeleton
            v-for="index in 10"
            :key="index"
            class="tag-skeleton content-card"
            animated
          />
        </div>

        <div v-else-if="tags.length" class="tag-grid">
          <RouterLink
            v-for="tag in tags"
            :key="tag.tagId"
            :to="{
              path: '/article-list',
              query: { type: 'tag', value: tag.tagName, page: 1 },
            }"
            class="content-card tag-card"
          >
            <Hash :size="17" />
            <span>{{ tag.tagName }}</span>
            <small>{{ tag.tagCount }}</small>
          </RouterLink>
        </div>

        <div v-else class="content-card">
          <EmptyState
            title="还没有标签"
            description="后台给文章添加标签后，它们会汇总到这里。"
          />
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.tag-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 0.8rem;
}

.tag-skeleton {
  height: 74px;
}

.tag-card {
  display: flex;
  min-height: 74px;
  align-items: center;
  gap: 0.55rem;
  padding: 0.9rem 1rem;
  color: var(--font-color);
  transition:
    color 0.2s ease,
    border-color 0.2s ease,
    transform 0.2s ease;
}

.tag-card:hover {
  border-color: rgb(73 177 245 / 48%);
  color: var(--primary);
  transform: translateY(-2px);
}

.tag-card span {
  color: var(--title);
  font-size: 0.92rem;
  font-weight: 600;
}

.tag-card small {
  margin-left: auto;
  color: var(--meta);
  font-size: 0.72rem;
}
</style>
