<script setup>
import { ArrowLeft } from "@lucide/vue";
import PageBanner from "@/components/ui/PageBanner.vue";
</script>

<template>
  <div>
    <PageBanner
      eyebrow="404"
      title="这一页不在这里"
      description="链接可能已经失效，或者文章被移到了别处。"
    />
    <section class="page-section">
      <div class="page-shell not-found">
        <RouterLink to="/home">
          <ArrowLeft :size="18" />
          返回首页
        </RouterLink>
      </div>
    </section>
  </div>
</template>

<style scoped>
.not-found {
  display: flex;
  min-height: 280px;
  align-items: center;
}

.not-found a {
  display: inline-flex;
  align-items: center;
  gap: 0.55rem;
  padding: 0.72rem 1rem;
  border-radius: 8px;
  background: var(--primary);
  color: #fff;
  font-size: 0.85rem;
  font-weight: 600;
}
</style>
