<script setup>
import { useSiteStore } from "@/stores/site";

const siteStore = useSiteStore();
</script>

<template>
  <footer class="site-footer">
    <div class="site-footer__inner">
      <div>
        <strong>{{ siteStore.site.name }}</strong>
        <p>{{ siteStore.site.footer.about }}</p>
      </div>
      <span class="site-footer__copyright">{{ siteStore.site.footer.copyright }}</span>
    </div>
    <a
      v-if="siteStore.site.footer.icp"
      class="site-footer__icp"
      href="https://beian.miit.gov.cn/"
      target="_blank"
      rel="noopener noreferrer"
    >
      {{ siteStore.site.footer.icp }}
    </a>
  </footer>
</template>

<style scoped>
.site-footer {
  border-top: 1px solid var(--line);
  background: var(--surface);
}

.site-footer__inner {
  display: flex;
  width: min(1080px, calc(100% - 40px));
  min-height: 150px;
  margin: 0 auto;
  align-items: center;
  justify-content: space-between;
  gap: 2rem;
  padding: 2rem 0;
}

.site-footer strong {
  color: var(--title);
  font-size: 1rem;
}

.site-footer p {
  max-width: 480px;
  margin-top: 0.55rem;
  color: var(--meta);
  font-size: 0.85rem;
  line-height: 1.8;
}

.site-footer__copyright {
  color: var(--meta);
  font-size: 0.78rem;
}

.site-footer__icp {
  display: block;
  width: fit-content;
  margin: 0 auto;
  padding: 0.5rem 0 1.5rem;
  color: var(--font-color);
  font-size: 0.85rem;
  text-underline-offset: 0.25em;
}

.site-footer__icp:hover,
.site-footer__icp:focus-visible {
  text-decoration: underline;
}

@media (max-width: 760px) {
  .site-footer__inner {
    width: calc(100% - 28px);
    flex-direction: column;
    gap: 0.9rem;
    text-align: center;
    justify-content: center;
  }
}
</style>
