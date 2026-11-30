<script setup>
import { computed, onMounted, ref } from "vue";
import {
  BookOpen,
  ExternalLink,
  FolderTree,
  Link2,
  MessageSquareText,
  Plus,
} from "@lucide/vue";
import {
  getArticles,
  getCategories,
  getComments,
  getLinks,
} from "@/api/admin";
import { normalizePageResult } from "@/utils/pagination";
import { formatDate } from "@/utils/format";
import EmptyState from "@/components/ui/EmptyState.vue";

const loading = ref(true);
const summary = ref({
  articles: 0,
  categories: 0,
  comments: 0,
  links: 0,
});
const recentArticles = ref([]);
const recentComments = ref([]);

const cards = computed(() => [
  {
    label: "文章",
    value: summary.value.articles,
    icon: BookOpen,
    color: "#49b1f5",
    to: "/articles",
  },
  {
    label: "分类",
    value: summary.value.categories,
    icon: FolderTree,
    color: "#6f9b76",
    to: "/categories",
  },
  {
    label: "评论",
    value: summary.value.comments,
    icon: MessageSquareText,
    color: "#d08a43",
    to: "/comments",
  },
  {
    label: "友链",
    value: summary.value.links,
    icon: Link2,
    color: "#8a78b8",
    to: "/links",
  },
]);

async function loadDashboard() {
  loading.value = true;

  try {
    const [
      articleSummary,
      categorySummary,
      commentSummary,
      linkSummary,
      recentArticlePage,
      recentCommentPage,
    ] = await Promise.all([
      getArticles({ page: 1, limit: 1 }),
      getCategories({ page: 1, limit: 1 }),
      getComments({ page: 1, limit: 1 }),
      getLinks({ page: 1, limit: 1 }),
      getArticles({ page: 1, limit: 5 }),
      getComments({ page: 1, limit: 5 }),
    ]);

    summary.value = {
      articles: normalizePageResult(articleSummary.data).totalCount,
      categories: normalizePageResult(categorySummary.data).totalCount,
      comments: normalizePageResult(commentSummary.data).totalCount,
      links: normalizePageResult(linkSummary.data).totalCount,
    };
    recentArticles.value = normalizePageResult(
      recentArticlePage.data,
    ).list;
    recentComments.value = normalizePageResult(
      recentCommentPage.data,
    ).list;
  } finally {
    loading.value = false;
  }
}

onMounted(loadDashboard);
</script>

<template>
  <div class="admin-page dashboard">
    <header class="dashboard-heading">
      <div>
        <p>WORKSPACE</p>
        <h2>内容概览</h2>
      </div>
      <RouterLink class="quick-link" to="/articles/new">
        <Plus :size="16" />
        新建文章
      </RouterLink>
    </header>

    <el-skeleton :loading="loading" animated>
      <template #template>
        <div class="summary-grid">
          <el-skeleton-item
            v-for="index in 4"
            :key="index"
            class="summary-skeleton"
          />
        </div>
      </template>
      <template #default>
        <div class="summary-grid">
          <RouterLink
            v-for="card in cards"
            :key="card.label"
            :to="card.to"
            class="summary-card"
          >
            <span
              class="summary-card__icon"
              :style="{ color: card.color, backgroundColor: `${card.color}18` }"
            >
              <component :is="card.icon" :size="22" />
            </span>
            <div>
              <b>{{ card.value }}</b>
              <span>{{ card.label }}</span>
            </div>
          </RouterLink>
        </div>
      </template>
    </el-skeleton>

    <div class="dashboard-grid">
      <section class="admin-card dashboard-list">
        <header>
          <h3>最近文章</h3>
          <RouterLink to="/articles">
            全部
            <ExternalLink :size="13" />
          </RouterLink>
        </header>
        <div v-if="recentArticles.length" class="dashboard-list__body">
          <RouterLink
            v-for="article in recentArticles"
            :key="article.blogId"
            :to="`/articles/${article.blogId}/edit`"
            class="dashboard-row"
          >
            <span class="dashboard-row__mark">{{ article.blogTitle?.slice(0, 1) }}</span>
            <div>
              <strong>{{ article.blogTitle }}</strong>
              <small>{{ formatDate(article.createTime) }}</small>
            </div>
            <el-tag size="small" :type="Number(article.blogStatus) === 1 ? 'success' : 'info'">
              {{ Number(article.blogStatus) === 1 ? "已发布" : "草稿" }}
            </el-tag>
          </RouterLink>
        </div>
        <EmptyState v-else title="暂无文章" />
      </section>

      <section class="admin-card dashboard-list">
        <header>
          <h3>最近评论</h3>
          <RouterLink to="/comments">
            全部
            <ExternalLink :size="13" />
          </RouterLink>
        </header>
        <div v-if="recentComments.length" class="dashboard-list__body">
          <RouterLink
            v-for="comment in recentComments"
            :key="comment.commentId"
            to="/comments"
            class="dashboard-row"
          >
            <span class="dashboard-row__mark">{{ comment.commentator?.slice(0, 1) }}</span>
            <div>
              <strong>{{ comment.commentator }}</strong>
              <small>{{ comment.commentBody }}</small>
            </div>
            <el-tag size="small" :type="Number(comment.commentStatus) === 1 ? 'success' : 'warning'">
              {{ Number(comment.commentStatus) === 1 ? "已通过" : "待审核" }}
            </el-tag>
          </RouterLink>
        </div>
        <EmptyState v-else title="暂无评论" />
      </section>
    </div>
  </div>
</template>

<style scoped>
.dashboard {
  gap: 1rem;
}

.dashboard-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 1rem;
}

.dashboard-heading p {
  margin-bottom: 0.28rem;
  color: var(--primary);
  font-size: 0.62rem;
  font-weight: 700;
  letter-spacing: 0.17em;
}

.dashboard-heading h2 {
  color: var(--title);
  font-size: clamp(1.45rem, 2.8vw, 2rem);
  font-weight: 680;
}

.quick-link {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.55rem 0.78rem;
  border-radius: 6px;
  background: var(--primary);
  color: #fff;
  font-size: 0.78rem;
  font-weight: 600;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0.85rem;
}

.summary-skeleton {
  height: 104px;
}

.summary-card {
  display: flex;
  min-height: 104px;
  align-items: center;
  gap: 0.9rem;
  padding: 1rem;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: var(--surface);
  box-shadow: var(--shadow);
  transition:
    transform 0.18s ease,
    border-color 0.18s ease;
}

.summary-card:hover {
  border-color: rgb(73 177 245 / 45%);
  transform: translateY(-2px);
}

.summary-card__icon {
  display: grid;
  width: 44px;
  height: 44px;
  place-items: center;
  border-radius: 8px;
}

.summary-card div {
  display: flex;
  flex-direction: column;
  gap: 0.1rem;
}

.summary-card b {
  color: var(--title);
  font-size: 1.45rem;
  font-weight: 680;
}

.summary-card span {
  color: var(--meta);
  font-size: 0.72rem;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.85rem;
}

.dashboard-list {
  overflow: hidden;
}

.dashboard-list > header {
  display: flex;
  min-height: 52px;
  align-items: center;
  justify-content: space-between;
  padding: 0 1rem;
  border-bottom: 1px solid var(--line);
}

.dashboard-list h3 {
  color: var(--title);
  font-size: 0.88rem;
  font-weight: 660;
}

.dashboard-list header a {
  display: inline-flex;
  align-items: center;
  gap: 0.25rem;
  color: var(--meta);
  font-size: 0.7rem;
}

.dashboard-list__body {
  display: grid;
}

.dashboard-row {
  display: flex;
  min-height: 62px;
  align-items: center;
  gap: 0.7rem;
  padding: 0.65rem 1rem;
  border-bottom: 1px solid var(--line);
}

.dashboard-row:last-child {
  border-bottom: 0;
}

.dashboard-row:hover {
  background: var(--surface-soft);
}

.dashboard-row__mark {
  display: grid;
  width: 30px;
  height: 30px;
  flex-shrink: 0;
  place-items: center;
  border-radius: 7px;
  background: rgb(73 177 245 / 12%);
  color: var(--primary);
  font-size: 0.75rem;
  font-weight: 700;
}

.dashboard-row div {
  display: flex;
  min-width: 0;
  flex: 1;
  flex-direction: column;
  gap: 0.2rem;
}

.dashboard-row strong,
.dashboard-row small {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dashboard-row strong {
  color: var(--title);
  font-size: 0.78rem;
  font-weight: 580;
}

.dashboard-row small {
  color: var(--meta);
  font-size: 0.68rem;
}

@media (max-width: 860px) {
  .summary-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .dashboard-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}

@media (max-width: 520px) {
  .summary-grid {
    grid-template-columns: minmax(0, 1fr);
  }

  .dashboard-heading {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
