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
      <div class="site-footer__meta">
        <span>{{ siteStore.site.footer.copyright }}</span>
        <span>{{ siteStore.site.footer.poweredBy }}</span>
        <a v-if="siteStore.site.footer.icp" href="https://beian.miit.gov.cn/">
          {{ siteStore.site.footer.icp }}
        </a>
      </div>
    </div>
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

.site-footer__meta {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 0.65rem 1.3rem;
  color: var(--meta);
  font-size: 0.78rem;
}

.site-footer__meta a {
  color: inherit;
}

@media (max-width: 760px) {
  .site-footer__inner {
    width: calc(100% - 28px);
    flex-direction: column;
    align-items: flex-start;
    justify-content: center;
  }

  .site-footer__meta {
    justify-content: flex-start;
  }
}
</style>
