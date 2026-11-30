<script setup>
import { onMounted, reactive, ref } from "vue";
import { Save } from "@lucide/vue";
import { ElMessage } from "element-plus";
import {
  getConfigs,
  updateFooterConfig,
  updateUserConfig,
  updateWebsiteConfig,
} from "@/api/admin";
import PageHeader from "@/components/ui/PageHeader.vue";
import ImageUploader from "@/components/ui/ImageUploader.vue";

const loading = ref(true);
const saving = ref("");
const activeTab = ref("website");
const website = reactive({
  websiteName: "",
  websiteDescription: "",
  websiteLogo: "",
  websiteIcon: "",
});
const user = reactive({
  yourAvatar: "",
  yourName: "",
  yourEmail: "",
});
const footer = reactive({
  footerAbout: "",
  footerICP: "",
  footerCopyRight: "",
  footerPoweredBy: "",
  footerPoweredByURL: "",
});

async function loadConfigs() {
  loading.value = true;

  try {
    const response = await getConfigs();
    const data = response.data || {};
    Object.keys(website).forEach((key) => {
      website[key] = data[key] || "";
    });
    Object.keys(user).forEach((key) => {
      user[key] = data[key] || "";
    });
    Object.keys(footer).forEach((key) => {
      footer[key] = data[key] || "";
    });
  } finally {
    loading.value = false;
  }
}

async function saveGroup(group, values) {
  saving.value = group;

  try {
    if (group === "website") {
      await updateWebsiteConfig(values);
    } else if (group === "user") {
      await updateUserConfig(values);
    } else {
      await updateFooterConfig(values);
    }

    ElMessage.success("设置已保存");
  } finally {
    saving.value = "";
  }
}

onMounted(loadConfigs);
</script>

<template>
  <div class="admin-page">
    <PageHeader title="站点设置" description="修改站点、作者与页脚信息" />

    <el-skeleton :loading="loading" animated>
      <template #template>
        <el-skeleton-item variant="rect" class="settings-skeleton" />
      </template>
      <template #default>
        <section class="admin-card settings-card">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="网站信息" name="website">
              <el-form label-position="top" class="settings-form">
                <div class="admin-form-grid">
                  <el-form-item label="站点名称">
                    <el-input v-model="website.websiteName" />
                  </el-form-item>
                  <el-form-item label="站点描述">
                    <el-input v-model="website.websiteDescription" />
                  </el-form-item>
                  <el-form-item label="站点 Logo" class="is-full">
                    <ImageUploader v-model="website.websiteLogo" />
                  </el-form-item>
                  <el-form-item label="站点图标" class="is-full">
                    <ImageUploader v-model="website.websiteIcon" />
                  </el-form-item>
                </div>
                <el-button
                  type="primary"
                  :loading="saving === 'website'"
                  @click="saveGroup('website', website)"
                >
                  <Save :size="16" />
                  保存网站信息
                </el-button>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="作者信息" name="user">
              <el-form label-position="top" class="settings-form">
                <div class="admin-form-grid">
                  <el-form-item label="作者名称">
                    <el-input v-model="user.yourName" />
                  </el-form-item>
                  <el-form-item label="联系邮箱">
                    <el-input v-model="user.yourEmail" />
                  </el-form-item>
                  <el-form-item label="作者头像" class="is-full">
                    <ImageUploader v-model="user.yourAvatar" />
                  </el-form-item>
                </div>
                <el-button
                  type="primary"
                  :loading="saving === 'user'"
                  @click="saveGroup('user', user)"
                >
                  <Save :size="16" />
                  保存作者信息
                </el-button>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="页脚信息" name="footer">
              <el-form label-position="top" class="settings-form">
                <div class="admin-form-grid">
                  <el-form-item label="页脚简介" class="is-full">
                    <el-input v-model="footer.footerAbout" />
                  </el-form-item>
                  <el-form-item label="备案号">
                    <el-input v-model="footer.footerICP" />
                  </el-form-item>
                  <el-form-item label="版权信息">
                    <el-input v-model="footer.footerCopyRight" />
                  </el-form-item>
                  <el-form-item label="技术支持">
                    <el-input v-model="footer.footerPoweredBy" />
                  </el-form-item>
                  <el-form-item label="技术支持链接">
                    <el-input v-model="footer.footerPoweredByURL" />
                  </el-form-item>
                </div>
                <el-button
                  type="primary"
                  :loading="saving === 'footer'"
                  @click="saveGroup('footer', footer)"
                >
                  <Save :size="16" />
                  保存页脚信息
                </el-button>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </section>
      </template>
    </el-skeleton>
  </div>
</template>

<style scoped>
.settings-skeleton {
  height: 520px;
}

.settings-card {
  padding: 0.5rem 1rem 1.2rem;
}

.settings-form {
  max-width: 900px;
  padding-top: 0.6rem;
}

.settings-form :deep(.el-button span) {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
}
</style>
