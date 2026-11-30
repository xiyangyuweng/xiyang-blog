<script setup>
import { computed, ref } from "vue";
import { ImagePlus, LoaderCircle, Trash2, Upload } from "@lucide/vue";
import { ElMessage } from "element-plus";
import { uploadImage } from "@/api/admin";

const props = defineProps({
  modelValue: {
    type: String,
    default: "",
  },
  accept: {
    type: String,
    default: "image/jpeg,image/png,image/gif,image/webp",
  },
});
const emit = defineEmits(["update:modelValue"]);
const inputRef = ref(null);
const uploading = ref(false);
const preview = computed(() => props.modelValue);

function chooseFile() {
  inputRef.value?.click();
}

async function handleFile(event) {
  const file = event.target.files?.[0];
  event.target.value = "";

  if (!file) {
    return;
  }

  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error("图片不能超过 10MB");
    return;
  }

  uploading.value = true;

  try {
    const response = await uploadImage(file);
    emit("update:modelValue", response.data);
    ElMessage.success("上传成功");
  } finally {
    uploading.value = false;
  }
}

function clear() {
  emit("update:modelValue", "");
}
</script>

<template>
  <div class="image-uploader">
    <div class="image-uploader__preview">
      <img v-if="preview" :src="preview" alt="上传预览" />
      <div v-else class="image-uploader__empty">
        <ImagePlus :size="28" />
        <span>暂无图片</span>
      </div>
    </div>

    <div class="image-uploader__actions">
      <el-button
        :loading="uploading"
        @click="chooseFile"
      >
        <LoaderCircle v-if="uploading" :size="16" />
        <Upload v-else :size="16" />
        上传图片
      </el-button>
      <el-button
        v-if="preview"
        type="danger"
        plain
        @click="clear"
      >
        <Trash2 :size="16" />
        移除
      </el-button>
    </div>

    <input
      ref="inputRef"
      class="sr-only"
      type="file"
      :accept="accept"
      @change="handleFile"
    />
  </div>
</template>

<style scoped>
.image-uploader {
  display: grid;
  gap: 0.65rem;
}

.image-uploader__preview {
  display: grid;
  width: min(100%, 320px);
  height: 160px;
  overflow: hidden;
  place-items: center;
  border: 1px dashed var(--line);
  border-radius: 8px;
  background: var(--surface-soft);
}

.image-uploader__preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-uploader__empty {
  display: grid;
  place-items: center;
  gap: 0.4rem;
  color: var(--meta);
  font-size: 0.75rem;
}

.image-uploader__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

:deep(.el-button span) {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
}
</style>
