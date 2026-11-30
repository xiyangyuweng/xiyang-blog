<script setup>
import ArticleCard from "./ArticleCard.vue";
import ArticleSkeleton from "./ArticleSkeleton.vue";
import EmptyState from "@/components/ui/EmptyState.vue";

const props = defineProps({
  articles: {
    type: Array,
    default: () => [],
  },
  loading: {
    type: Boolean,
    default: false,
  },
  total: {
    type: Number,
    default: 0,
  },
  page: {
    type: Number,
    default: 1,
  },
  pageSize: {
    type: Number,
    default: 9,
  },
});

const emit = defineEmits(["page-change"]);

function handlePageChange(page) {
  emit("page-change", page);
}
</script>

<template>
  <section class="article-feed" aria-label="文章列表">
    <div v-if="loading" class="article-feed__list" aria-busy="true">
      <ArticleSkeleton v-for="index in 4" :key="index" />
    </div>

    <div v-else-if="articles.length" class="article-feed__list">
      <ArticleCard
        v-for="(article, index) in articles"
        :key="article.blogId"
        :article="article"
        :reverse="index % 2 === 1"
      />
    </div>

    <div v-else class="content-card">
      <EmptyState
        title="没有找到文章"
        description="文章可能还在路上，或者当前筛选条件下没有内容。"
      />
    </div>

    <div
      v-if="!loading && total > pageSize"
      class="article-feed__pagination"
    >
      <el-pagination
        background
        layout="prev, pager, next"
        :current-page="props.page"
        :page-size="pageSize"
        :total="total"
        @current-change="handlePageChange"
      />
    </div>
  </section>
</template>

<style scoped>
.article-feed {
  min-width: 0;
}

.article-feed__list {
  display: grid;
  gap: 1rem;
}

.article-feed__pagination {
  display: flex;
  justify-content: center;
  padding: 2.2rem 0 0;
}
</style>
