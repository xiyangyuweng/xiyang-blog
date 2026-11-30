<script setup>
import { onMounted, ref } from "vue";
import { Plus, Trash2 } from "@lucide/vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { createTag, deleteTag, getTags } from "@/api/admin";
import { normalizePageResult } from "@/utils/pagination";
import { formatDate } from "@/utils/format";
import PageHeader from "@/components/ui/PageHeader.vue";
import EmptyState from "@/components/ui/EmptyState.vue";

const loading = ref(false);
const saving = ref(false);
const dialogVisible = ref(false);
const tagName = ref("");
const rows = ref([]);
const total = ref(0);
const pageSize = ref(10);
const page = ref(1);

async function loadTags() {
  loading.value = true;

  try {
    const response = await getTags({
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
  tagName.value = "";
  dialogVisible.value = true;
}

async function save() {
  const value = tagName.value.trim();

  if (!value) {
    ElMessage.warning("请输入标签名称");
    return;
  }

  saving.value = true;

  try {
    await createTag(value);
    ElMessage.success("标签已创建");
    dialogVisible.value = false;
    loadTags();
  } finally {
    saving.value = false;
  }
}

async function remove(row) {
  await ElMessageBox.confirm(
    `删除标签“${row.tagName}”？有关联文章时后端会拒绝删除。`,
    "删除标签",
    {
      confirmButtonText: "删除",
      cancelButtonText: "取消",
      type: "warning",
    },
  );
  await deleteTag(row.tagId);
  ElMessage.success("标签已删除");
  loadTags();
}

onMounted(loadTags);
</script>

<template>
  <div class="admin-page">
    <PageHeader title="标签管理">
      <template #actions>
        <el-button type="primary" @click="openCreate">
          <Plus :size="16" />
          新增标签
        </el-button>
      </template>
    </PageHeader>

    <section class="admin-card admin-table-card">
      <el-table v-loading="loading" :data="rows">
        <el-table-column prop="tagName" label="标签" min-width="220" />
        <el-table-column label="创建日期" width="150">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              text
              type="danger"
              aria-label="删除标签"
              title="删除标签"
              @click="remove(row)"
            >
              <Trash2 :size="16" />
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState title="暂无标签" />
        </template>
      </el-table>
      <div class="admin-pagination">
        <el-pagination
          v-model:current-page="page"
          background
          layout="total, prev, pager, next"
          :page-size="pageSize"
          :total="total"
          @current-change="loadTags"
        />
      </div>
    </section>

    <el-dialog
      v-model="dialogVisible"
      title="新增标签"
      width="min(420px, calc(100vw - 28px))"
    >
      <el-form label-position="top" @submit.prevent="save">
        <el-form-item label="标签名称">
          <el-input
            v-model="tagName"
            maxlength="100"
            placeholder="例如：Vue 3"
            @keyup.enter="save"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
