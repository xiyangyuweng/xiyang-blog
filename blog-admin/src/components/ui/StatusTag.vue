<script setup>
import { computed } from "vue";

const props = defineProps({
  status: {
    type: [Number, String],
    default: 0,
  },
  trueText: {
    type: String,
    default: "启用",
  },
  falseText: {
    type: String,
    default: "关闭",
  },
});

const active = computed(() => Number(props.status) === 1);
</script>

<template>
  <el-tag
    size="small"
    effect="light"
    :type="active ? 'success' : 'info'"
  >
    {{ active ? trueText : falseText }}
  </el-tag>
</template>
