<script setup>
import { onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import {
  Pencil,
  Plus,
  Search,
  Trash2,
} from "@lucide/vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { deleteArticle, getArticles } from "@/api/admin";
import { normalizePageResult } from "@/utils/pagination";
import { formatDate } from "@/utils/format";
import PageHeader from "@/components/ui/PageHeader.vue";
import EmptyState from "@/components/ui/EmptyState.vue";

const router = useRouter();
const loading = ref(false);
const rows = ref([]);
const total = ref(0);
const pageSize = ref(10);
const query = reactive({
  page: 1,
  keyword: "",
  blogStatus: "",
});

async function loadArticles() {
  loading.value = true;

  try {
    const params = {
      page: query.page,
      limit: pageSize.value,
    };

    if (query.keyword.trim()) {
      params.keyword = query.keyword.trim();
    }

    if (query.blogStatus !== "") {
      params.blogStatus = query.blogStatus;
    }

    const response = await getArticles(params);
    const result = normalizePageResult(response.data);
    rows.value = result.list;
    total.value = result.totalCount;
    pageSize.value = result.pageSize;
  } finally {
    loading.value = false;
  }
}

function search() {
  query.page = 1;
  loadArticles();
}

function reset() {
  query.keyword = "";
  query.blogStatus = "";
  query.page = 1;
  loadArticles();
}

async function removeArticle(article) {
  await ElMessageBox.confirm(
    `确认删除文章“${article.blogTitle}”？`,
    "删除文章",
    {
      confirmButtonText: "删除",
      cancelButtonText: "取消",
      type: "warning",
    },
  );
  await deleteArticle(article.blogId);
  ElMessage.success("文章已删除");

  if (rows.value.length === 1 && query.page > 1) {
    query.page -= 1;
  }

  loadArticles();
}

onMounted(loadArticles);
</script>

<template>
  <div class="admin-page">
    <PageHeader title="文章管理" description="发布、编辑和整理博客文章">
      <template #actions>
        <el-button type="primary" @click="router.push('/articles/new')">
          <Plus :size="16" />
          新建文章
        </el-button>
      </template>
    </PageHeader>

    <section class="admin-card admin-table-card">
      <div class="admin-toolbar">
        <div class="admin-toolbar__left">
          <el-input
            v-model="query.keyword"
            clearable
            placeholder="搜索标题或分类"
            style="width: 230px"
            @keyup.enter="search"
          >
            <template #prefix>
              <Search :size="16" />
            </template>
          </el-input>
          <el-select
            v-model="query.blogStatus"
            placeholder="全部状态"
            style="width: 130px"
          >
            <el-option label="全部状态" value="" />
            <el-option label="已发布" :value="1" />
            <el-option label="草稿" :value="0" />
          </el-select>
          <el-button type="primary" plain @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </div>
        <span class="admin-muted">共 {{ total }} 篇</span>
      </div>

      <el-table v-loading="loading" :data="rows" style="width: 100%">
        <el-table-column prop="blogTitle" label="标题" min-width="260">
          <template #default="{ row }">
            <button class="article-title" type="button" @click="router.push(`/articles/${row.blogId}/edit`)">
              {{ row.blogTitle }}
            </button>
            <div class="article-subtitle">{{ row.blogSubUrl || "自动路径" }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="blogCategoryName" label="分类" width="120" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="Number(row.blogStatus) === 1 ? 'success' : 'info'">
              {{ Number(row.blogStatus) === 1 ? "已发布" : "草稿" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="blogViews" label="浏览" width="90" />
        <el-table-column label="创建日期" width="120">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <div class="admin-actions">
              <el-button
                text
                type="primary"
                title="编辑"
                aria-label="编辑"
                @click="router.push(`/articles/${row.blogId}/edit`)"
              >
                <Pencil :size="16" />
              </el-button>
              <el-button
                text
                type="danger"
                title="删除"
                aria-label="删除"
                @click="removeArticle(row)"
              >
                <Trash2 :size="16" />
              </el-button>
            </div>
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState title="暂无文章" description="点击“新建文章”开始写作。" />
        </template>
      </el-table>

      <div class="admin-pagination">
        <el-pagination
          v-model:current-page="query.page"
          background
          layout="total, prev, pager, next"
          :page-size="pageSize"
          :total="total"
          @current-change="loadArticles"
        />
      </div>
    </section>
  </div>
</template>

<style scoped>
.article-title {
  max-width: 100%;
  overflow: hidden;
  border: 0;
  background: transparent;
  color: var(--title);
  cursor: pointer;
  font-size: 0.82rem;
  font-weight: 600;
  text-align: left;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.article-title:hover {
  color: var(--primary);
}

.article-subtitle {
  margin-top: 0.2rem;
  color: var(--meta);
  font-size: 0.67rem;
}

:deep(.el-button span) {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
}

:deep(.el-table .cell) {
  padding: 0.72rem 0.8rem;
}
</style>
