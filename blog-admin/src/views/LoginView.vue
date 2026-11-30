<script setup>
import { computed, reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  Eye,
  EyeOff,
  LockKeyhole,
  RefreshCw,
  ShieldCheck,
  UserRound,
} from "@lucide/vue";
import { ElMessage } from "element-plus";
import { getCaptchaUrl } from "@/api/auth";
import { useAuthStore } from "@/stores/auth";

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();
const formRef = ref(null);
const captchaVersion = ref(Date.now());
const showPassword = ref(false);
const form = reactive({
  userName: "",
  password: "",
  verifyCode: "",
});
const captchaUrl = computed(
  () => `${getCaptchaUrl().split("?t=")[0]}?t=${captchaVersion.value}`,
);
const rules = {
  userName: [{ required: true, message: "请输入用户名", trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }],
  verifyCode: [{ required: true, message: "请输入验证码", trigger: "blur" }],
};

function refreshCaptcha() {
  captchaVersion.value = Date.now();
  form.verifyCode = "";
}

async function submit() {
  const valid = await formRef.value?.validate().catch(() => false);

  if (!valid) {
    return;
  }

  try {
    await authStore.login(form);
    ElMessage.success("登录成功");
    router.replace(String(route.query.redirect || "/dashboard"));
  } catch {
    refreshCaptcha();
  }
}
</script>

<template>
  <div class="login-page">
    <section class="login-intro">
      <div>
        <h1>博客管理</h1>
        <p>内容、评论与站点设置</p>
      </div>
      <div class="login-intro__line"></div>
      <blockquote>
        把写作交给公开博客，把管理留在这里。
      </blockquote>
    </section>

    <section class="login-panel">
      <div class="login-card">
        <header>
          <h2>管理员登录</h2>
          <p>使用后端管理员账号进入后台。</p>
        </header>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          @submit.prevent="submit"
        >
          <el-form-item label="用户名" prop="userName">
            <el-input
              v-model="form.userName"
              size="large"
              autocomplete="username"
              placeholder="请输入用户名"
            >
              <template #prefix>
                <UserRound :size="17" />
              </template>
            </el-input>
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              size="large"
              :type="showPassword ? 'text' : 'password'"
              autocomplete="current-password"
              placeholder="请输入密码"
            >
              <template #prefix>
                <LockKeyhole :size="17" />
              </template>
              <template #suffix>
                <button
                  class="field-icon"
                  type="button"
                  :aria-label="showPassword ? '隐藏密码' : '显示密码'"
                  @click="showPassword = !showPassword"
                >
                  <EyeOff v-if="showPassword" :size="17" />
                  <Eye v-else :size="17" />
                </button>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item label="验证码" prop="verifyCode">
            <div class="captcha-row">
              <el-input
                v-model="form.verifyCode"
                size="large"
                maxlength="4"
                placeholder="请输入验证码"
                @keyup.enter="submit"
              >
                <template #prefix>
                  <ShieldCheck :size="17" />
                </template>
              </el-input>
              <button
                class="captcha-image"
                type="button"
                title="刷新验证码"
                aria-label="刷新验证码"
                @click="refreshCaptcha"
              >
                <img
                  :src="captchaUrl"
                  width="150"
                  height="30"
                  alt="验证码"
                />
                <RefreshCw :size="14" />
              </button>
            </div>
          </el-form-item>

          <el-button
            class="login-submit"
            type="primary"
            size="large"
            native-type="submit"
            :loading="authStore.loading"
          >
            登录
          </el-button>
        </el-form>
      </div>
    </section>
  </div>
</template>

<style scoped>
.login-page {
  display: grid;
  min-height: 100vh;
  grid-template-columns: minmax(320px, 0.78fr) minmax(420px, 1.22fr);
  background: var(--workspace);
}

.login-intro {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: clamp(2rem, 7vw, 6rem);
  background: var(--sidebar);
  color: #fff;
}

.login-intro h1 {
  font-size: clamp(2.2rem, 5vw, 4.2rem);
  font-weight: 680;
  letter-spacing: -0.04em;
}

.login-intro p {
  margin-top: 0.65rem;
  color: rgb(225 238 244 / 58%);
  font-size: 0.92rem;
}

.login-intro__line {
  width: 64px;
  height: 2px;
  margin: 2.8rem 0 1.5rem;
  background: var(--primary);
}

.login-intro blockquote {
  max-width: 380px;
  margin: 0;
  color: rgb(225 238 244 / 48%);
  font-size: 0.82rem;
  line-height: 1.8;
}

.login-panel {
  display: grid;
  place-items: center;
  padding: 2rem;
}

.login-card {
  width: min(420px, 100%);
  padding: 2.2rem;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: var(--surface);
  box-shadow: 0 18px 54px rgb(18 39 52 / 10%);
}

.login-card header {
  margin-bottom: 1.5rem;
}

.login-card h2 {
  color: var(--title);
  font-size: 1.45rem;
  font-weight: 680;
}

.login-card header p {
  margin-top: 0.45rem;
  color: var(--meta);
  font-size: 0.8rem;
}

.field-icon {
  display: grid;
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--meta);
  cursor: pointer;
}

.captcha-row {
  display: grid;
  width: 100%;
  grid-template-columns: minmax(0, 1fr) 150px;
  gap: 0.65rem;
}

.captcha-image {
  position: relative;
  width: 150px;
  height: 32px;
  align-self: center;
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: 6px;
  background: var(--surface-soft);
  cursor: pointer;
}

.captcha-image img {
  width: 150px;
  height: 30px;
  object-fit: contain;
}

.captcha-image :deep(svg) {
  position: absolute;
  right: 4px;
  bottom: 4px;
  padding: 2px;
  border-radius: 3px;
  background: rgb(255 255 255 / 80%);
  color: #333;
}

.login-submit {
  width: 100%;
  margin-top: 0.4rem;
}

@media (max-width: 800px) {
  .login-page {
    grid-template-columns: minmax(0, 1fr);
  }

  .login-intro {
    min-height: 220px;
    padding: 2rem;
  }

  .login-intro h1 {
    font-size: 2.2rem;
  }

  .login-intro__line,
  .login-intro blockquote {
    display: none;
  }

  .login-panel {
    padding: 1rem;
  }

  .login-card {
    padding: 1.4rem;
  }
}

@media (max-width: 380px) {
  .captcha-row {
    grid-template-columns: minmax(0, 1fr);
  }

  .captcha-image {
    justify-self: flex-start;
  }
}
</style>
