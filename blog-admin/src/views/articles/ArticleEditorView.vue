<script setup>
import { onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ArrowLeft } from "@lucide/vue";
import { ElMessage } from "element-plus";
import {
  createArticle,
  getArticle,
  getCategories,
  getTags,
  updateArticle,
} from "@/api/admin";
import { articleToForm } from "@/utils/article";
import { normalizePageResult } from "@/utils/pagination";
import ArticleForm from "@/components/articles/ArticleForm.vue";

const route = useRoute();
const router = useRouter();
const loading = ref(true);
const saving = ref(false);
const initialValue = ref({});
const categories = ref([]);
const tagSuggestions = ref([]);
const isEdit = Boolean(route.params.id);

async function loadEditor() {
  loading.value = true;

  try {
    const [categoryResponse, tagResponse] = await Promise.all([
      getCategories({ page: 1, limit: 100 }),
      getTags({ page: 1, limit: 100 }),
    ]);
    categories.value = normalizePageResult(categoryResponse.data).list;
    tagSuggestions.value = normalizePageResult(tagResponse.data).list;

    if (isEdit) {
      const response = await getArticle(route.params.id);
      initialValue.value = articleToForm(response.data);
    }
  } catch {
    if (isEdit) {
      router.replace("/articles");
    }
  } finally {
    loading.value = false;
  }
}

async function saveArticle(form) {
  saving.value = true;

  try {
    if (isEdit) {
      await updateArticle(route.params.id, form);
      ElMessage.success("文章已更新");
    } else {
      await createArticle(form);
      ElMessage.success("文章已创建");
    }

    router.push("/articles");
  } finally {
    saving.value = false;
  }
}

onMounted(loadEditor);
</script>

<template>
  <div class="admin-page">
    <div class="editor-heading">
      <div>
        <button type="button" @click="router.push('/articles')">
          <ArrowLeft :size="16" />
          返回文章
        </button>
        <h2>{{ isEdit ? "编辑文章" : "新建文章" }}</h2>
      </div>
    </div>

    <el-skeleton :loading="loading" animated>
      <template #template>
        <div class="editor-loading">
          <el-skeleton-item variant="rect" class="editor-loading__main" />
          <el-skeleton-item variant="rect" class="editor-loading__side" />
        </div>
      </template>
      <template #default>
        <ArticleForm
          :initial-value="initialValue"
          :categories="categories"
          :tag-suggestions="tagSuggestions"
          :loading="saving"
          @save="saveArticle"
          @cancel="router.push('/articles')"
        />
      </template>
    </el-skeleton>
  </div>
</template>

<style scoped>
.editor-heading button {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--meta);
  cursor: pointer;
  font-size: 0.75rem;
}

.editor-heading button:hover {
  color: var(--primary);
}

.editor-heading h2 {
  margin-top: 0.4rem;
  color: var(--title);
  font-size: 1.45rem;
  font-weight: 680;
}

.editor-loading {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 330px;
  gap: 1rem;
}

.editor-loading__main {
  height: 680px;
}

.editor-loading__side {
  height: 520px;
}

@media (max-width: 1080px) {
  .editor-loading {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
