<script setup>
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { KeyRound, LogOut } from "@lucide/vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { updatePassword } from "@/api/auth";
import { useAuthStore } from "@/stores/auth";
import PageHeader from "@/components/ui/PageHeader.vue";

const router = useRouter();
const authStore = useAuthStore();
const formRef = ref(null);
const saving = ref(false);
const form = reactive({
  originalPassword: "",
  newPassword: "",
  confirmPassword: "",
});
const rules = {
  originalPassword: [{ required: true, message: "请输入原密码", trigger: "blur" }],
  newPassword: [
    { required: true, message: "请输入新密码", trigger: "blur" },
    { min: 6, message: "至少 6 个字符", trigger: "blur" },
  ],
  confirmPassword: [
    {
      validator: (_, value, callback) => {
        if (!value) {
          callback(new Error("请再次输入新密码"));
        } else if (value !== form.newPassword) {
          callback(new Error("两次密码不一致"));
        } else {
          callback();
        }
      },
      trigger: "blur",
    },
  ],
};

async function changePassword() {
  const valid = await formRef.value?.validate().catch(() => false);

  if (!valid) {
    return;
  }

  await ElMessageBox.confirm(
    "修改密码后当前登录会失效，需要重新登录。",
    "修改密码",
    {
      confirmButtonText: "确认修改",
      cancelButtonText: "取消",
      type: "warning",
    },
  );
  saving.value = true;

  try {
    await updatePassword(form.originalPassword, form.newPassword);
    authStore.clearProfile();
    ElMessage.success("密码已修改，请重新登录");
    router.replace("/login");
  } finally {
    saving.value = false;
  }
}

async function logout() {
  await authStore.logout();
  router.replace("/login");
}
</script>

<template>
  <div class="admin-page">
    <PageHeader title="账号设置" />

    <div class="account-grid">
      <section class="admin-card">
        <div class="admin-card__body profile-summary">
          <span>{{ authStore.profile?.nickName?.slice(0, 1) || "管" }}</span>
          <div>
            <h3>{{ authStore.profile?.nickName || "管理员" }}</h3>
            <p>{{ authStore.profile?.loginUserName }}</p>
          </div>
          <el-button plain @click="logout">
            <LogOut :size="16" />
            退出登录
          </el-button>
        </div>
      </section>

      <section class="admin-card">
        <div class="admin-card__body">
          <h3 class="section-title">修改密码</h3>
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-position="top"
            class="password-form"
            @submit.prevent="changePassword"
          >
            <el-form-item label="原密码" prop="originalPassword">
              <el-input v-model="form.originalPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="form.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input v-model="form.confirmPassword" type="password" show-password />
            </el-form-item>
            <el-button type="primary" :loading="saving" @click="changePassword">
              <KeyRound :size="16" />
              修改密码
            </el-button>
          </el-form>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.account-grid {
  display: grid;
  grid-template-columns: 300px minmax(0, 600px);
  gap: 1rem;
  align-items: start;
}

.profile-summary {
  display: grid;
  justify-items: center;
  gap: 0.7rem;
  padding: 1.5rem;
  text-align: center;
}

.profile-summary > span {
  display: grid;
  width: 66px;
  height: 66px;
  place-items: center;
  border-radius: 50%;
  background: var(--primary);
  color: #fff;
  font-size: 1.25rem;
  font-weight: 700;
}

.profile-summary h3 {
  color: var(--title);
  font-size: 1rem;
}

.profile-summary p {
  margin-top: 0.25rem;
  color: var(--meta);
  font-size: 0.75rem;
}

.section-title {
  margin-bottom: 1rem;
  color: var(--title);
  font-size: 0.92rem;
}

.password-form {
  max-width: 420px;
}

:deep(.el-button span) {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
}

@media (max-width: 840px) {
  .account-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
