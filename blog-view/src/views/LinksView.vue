<script setup>
import { computed, onMounted, ref } from "vue";
import { ArrowUpRight, Link2 } from "@lucide/vue";
import { getLinks } from "@/api/blog";
import EmptyState from "@/components/ui/EmptyState.vue";
import PageBanner from "@/components/ui/PageBanner.vue";

const links = ref({});
const loading = ref(true);

const groups = computed(() => {
  const definitions = [
    { key: "0", title: "友情链接", description: "一路同行的博客与站点" },
    { key: "1", title: "推荐网站", description: "值得经常回访的资源" },
    { key: "2", title: "个人网站", description: "我的其他线上空间" },
  ];

  return definitions
    .map((definition) => ({
      ...definition,
      links: links.value?.[definition.key] ?? [],
    }))
    .filter((group) => group.links.length);
});

onMounted(async () => {
  try {
    const response = await getLinks();
    links.value = response.data ?? {};
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <div>
    <PageBanner
      eyebrow="Connections"
      title="友链"
      description="互联网上值得认识的邻居，以及我经常使用的网站。"
    />

    <section class="page-section">
      <div class="page-shell">
        <div v-if="loading" class="link-groups">
          <el-skeleton class="content-card link-skeleton" animated />
          <el-skeleton class="content-card link-skeleton" animated />
        </div>

        <div v-else-if="groups.length" class="link-groups">
          <section
            v-for="group in groups"
            :key="group.key"
            class="link-group"
          >
            <div class="link-group__heading">
              <h2>{{ group.title }}</h2>
              <p>{{ group.description }}</p>
            </div>

            <div class="link-grid">
              <a
                v-for="link in group.links"
                :key="link.linkId"
                class="content-card link-card"
                :href="link.linkUrl"
                target="_blank"
                rel="noopener noreferrer"
              >
                <span class="link-card__icon">
                  <Link2 :size="19" />
                </span>
                <span class="link-card__copy">
                  <strong>{{ link.linkName }}</strong>
                  <small>{{ link.linkDescription || link.linkUrl }}</small>
                </span>
                <ArrowUpRight :size="17" class="link-card__arrow" />
              </a>
            </div>
          </section>
        </div>

        <div v-else class="content-card">
          <EmptyState
            title="还没有添加友链"
            description="后台录入友链后，会按类别显示在这里。"
          />
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.link-groups {
  display: grid;
  gap: 2.8rem;
}

.link-skeleton {
  height: 180px;
}

.link-group__heading {
  margin-bottom: 1rem;
}

.link-group__heading h2 {
  color: var(--title);
  font-size: 1.35rem;
  font-weight: 680;
}

.link-group__heading p {
  margin-top: 0.35rem;
  color: var(--meta);
  font-size: 0.8rem;
}

.link-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.8rem;
}

.link-card {
  display: flex;
  min-height: 88px;
  align-items: center;
  gap: 0.85rem;
  padding: 1rem;
  transition:
    border-color 0.2s ease,
    transform 0.2s ease,
    box-shadow 0.2s ease;
}

.link-card:hover {
  border-color: rgb(73 177 245 / 46%);
  box-shadow: var(--card-shadow-hover);
  transform: translateY(-3px);
}

.link-card__icon {
  display: grid;
  width: 42px;
  height: 42px;
  flex-shrink: 0;
  place-items: center;
  border-radius: 8px;
  background: var(--surface-soft);
  color: var(--primary);
}

.link-card__copy {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 0.3rem;
}

.link-card__copy strong {
  color: var(--title);
  font-size: 0.92rem;
}

.link-card__copy small {
  overflow: hidden;
  color: var(--meta);
  font-size: 0.72rem;
  line-height: 1.5;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.link-card__arrow {
  margin-left: auto;
  flex-shrink: 0;
  color: var(--meta);
  transition:
    color 0.2s ease,
    transform 0.2s ease;
}

.link-card:hover .link-card__arrow {
  color: var(--primary);
  transform: translate(2px, -2px);
}

@media (max-width: 680px) {
  .link-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
