<script setup>
import { computed, ref, watch } from "vue";
import { Search } from "@lucide/vue";
import { useRoute, useRouter } from "vue-router";
import { getArticleList } from "@/api/blog";
import ArticleFeed from "@/components/home/ArticleFeed.vue";
import EmptyState from "@/components/ui/EmptyState.vue";
import PageBanner from "@/components/ui/PageBanner.vue";
import { normalizeArticleListQuery } from "@/utils/query";

const route = useRoute();
const router = useRouter();
const articles = ref([]);
const total = ref(0);
const pageSize = ref(9);
const loading = ref(false);
const searchDraft = ref("");

const queryState = computed(() =>
  normalizeArticleListQuery(route.query),
);

const banner = computed(() => {
  const labels = {
    category: "分类文章",
    tag: "标签文章",
    search: "搜索文章",
  };

  return {
    title: queryState.value.value
      ? `${labels[queryState.value.type]}：${queryState.value.value}`
      : labels[queryState.value.type],
    description:
      queryState.value.type === "search"
        ? "输入关键词，从全部已发布文章中查找相关内容。"
        : "当前条件下的全部文章。",
  };
});

async function loadArticles() {
  const query = queryState.value;
  searchDraft.value = query.type === "search" ? query.value : "";

  if (!query.value) {
    articles.value = [];
    total.value = 0;
    return;
  }

  loading.value = true;

  try {
    const response = await getArticleList(query);
    articles.value = response.data?.list ?? [];
    total.value = response.data?.totalCount ?? 0;
    pageSize.value = response.data?.pageSize ?? 9;
  } catch {
    articles.value = [];
    total.value = 0;
  } finally {
    loading.value = false;
  }
}

function changePage(page) {
  router.push({
    path: "/article-list",
    query: { ...route.query, page },
  });
}

function submitSearch() {
  const value = searchDraft.value.trim();

  if (!value) {
    return;
  }

  router.push({
    path: "/article-list",
    query: { type: "search", value, page: 1 },
  });
}

watch(
  () => route.fullPath,
  () => loadArticles(),
  { immediate: true },
);
</script>

<template>
  <div>
    <PageBanner
      eyebrow="Archive"
      :title="banner.title"
      :description="banner.description"
    />

    <section class="page-section">
      <div class="page-shell list-shell">
        <form
          v-if="queryState.type === 'search'"
          class="search-panel"
          @submit.prevent="submitSearch"
        >
          <Search :size="19" />
          <input
            v-model="searchDraft"
            type="search"
            placeholder="输入标题关键词，按 Enter 搜索"
            aria-label="搜索文章"
          />
          <button type="submit">搜索</button>
        </form>

        <ArticleFeed
          v-if="queryState.value"
          :articles="articles"
          :loading="loading"
          :total="total"
          :page="queryState.page"
          :page-size="pageSize"
          @page-change="changePage"
        />

        <div v-else class="content-card">
          <EmptyState
            title="还没有搜索关键词"
            description="在上方输入关键词后开始搜索。"
          />
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.list-shell {
  max-width: 920px;
}

.search-panel {
  display: flex;
  height: 52px;
  margin-bottom: 1.2rem;
  align-items: center;
  gap: 0.7rem;
  padding: 0 0.7rem 0 1rem;
  border: 1px solid var(--line);
  border-radius: 9px;
  background: var(--card-bg);
  box-shadow: var(--card-shadow);
}

.search-panel input {
  width: 100%;
  min-width: 0;
  border: 0;
  outline: 0;
  background: transparent;
  color: var(--title);
}

.search-panel input::placeholder {
  color: var(--meta);
}

.search-panel button {
  height: 36px;
  padding: 0 1rem;
  border: 0;
  border-radius: 7px;
  background: var(--primary);
  color: #fff;
  cursor: pointer;
  font-size: 0.82rem;
  font-weight: 600;
}

.search-panel button:hover {
  background: var(--primary-deep);
}
</style>
