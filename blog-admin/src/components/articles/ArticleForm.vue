<script setup>
import { reactive, ref, watch } from "vue";
import { Save, X } from "@lucide/vue";
import { MdEditor } from "md-editor-v3";
import ImageUploader from "@/components/ui/ImageUploader.vue";
import { normalizeArticleForm } from "@/utils/article";

const props = defineProps({
  initialValue: {
    type: Object,
    default: () => ({}),
  },
  categories: {
    type: Array,
    default: () => [],
  },
  tagSuggestions: {
    type: Array,
    default: () => [],
  },
  loading: {
    type: Boolean,
    default: false,
  },
});
const emit = defineEmits(["save", "cancel"]);
const formRef = ref(null);
const form = reactive({
  blogTitle: "",
  blogSubUrl: "",
  blogCategoryId: null,
  blogTags: "",
  blogCoverImage: "",
  blogStatus: 0,
  enableComment: 1,
  blogContent: "",
});
const rules = {
  blogTitle: [{ required: true, message: "请输入标题", trigger: "blur" }],
  blogCategoryId: [{ required: true, message: "请选择分类", trigger: "change" }],
  blogCoverImage: [{ required: true, message: "请上传封面", trigger: "change" }],
  blogContent: [{ required: true, message: "请输入正文", trigger: "blur" }],
};

watch(
  () => props.initialValue,
  (value) => {
    Object.assign(form, {
      blogTitle: value.blogTitle ?? "",
      blogSubUrl: value.blogSubUrl ?? "",
      blogCategoryId: value.blogCategoryId ?? null,
      blogTags: value.blogTags ?? "",
      blogCoverImage: value.blogCoverImage ?? "",
      blogStatus: Number(value.blogStatus ?? 0),
      enableComment: Number(value.enableComment ?? 1),
      blogContent: value.blogContent ?? "",
    });
  },
  { immediate: true, deep: true },
);

async function submit() {
  const valid = await formRef.value?.validate().catch(() => false);

  if (!valid) {
    return;
  }

  emit("save", normalizeArticleForm(form));
}

function applyTagSuggestion(tagName) {
  const current = String(form.blogTags || "")
    .split(/[,，]/)
    .map((tag) => tag.trim())
    .filter(Boolean);

  if (!current.includes(tagName)) {
    current.push(tagName);
    form.blogTags = current.join(",");
  }
}
</script>

<template>
  <el-form
    ref="formRef"
    :model="form"
    :rules="rules"
    label-position="top"
    @submit.prevent="submit"
  >
    <div class="editor-layout">
      <div class="editor-main admin-card">
        <div class="admin-card__body">
          <el-form-item label="标题" prop="blogTitle">
            <el-input
              v-model="form.blogTitle"
              size="large"
              maxlength="200"
              show-word-limit
              placeholder="文章标题"
            />
          </el-form-item>

          <el-form-item label="Markdown 正文" prop="blogContent">
            <MdEditor
              v-model="form.blogContent"
              language="zh-CN"
              :preview="true"
              style="height: 560px"
            />
          </el-form-item>
        </div>
      </div>

      <aside class="editor-side">
        <section class="admin-card">
          <div class="admin-card__body editor-side__grid">
            <el-form-item label="封面" prop="blogCoverImage" class="is-full">
              <ImageUploader v-model="form.blogCoverImage" />
            </el-form-item>

            <el-form-item label="分类" prop="blogCategoryId">
              <el-select
                v-model="form.blogCategoryId"
                placeholder="请选择分类"
                style="width: 100%"
              >
                <el-option
                  v-for="category in categories"
                  :key="category.categoryId"
                  :label="category.categoryName"
                  :value="category.categoryId"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="状态">
              <el-select v-model="form.blogStatus" style="width: 100%">
                <el-option label="草稿" :value="0" />
                <el-option label="已发布" :value="1" />
              </el-select>
            </el-form-item>

            <el-form-item label="标签" class="is-full">
              <el-input
                v-model="form.blogTags"
                placeholder="多个标签用逗号分隔"
              />
              <div v-if="tagSuggestions.length" class="tag-suggestions">
                <button
                  v-for="tag in tagSuggestions.slice(0, 10)"
                  :key="tag.tagId"
                  type="button"
                  @click="applyTagSuggestion(tag.tagName)"
                >
                  {{ tag.tagName }}
                </button>
              </div>
            </el-form-item>

            <el-form-item label="访问路径" class="is-full">
              <el-input
                v-model="form.blogSubUrl"
                placeholder="留空则自动生成"
              />
            </el-form-item>

            <el-form-item label="允许评论" class="is-full">
              <el-switch
                v-model="form.enableComment"
                :active-value="1"
                :inactive-value="0"
              />
            </el-form-item>
          </div>
        </section>

        <div class="editor-actions">
          <el-button :loading="loading" type="primary" @click="submit">
            <Save :size="16" />
            保存文章
          </el-button>
          <el-button @click="emit('cancel')">
            <X :size="16" />
            取消
          </el-button>
        </div>
      </aside>
    </div>
  </el-form>
</template>

<style scoped>
.editor-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 330px;
  gap: 1rem;
  align-items: start;
}

.editor-main {
  min-width: 0;
}

.editor-side {
  position: sticky;
  top: 84px;
  display: grid;
  gap: 0.8rem;
}

.editor-side__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 0.8rem;
}

.editor-side__grid .is-full {
  grid-column: 1 / -1;
}

.editor-actions {
  display: flex;
  gap: 0.5rem;
}

.editor-actions :deep(.el-button) {
  flex: 1;
}

.editor-actions :deep(.el-button span) {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
}

.tag-suggestions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.35rem;
  margin-top: 0.45rem;
}

.tag-suggestions button {
  padding: 0.25rem 0.42rem;
  border: 1px solid var(--line);
  border-radius: 5px;
  background: var(--surface-soft);
  color: var(--text);
  cursor: pointer;
  font-size: 0.68rem;
}

.tag-suggestions button:hover {
  border-color: var(--primary);
  color: var(--primary);
}

@media (max-width: 1080px) {
  .editor-layout {
    grid-template-columns: minmax(0, 1fr);
  }

  .editor-side {
    position: static;
  }
}

@media (max-width: 620px) {
  .editor-side__grid {
    grid-template-columns: minmax(0, 1fr);
  }

  .editor-side__grid .is-full {
    grid-column: auto;
  }
}
</style>
