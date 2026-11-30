<script setup>
defineProps({
  eyebrow: {
    type: String,
    default: "Browse",
  },
  title: {
    type: String,
    required: true,
  },
  description: {
    type: String,
    default: "",
  },
});
</script>

<template>
  <section class="page-banner">
    <div class="page-banner__grid" aria-hidden="true"></div>
    <div class="page-shell page-banner__content">
      <p>{{ eyebrow }}</p>
      <h1>{{ title }}</h1>
      <span v-if="description">{{ description }}</span>
    </div>
  </section>
</template>

<style scoped>
.page-banner {
  position: relative;
  display: flex;
  min-height: 310px;
  overflow: hidden;
  align-items: flex-end;
  background: #172a36;
  color: #fff;
}

.page-banner__grid {
  position: absolute;
  inset: 0;
  opacity: 0.22;
  background-image:
    linear-gradient(rgb(173 223 242 / 18%) 1px, transparent 1px),
    linear-gradient(90deg, rgb(173 223 242 / 18%) 1px, transparent 1px);
  background-size: 62px 62px;
  mask-image: linear-gradient(to right, transparent 6%, #000 62%);
}

.page-banner__content {
  position: relative;
  z-index: 1;
  padding-top: 8rem;
  padding-bottom: 3.2rem;
}

.page-banner__content p {
  margin-bottom: 0.7rem;
  color: rgb(186 231 250 / 68%);
  font-size: 0.7rem;
  font-weight: 650;
  letter-spacing: 0.18em;
  text-transform: uppercase;
}

.page-banner h1 {
  font-size: clamp(2.4rem, 6vw, 4.8rem);
  font-weight: 680;
  letter-spacing: -0.045em;
  line-height: 1.05;
}

.page-banner__content > span {
  display: block;
  max-width: 580px;
  margin-top: 0.9rem;
  color: rgb(230 245 251 / 70%);
  font-size: 0.95rem;
  line-height: 1.75;
}

@media (max-width: 760px) {
  .page-banner {
    min-height: 250px;
  }

  .page-banner__content {
    padding-top: 6.2rem;
    padding-bottom: 2.4rem;
  }
}
</style>
