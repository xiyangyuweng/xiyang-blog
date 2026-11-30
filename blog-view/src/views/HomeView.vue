<script setup>
import { onMounted, ref } from "vue";
import { getBlogPage, getCategories, getTags } from "@/api/blog";
import HeroSection from "@/components/home/HeroSection.vue";
import ArticleFeed from "@/components/home/ArticleFeed.vue";
import SidebarPanel from "@/components/home/SidebarPanel.vue";
import { useSiteStore } from "@/stores/site";

const siteStore = useSiteStore();
const articles = ref([]);
const categories = ref([]);
const tags = ref([]);
const total = ref(0);
const page = ref(1);
const pageSize = ref(8);
const loading = ref(true);

async function loadHome(nextPage = 1) {
  loading.value = true;

  try {
    const [blogResponse, categoryResponse, tagResponse] =
      await Promise.all([
        getBlogPage(nextPage),
        getCategories(),
        getTags(),
      ]);

    articles.value = blogResponse.data?.list ?? [];
    total.value = blogResponse.data?.totalCount ?? 0;
    pageSize.value = blogResponse.data?.pageSize ?? 8;
    categories.value = categoryResponse.data ?? [];
    tags.value = tagResponse.data ?? [];
    page.value = nextPage;
  } catch {
    articles.value = [];
  } finally {
    loading.value = false;
  }
}

function changePage(nextPage) {
  loadHome(nextPage);
  document.querySelector("#home-content")?.scrollIntoView({
    behavior: "smooth",
    block: "start",
  });
}

onMounted(() => loadHome());
</script>

<template>
  <div class="home-view">
    <HeroSection
      :cover="articles[0]?.blogCoverImage || siteStore.site.heroCover"
    />

    <section id="home-content" class="page-section">
      <div class="page-shell">
        <div class="home-intro">
          <div>
            <p class="page-heading__eyebrow">Latest writing</p>
            <h1>最近写下的内容</h1>
          </div>
          <p>{{ siteStore.site.description }}</p>
        </div>

        <div class="home-grid">
          <ArticleFeed
            :articles="articles"
            :loading="loading"
            :total="total"
            :page="page"
            :page-size="pageSize"
            @page-change="changePage"
          />
          <SidebarPanel
            :article-count="total"
            :categories="categories"
            :tags="tags"
            :cover="articles[0]?.blogCoverImage || ''"
          />
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.home-intro {
  display: flex;
  margin-bottom: 2rem;
  align-items: flex-end;
  justify-content: space-between;
  gap: 2rem;
}

.home-intro h1 {
  color: var(--title);
  font-size: clamp(1.9rem, 4vw, 3rem);
  font-weight: 700;
  letter-spacing: -0.035em;
  line-height: 1.15;
}

.home-intro > p {
  max-width: 360px;
  color: var(--meta);
  font-size: 0.88rem;
  line-height: 1.8;
  text-align: right;
}

.home-grid {
  display: grid;
  grid-template-columns: minmax(0, 3fr) minmax(240px, 1fr);
  gap: 1rem;
  align-items: start;
}

@media (max-width: 980px) {
  .home-grid {
    grid-template-columns: minmax(0, 1fr);
  }

  .home-grid :deep(.sidebar) {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .home-intro {
    align-items: flex-start;
    flex-direction: column;
    gap: 0.8rem;
  }

  .home-intro > p {
    text-align: left;
  }

  .home-grid :deep(.sidebar) {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
