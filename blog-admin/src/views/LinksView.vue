<script setup>
import { onMounted, reactive, ref } from "vue";
import { Pencil, Plus, Trash2 } from "@lucide/vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  createLink,
  deleteLink,
  getLinks,
  updateLink,
} from "@/api/admin";
import { normalizePageResult } from "@/utils/pagination";
import { formatDate } from "@/utils/format";
import PageHeader from "@/components/ui/PageHeader.vue";
import EmptyState from "@/components/ui/EmptyState.vue";

const typeLabels = {
  0: "友链",
  1: "推荐",
  2: "个人网站",
};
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
  linkType: 0,
  linkName: "",
  linkUrl: "",
  linkDescription: "",
  linkRank: 0,
});
const rules = {
  linkType: [{ required: true, message: "请选择类别", trigger: "change" }],
  linkName: [{ required: true, message: "请输入网站名称", trigger: "blur" }],
  linkUrl: [{ required: true, message: "请输入网站地址", trigger: "blur" }],
  linkDescription: [{ required: true, message: "请输入网站描述", trigger: "blur" }],
};

async function loadLinks() {
  loading.value = true;

  try {
    const response = await getLinks({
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

function resetForm() {
  Object.assign(form, {
    linkType: 0,
    linkName: "",
    linkUrl: "",
    linkDescription: "",
    linkRank: 0,
  });
}

function openCreate() {
  editingId.value = null;
  resetForm();
  dialogVisible.value = true;
}

function openEdit(row) {
  editingId.value = row.linkId;
  Object.assign(form, {
    linkType: Number(row.linkType),
    linkName: row.linkName,
    linkUrl: row.linkUrl,
    linkDescription: row.linkDescription,
    linkRank: row.linkRank ?? 0,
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
      linkType: Number(form.linkType),
      linkName: form.linkName.trim(),
      linkUrl: form.linkUrl.trim(),
      linkDescription: form.linkDescription.trim(),
      linkRank: Number(form.linkRank) || 0,
    };

    if (editingId.value) {
      await updateLink(editingId.value, payload);
      ElMessage.success("友链已更新");
    } else {
      await createLink(payload);
      ElMessage.success("友链已创建");
    }

    dialogVisible.value = false;
    loadLinks();
  } finally {
    saving.value = false;
  }
}

async function remove(row) {
  await ElMessageBox.confirm(
    `删除网站“${row.linkName}”？`,
    "删除友链",
    {
      confirmButtonText: "删除",
      cancelButtonText: "取消",
      type: "warning",
    },
  );
  await deleteLink(row.linkId);
  ElMessage.success("友链已删除");
  loadLinks();
}

onMounted(loadLinks);
</script>

<template>
  <div class="admin-page">
    <PageHeader title="友链管理">
      <template #actions>
        <el-button type="primary" @click="openCreate">
          <Plus :size="16" />
          新增友链
        </el-button>
      </template>
    </PageHeader>

    <section class="admin-card admin-table-card">
      <el-table v-loading="loading" :data="rows">
        <el-table-column prop="linkName" label="网站" min-width="180">
          <template #default="{ row }">
            <strong class="link-name">{{ row.linkName }}</strong>
            <div class="link-url">{{ row.linkUrl }}</div>
          </template>
        </el-table-column>
        <el-table-column label="类别" width="110">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">
              {{ typeLabels[row.linkType] || "其他" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="linkDescription" label="描述" min-width="240" />
        <el-table-column prop="linkRank" label="排序" width="80" />
        <el-table-column label="创建日期" width="120">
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
          <EmptyState title="暂无友链" />
        </template>
      </el-table>
      <div class="admin-pagination">
        <el-pagination
          v-model:current-page="page"
          background
          layout="total, prev, pager, next"
          :page-size="pageSize"
          :total="total"
          @current-change="loadLinks"
        />
      </div>
    </section>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑友链' : '新增友链'"
      width="min(620px, calc(100vw - 28px))"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="admin-form-grid">
          <el-form-item label="网站名称" prop="linkName">
            <el-input v-model="form.linkName" maxlength="50" />
          </el-form-item>
          <el-form-item label="类别" prop="linkType">
            <el-select v-model="form.linkType" style="width: 100%">
              <el-option label="友链" :value="0" />
              <el-option label="推荐" :value="1" />
              <el-option label="个人网站" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="网站地址" prop="linkUrl" class="is-full">
            <el-input v-model="form.linkUrl" maxlength="100" placeholder="https://example.com" />
          </el-form-item>
          <el-form-item label="网站描述" prop="linkDescription" class="is-full">
            <el-input
              v-model="form.linkDescription"
              type="textarea"
              :rows="3"
              maxlength="100"
              show-word-limit
            />
          </el-form-item>
          <el-form-item label="排序">
            <el-input-number v-model="form.linkRank" :min="0" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.link-name {
  color: var(--title);
  font-size: 0.8rem;
}

.link-url {
  margin-top: 0.18rem;
  overflow: hidden;
  color: var(--meta);
  font-size: 0.65rem;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
