<script setup>
import { computed, onMounted, ref } from "vue";
import {
  CheckCheck,
  MessageSquareReply,
  Trash2,
} from "@lucide/vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  approveComments,
  deleteComment,
  getComments,
  replyComment,
} from "@/api/admin";
import { normalizePageResult } from "@/utils/pagination";
import { formatDate } from "@/utils/format";
import PageHeader from "@/components/ui/PageHeader.vue";
import EmptyState from "@/components/ui/EmptyState.vue";

const loading = ref(false);
const saving = ref(false);
const rows = ref([]);
const total = ref(0);
const pageSize = ref(10);
const page = ref(1);
const statusFilter = ref("");
const selectedRows = ref([]);
const replyVisible = ref(false);
const currentComment = ref(null);
const replyBody = ref("");

const pendingCount = computed(
  () => rows.value.filter((row) => Number(row.commentStatus) === 0).length,
);

async function loadComments() {
  loading.value = true;

  try {
    const params = {
      page: page.value,
      limit: pageSize.value,
    };

    if (statusFilter.value !== "") {
      params.commentStatus = statusFilter.value;
    }

    const response = await getComments(params);
    const result = normalizePageResult(response.data);
    rows.value = result.list;
    total.value = result.totalCount;
    pageSize.value = result.pageSize;
  } finally {
    loading.value = false;
  }
}

function handleSelectionChange(selection) {
  selectedRows.value = selection;
}

async function approveSelection() {
  const ids = selectedRows.value
    .filter((row) => Number(row.commentStatus) === 0)
    .map((row) => row.commentId);

  if (!ids.length) {
    ElMessage.warning("请选择待审核评论");
    return;
  }

  await approveComments(ids);
  ElMessage.success(`已通过 ${ids.length} 条评论`);
  loadComments();
}

function openReply(row) {
  currentComment.value = row;
  replyBody.value = row.replyBody || "";
  replyVisible.value = true;
}

async function sendReply() {
  const value = replyBody.value.trim();

  if (!value) {
    ElMessage.warning("请输入回复内容");
    return;
  }

  saving.value = true;

  try {
    await replyComment(currentComment.value.commentId, value);
    ElMessage.success("回复已保存");
    replyVisible.value = false;
    loadComments();
  } finally {
    saving.value = false;
  }
}

async function remove(row) {
  await ElMessageBox.confirm("确认删除这条评论？", "删除评论", {
    confirmButtonText: "删除",
    cancelButtonText: "取消",
    type: "warning",
  });
  await deleteComment(row.commentId);
  ElMessage.success("评论已删除");
  loadComments();
}

onMounted(loadComments);
</script>

<template>
  <div class="admin-page">
    <PageHeader title="评论管理" description="审核、回复和清理访客评论">
      <template #actions>
        <el-button
          type="primary"
          :disabled="!selectedRows.length"
          @click="approveSelection"
        >
          <CheckCheck :size="16" />
          通过所选
        </el-button>
      </template>
    </PageHeader>

    <section class="admin-card admin-table-card">
      <div class="admin-toolbar">
        <div class="admin-toolbar__left">
          <el-select
            v-model="statusFilter"
            placeholder="全部状态"
            style="width: 140px"
            @change="page = 1; loadComments()"
          >
            <el-option label="全部状态" value="" />
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
          </el-select>
        </div>
        <span class="admin-muted">
          共 {{ total }} 条，当前页待审核 {{ pendingCount }} 条
        </span>
      </div>

      <el-table
        v-loading="loading"
        :data="rows"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="46" />
        <el-table-column label="评论者" width="130">
          <template #default="{ row }">
            <strong class="comment-author">{{ row.commentator }}</strong>
            <div class="comment-email">{{ row.email }}</div>
          </template>
        </el-table-column>
        <el-table-column label="内容" min-width="300">
          <template #default="{ row }">
            <div class="comment-body">{{ row.commentBody }}</div>
            <div v-if="row.replyBody" class="comment-reply">
              回复：{{ row.replyBody }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="blogId" label="文章 ID" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag
              size="small"
              :type="Number(row.commentStatus) === 1 ? 'success' : 'warning'"
            >
              {{ Number(row.commentStatus) === 1 ? "已通过" : "待审核" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="120">
          <template #default="{ row }">{{ formatDate(row.commentCreateTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="106" fixed="right">
          <template #default="{ row }">
            <div class="admin-actions">
              <el-button
                text
                type="primary"
                title="回复"
                aria-label="回复"
                :disabled="Number(row.commentStatus) !== 1"
                @click="openReply(row)"
              >
                <MessageSquareReply :size="16" />
              </el-button>
              <el-button
                text
                type="danger"
                title="删除"
                aria-label="删除"
                @click="remove(row)"
              >
                <Trash2 :size="16" />
              </el-button>
            </div>
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState title="暂无评论" />
        </template>
      </el-table>

      <div class="admin-pagination">
        <el-pagination
          v-model:current-page="page"
          background
          layout="total, prev, pager, next"
          :page-size="pageSize"
          :total="total"
          @current-change="loadComments"
        />
      </div>
    </section>

    <el-dialog
      v-model="replyVisible"
      title="回复评论"
      width="min(560px, calc(100vw - 28px))"
    >
      <div class="reply-original">{{ currentComment?.commentBody }}</div>
      <el-input
        v-model="replyBody"
        type="textarea"
        :rows="5"
        maxlength="200"
        show-word-limit
        placeholder="输入回复内容"
      />
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="sendReply">保存回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.comment-author {
  color: var(--title);
  font-size: 0.8rem;
}

.comment-email {
  margin-top: 0.2rem;
  overflow: hidden;
  color: var(--meta);
  font-size: 0.65rem;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.comment-body {
  color: var(--text);
  font-size: 0.78rem;
  line-height: 1.65;
}

.comment-reply {
  margin-top: 0.45rem;
  padding: 0.45rem 0.55rem;
  border-left: 2px solid var(--primary);
  background: var(--surface-soft);
  color: var(--meta);
  font-size: 0.7rem;
  line-height: 1.55;
}

.reply-original {
  margin-bottom: 0.8rem;
  padding: 0.75rem;
  border-radius: 6px;
  background: var(--surface-soft);
  color: var(--meta);
  font-size: 0.76rem;
  line-height: 1.65;
}
</style>
