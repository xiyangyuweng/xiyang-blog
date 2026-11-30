<script setup>
import { computed, nextTick, ref, watch } from "vue";
import {
  CalendarDays,
  Eye,
  FolderOpen,
  ListTree,
} from "@lucide/vue";
import { useRoute, useRouter } from "vue-router";
import { getBlogDetail, normalizeBlogId } from "@/api/blog";
import EmptyState from "@/components/ui/EmptyState.vue";
import { formatNumber } from "@/utils/format";
import { sanitizeArticleHtml } from "@/utils/html";

const route = useRoute();
const router = useRouter();
const article = ref(null);
const content = ref("");
const toc = ref([]);
const loading = ref(true);
const failed = ref(false);

const tags = computed(() => article.value?.blogTags ?? []);

function buildContent(html) {
  const parser = new DOMParser();
  const documentNode = parser.parseFromString(html, "text/html");
  const headings = Array.from(
    documentNode.body.querySelectorAll("h2, h3"),
  );

  const items = headings.map((heading, index) => {
    const id = `article-section-${index + 1}`;
    heading.id = id;

    return {
      id,
      level: heading.tagName.toLowerCase(),
      text: heading.textContent?.trim() || `章节 ${index + 1}`,
    };
  });

  return {
    html: documentNode.body.innerHTML,
    toc: items,
  };
}

async function loadArticle() {
  const blogId = normalizeBlogId(route.params.id);

  if (!blogId) {
    router.replace("/404");
    return;
  }

  loading.value = true;
  failed.value = false;

  try {
    const response = await getBlogDetail(blogId);
    article.value = response.data;
    const result = buildContent(
      sanitizeArticleHtml(response.data?.blogContent || ""),
    );
    content.value = result.html;
    toc.value = result.toc;
    await nextTick();
  } catch (error) {
    if (error?.response?.status === 404 || error?.resultCode === 404) {
      router.replace("/404");
      return;
    }

    failed.value = true;
  } finally {
    loading.value = false;
  }
}

watch(
  () => route.params.id,
  () => loadArticle(),
  { immediate: true },
);
</script>

<template>
  <div class="article-view">
    <div v-if="loading" class="article-loading">
      <el-skeleton animated>
        <template #template>
          <el-skeleton-item variant="image" class="article-loading__cover" />
          <div class="page-shell article-loading__body">
            <el-skeleton-item variant="h1" style="width: 62%" />
            <el-skeleton-item variant="text" style="width: 34%" />
            <el-skeleton-item
              v-for="index in 6"
              :key="index"
              variant="text"
            />
          </div>
        </template>
      </el-skeleton>
    </div>

    <div v-else-if="failed" class="content-card failed-card">
      <EmptyState
        title="文章暂时无法打开"
        description="可能是网络问题，也可能是文章已下线。"
      />
    </div>

    <template v-else-if="article">
      <header class="article-hero">
        <img
          v-if="article.blogCoverImage"
          class="article-hero__cover"
          :src="article.blogCoverImage"
          :alt="article.blogTitle"
        />
        <div class="article-hero__shade" aria-hidden="true"></div>
        <div class="page-shell article-hero__content">
          <p>Article</p>
          <h1>{{ article.blogTitle }}</h1>
          <div class="article-hero__meta">
            <span>
              <CalendarDays :size="15" />
              {{ article.createTime }}
            </span>
            <span>
              <FolderOpen :size="15" />
              {{ article.blogCategoryName || "默认分类" }}
            </span>
            <span>
              <Eye :size="15" />
              {{ formatNumber(article.blogViews) }} 次阅读
            </span>
          </div>
        </div>
      </header>

      <div class="article-body-band">
        <div class="page-shell article-layout">
          <article class="article-main">
            <div class="article-tags">
              <RouterLink
                v-for="tag in tags"
                :key="tag"
                :to="{
                  path: '/article-list',
                  query: { type: 'tag', value: tag, page: 1 },
                }"
              >
                # {{ tag }}
              </RouterLink>
            </div>
            <div
              class="article-content"
              v-html="content"
            ></div>
          </article>

          <aside v-if="toc.length" class="article-toc">
            <div class="article-toc__title">
              <ListTree :size="16" />
              本文目录
            </div>
            <nav>
              <a
                v-for="item in toc"
                :key="item.id"
                :href="`#${item.id}`"
                :class="`is-${item.level}`"
              >
                {{ item.text }}
              </a>
            </nav>
          </aside>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.article-loading {
  padding-top: 68px;
}

.article-loading__cover {
  width: 100%;
  height: 420px;
}

.article-loading__body {
  display: grid;
  gap: 1rem;
  padding-top: 3rem;
  padding-bottom: 5rem;
}

.failed-card {
  margin: 120px auto 60px;
  max-width: 720px;
}

.article-hero {
  position: relative;
  display: flex;
  min-height: 520px;
  overflow: hidden;
  align-items: flex-end;
  background: #172a36;
  color: #fff;
}

.article-hero__cover,
.article-hero__shade {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.article-hero__cover {
  object-fit: cover;
  filter: saturate(0.78);
}

.article-hero__shade {
  background: rgb(7 20 29 / 68%);
}

.article-hero__content {
  position: relative;
  z-index: 1;
  padding-top: 9rem;
  padding-bottom: 4.5rem;
}

.article-hero__content > p {
  margin-bottom: 0.8rem;
  color: rgb(190 233 251 / 66%);
  font-size: 0.68rem;
  font-weight: 700;
  letter-spacing: 0.2em;
  text-transform: uppercase;
}

.article-hero h1 {
  max-width: 900px;
  font-size: clamp(2.2rem, 5.5vw, 4.8rem);
  font-weight: 690;
  letter-spacing: -0.045em;
  line-height: 1.15;
}

.article-hero__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 0.7rem 1.4rem;
  margin-top: 1.4rem;
  color: rgb(232 248 255 / 72%);
  font-size: 0.78rem;
}

.article-hero__meta span {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
}

.article-body-band {
  background: var(--surface);
}

.article-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 220px;
  gap: 3.4rem;
  padding-top: 3.5rem;
  padding-bottom: 5rem;
}

.article-main {
  min-width: 0;
}

.article-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 2rem;
}

.article-tags a {
  padding: 0.35rem 0.55rem;
  border-radius: 6px;
  background: var(--surface-soft);
  color: var(--primary);
  font-size: 0.76rem;
  font-weight: 550;
}

.article-toc {
  position: sticky;
  top: 96px;
  align-self: start;
  padding-left: 1rem;
  border-left: 1px solid var(--line);
}

.article-toc__title {
  display: flex;
  align-items: center;
  gap: 0.45rem;
  color: var(--title);
  font-size: 0.82rem;
  font-weight: 700;
}

.article-toc nav {
  display: grid;
  gap: 0.2rem;
  margin-top: 0.8rem;
}

.article-toc a {
  padding: 0.36rem 0;
  color: var(--meta);
  font-size: 0.75rem;
  line-height: 1.5;
  transition: color 0.2s ease;
}

.article-toc a:hover {
  color: var(--primary);
}

.article-toc a.is-h3 {
  padding-left: 0.8rem;
  font-size: 0.72rem;
}

@media (max-width: 900px) {
  .article-layout {
    grid-template-columns: minmax(0, 1fr);
  }

  .article-toc {
    display: none;
  }
}

@media (max-width: 760px) {
  .article-hero {
    min-height: 430px;
  }

  .article-hero__content {
    padding-top: 7rem;
    padding-bottom: 2.8rem;
  }

  .article-hero h1 {
    font-size: clamp(2rem, 10vw, 3.1rem);
  }

  .article-layout {
    padding-top: 2.2rem;
    padding-bottom: 3.5rem;
  }
}
</style>
