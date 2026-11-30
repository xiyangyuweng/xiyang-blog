<script setup>
import { onMounted, reactive, ref } from "vue";
import { Pencil, Plus, Trash2 } from "@lucide/vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  createCategory,
  deleteCategory,
  getCategories,
  updateCategory,
} from "@/api/admin";
import { normalizePageResult } from "@/utils/pagination";
import { formatDate } from "@/utils/format";
import PageHeader from "@/components/ui/PageHeader.vue";
import EmptyState from "@/components/ui/EmptyState.vue";
import ImageUploader from "@/components/ui/ImageUploader.vue";

const loading = ref(false);
const saving = ref(false);
const dialogVisible = ref(false);
const editingId = ref(null);
const formRef = ref(null);
const rows = ref([]);
const total = ref(0);
const pageSize = ref(10);
const page = ref(1);
const form = reactive({
  categoryName: "",
  categoryIcon: "",
  categoryRank: 0,
});
const rules = {
  categoryName: [{ required: true, message: "请输入分类名称", trigger: "blur" }],
  categoryIcon: [{ required: true, message: "请上传分类图标", trigger: "change" }],
};

async function loadCategories() {
  loading.value = true;

  try {
    const response = await getCategories({
      page: page.value,
      limit: pageSize.value,
    });
    const result = normalizePageResult(response.data);
    rows.value = result.list;
    total.value = result.totalCount;
    pageSize.value = result.pageSize;
  } finally {
    loading.value = false;
  }
}

function openCreate() {
  editingId.value = null;
  Object.assign(form, {
    categoryName: "",
    categoryIcon: "",
    categoryRank: 0,
  });
  dialogVisible.value = true;
}

function openEdit(row) {
  editingId.value = row.categoryId;
  Object.assign(form, {
    categoryName: row.categoryName,
    categoryIcon: row.categoryIcon,
    categoryRank: row.categoryRank ?? 0,
  });
  dialogVisible.value = true;
}

async function save() {
  const valid = await formRef.value?.validate().catch(() => false);

  if (!valid) {
    return;
  }

  saving.value = true;

  try {
    const payload = {
      categoryName: form.categoryName.trim(),
      categoryIcon: form.categoryIcon,
      categoryRank: Number(form.categoryRank) || 0,
    };

    if (editingId.value) {
      await updateCategory(editingId.value, payload);
      ElMessage.success("分类已更新");
    } else {
      await createCategory(payload);
      ElMessage.success("分类已创建");
    }

    dialogVisible.value = false;
    loadCategories();
  } finally {
    saving.value = false;
  }
}

async function remove(row) {
  await ElMessageBox.confirm(
    `删除分类“${row.categoryName}”？关联文章会移动到默认分类。`,
    "删除分类",
    {
      confirmButtonText: "删除",
      cancelButtonText: "取消",
      type: "warning",
    },
  );
  await deleteCategory(row.categoryId);
  ElMessage.success("分类已删除");
  loadCategories();
}

onMounted(loadCategories);
</script>

<template>
  <div class="admin-page">
    <PageHeader title="分类管理">
      <template #actions>
        <el-button type="primary" @click="openCreate">
          <Plus :size="16" />
          新增分类
        </el-button>
      </template>
    </PageHeader>

    <section class="admin-card admin-table-card">
      <el-table v-loading="loading" :data="rows">
        <el-table-column label="图标" width="78">
          <template #default="{ row }">
            <div class="category-icon">
              <img :src="row.categoryIcon" :alt="row.categoryName" />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="名称" min-width="180" />
        <el-table-column prop="categoryRank" label="排序" width="90" />
        <el-table-column label="创建日期" width="130">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <div class="admin-actions">
              <el-button text type="primary" aria-label="编辑" @click="openEdit(row)">
                <Pencil :size="16" />
              </el-button>
              <el-button text type="danger" aria-label="删除" @click="remove(row)">
                <Trash2 :size="16" />
              </el-button>
            </div>
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState title="暂无分类" />
        </template>
      </el-table>
      <div class="admin-pagination">
        <el-pagination
          v-model:current-page="page"
          background
          layout="total, prev, pager, next"
          :page-size="pageSize"
          :total="total"
          @current-change="loadCategories"
        />
      </div>
    </section>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑分类' : '新增分类'"
      width="min(520px, calc(100vw - 28px))"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" maxlength="100" />
        </el-form-item>
        <el-form-item label="分类图标" prop="categoryIcon">
          <ImageUploader v-model="form.categoryIcon" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.categoryRank" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.category-icon {
  display: grid;
  width: 36px;
  height: 36px;
  place-items: center;
  overflow: hidden;
  border-radius: 7px;
  background: var(--surface-soft);
}

.category-icon img {
  width: 24px;
  height: 24px;
  object-fit: contain;
}

:deep(.el-button span) {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
}
</style>
