<script setup>
import { computed } from "vue";
import {
  CalendarClock,
  ExternalLink,
  FolderOpen,
  Tags,
} from "@lucide/vue";
import { useSiteStore } from "@/stores/site";
import { daysSince, formatNumber } from "@/utils/format";

const props = defineProps({
  articleCount: {
    type: Number,
    default: 0,
  },
  categories: {
    type: Array,
    default: () => [],
  },
  tags: {
    type: Array,
    default: () => [],
  },
  cover: {
    type: String,
    default: "",
  },
});

const siteStore = useSiteStore();
const runtimeDays = computed(() => daysSince(siteStore.site.startDate));
const visibleCategories = computed(() => props.categories.slice(0, 5));
const visibleTags = computed(() => props.tags.slice(0, 12));
</script>

<template>
  <aside class="sidebar" aria-label="站点信息">
    <section class="content-card profile-card">
      <div class="profile-card__cover">
        <img v-if="cover" :src="cover" alt="" />
        <div v-else class="profile-card__pattern" aria-hidden="true">
          <span></span><span></span><span></span><span></span>
        </div>
      </div>
      <div class="profile-card__content">
        <div class="profile-card__avatar">
          <img
            v-if="siteStore.site.avatar"
            :src="siteStore.site.avatar"
            :alt="siteStore.site.name"
          />
          <span v-else>{{ siteStore.site.mark }}</span>
        </div>
        <strong>{{ siteStore.site.name }}</strong>
        <p>{{ siteStore.site.bio }}</p>

        <div class="profile-card__stats">
          <RouterLink to="/home">
            <b>{{ formatNumber(articleCount) }}</b>
            <span>文章</span>
          </RouterLink>
          <RouterLink to="/category">
            <b>{{ formatNumber(categories.length) }}</b>
            <span>分类</span>
          </RouterLink>
          <RouterLink to="/tag">
            <b>{{ formatNumber(tags.length) }}</b>
            <span>标签</span>
          </RouterLink>
        </div>
      </div>
    </section>

    <section class="content-card side-section">
      <h2>公告</h2>
      <p class="side-section__notice">{{ siteStore.site.announcement }}</p>
    </section>

    <section class="content-card side-section">
      <h2><FolderOpen :size="16" /> 分类</h2>
      <div v-if="visibleCategories.length" class="side-list">
        <RouterLink
          v-for="category in visibleCategories"
          :key="category.categoryId"
          :to="{
            path: '/article-list',
            query: {
              type: 'category',
              value: category.categoryName,
              page: 1,
            },
          }"
          class="side-list__line"
        >
          <span>{{ category.categoryName }}</span>
          <ExternalLink :size="14" />
        </RouterLink>
      </div>
      <p v-else class="empty-copy">暂时没有分类。</p>
    </section>

    <section class="content-card side-section">
      <h2><Tags :size="16" /> 标签</h2>
      <div v-if="visibleTags.length" class="tag-cloud">
        <RouterLink
          v-for="tag in visibleTags"
          :key="tag.tagId"
          :to="{
            path: '/article-list',
            query: { type: 'tag', value: tag.tagName, page: 1 },
          }"
          class="tag-cloud__item"
        >
          {{ tag.tagName }}
          <small>{{ tag.tagCount }}</small>
        </RouterLink>
      </div>
      <p v-else class="empty-copy">暂时没有标签。</p>
    </section>

    <section class="content-card side-section">
      <h2><CalendarClock :size="16" /> 站点</h2>
      <div class="site-stats">
        <div>
          <span>文章</span>
          <b>{{ formatNumber(articleCount) }}</b>
        </div>
        <div>
          <span>运行</span>
          <b>{{ runtimeDays }} 天</b>
        </div>
        <div>
          <span>标签</span>
          <b>{{ formatNumber(tags.length) }}</b>
        </div>
      </div>
    </section>
  </aside>
</template>

<style scoped>
.sidebar {
  display: grid;
  align-content: start;
  gap: 0.85rem;
}

.profile-card {
  overflow: hidden;
}

.profile-card__cover {
  height: 138px;
  overflow: hidden;
  background: #1d3443;
}

.profile-card__cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.profile-card__pattern {
  position: relative;
  width: 100%;
  height: 100%;
  background: #1d3443;
}

.profile-card__pattern span {
  position: absolute;
  display: block;
  border: 1px solid rgb(181 226 246 / 18%);
  border-radius: 999px;
}

.profile-card__pattern span:nth-child(1) {
  width: 160px;
  height: 160px;
  right: -38px;
  top: -18px;
}

.profile-card__pattern span:nth-child(2) {
  width: 82px;
  height: 82px;
  right: 18px;
  bottom: -30px;
}

.profile-card__pattern span:nth-child(3) {
  width: 34px;
  height: 34px;
  left: 24px;
  top: 24px;
}

.profile-card__pattern span:nth-child(4) {
  width: 110px;
  height: 1px;
  left: 20px;
  bottom: 30px;
  border: 0;
  border-radius: 0;
  background: rgb(181 226 246 / 22%);
}

.profile-card__content {
  padding: 0 1rem 1.2rem;
}

.profile-card__avatar {
  position: relative;
  display: grid;
  width: 60px;
  height: 60px;
  margin-top: -30px;
  place-items: center;
  overflow: hidden;
  border: 4px solid var(--card-bg);
  border-radius: 50%;
  background: var(--primary);
  color: #fff;
  font-size: 1.2rem;
  font-weight: 700;
}

.profile-card__avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.profile-card__content > strong {
  display: block;
  margin-top: 0.45rem;
  color: var(--title);
  font-size: 1rem;
}

.profile-card__content > p {
  min-height: 3.7rem;
  margin: 0.55rem 0 1rem;
  color: var(--meta);
  font-size: 0.78rem;
  line-height: 1.7;
}

.profile-card__stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.profile-card__stats a {
  display: grid;
  place-items: center;
  gap: 0.2rem;
  border-right: 1px solid var(--line);
}

.profile-card__stats a:last-child {
  border-right: 0;
}

.profile-card__stats b {
  color: var(--title);
  font-size: 1.05rem;
}

.profile-card__stats span {
  color: var(--meta);
  font-size: 0.7rem;
}

.side-section {
  padding: 1rem;
}

.side-section h2 {
  display: flex;
  align-items: center;
  gap: 0.42rem;
  color: var(--title);
  font-size: 0.88rem;
  font-weight: 700;
}

.side-section__notice {
  margin-top: 0.7rem;
  color: var(--meta);
  font-size: 0.78rem;
  line-height: 1.75;
  white-space: pre-line;
}

.side-list {
  display: grid;
  gap: 0.25rem;
  margin-top: 0.65rem;
}

.side-list__line {
  display: flex;
  min-height: 32px;
  align-items: center;
  justify-content: space-between;
  padding: 0 0.1rem;
  color: var(--font-color);
  font-size: 0.78rem;
  transition: color 0.2s ease;
}

.side-list__line:hover {
  color: var(--primary);
}

.side-list__line :deep(svg) {
  opacity: 0;
  transition: opacity 0.2s ease;
}

.side-list__line:hover :deep(svg) {
  opacity: 1;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 0.4rem;
  margin-top: 0.7rem;
}

.tag-cloud__item {
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  padding: 0.35rem 0.5rem;
  border-radius: 6px;
  background: var(--surface-soft);
  color: var(--font-color);
  font-size: 0.7rem;
  transition:
    background-color 0.2s ease,
    color 0.2s ease;
}

.tag-cloud__item:hover {
  background: var(--primary);
  color: #fff;
}

.tag-cloud__item small {
  opacity: 0.62;
}

.site-stats {
  display: grid;
  gap: 0.55rem;
  margin-top: 0.7rem;
}

.site-stats div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: var(--meta);
  font-size: 0.76rem;
}

.site-stats b {
  color: var(--title);
}
</style>
