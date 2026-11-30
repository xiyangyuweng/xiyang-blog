<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from "vue";
import { ArrowDown, PenLine } from "@lucide/vue";
import { useSiteStore } from "@/stores/site";

const props = defineProps({
  cover: {
    type: String,
    default: "",
  },
});

const siteStore = useSiteStore();
const canvasRef = ref(null);
const typedText = ref("");
const phrases = [
  siteStore.site.description,
  "把复杂的问题写清楚，把走过的路留下来。",
  "保持好奇，保持耐心，持续构建。",
];
let phraseIndex = 0;
let characterIndex = 0;
let typingTimer = null;
let canvasAnimation = 0;
let resizeObserver = null;
let stars = [];
let pointerX = 0.5;
let pointerY = 0.5;

function scrollToContent() {
  document.querySelector("#home-content")?.scrollIntoView({
    behavior: "smooth",
    block: "start",
  });
}

function typeNext() {
  const phrase = phrases[phraseIndex];

  if (characterIndex <= phrase.length) {
    typedText.value = phrase.slice(0, characterIndex);
    characterIndex += 1;
    typingTimer = window.setTimeout(typeNext, 72);
    return;
  }

  typingTimer = window.setTimeout(() => {
    phraseIndex = (phraseIndex + 1) % phrases.length;
    characterIndex = 0;
    typeNext();
  }, 2400);
}

function makeStars(width, height) {
  const count = Math.max(42, Math.min(100, Math.floor(width / 15)));

  return Array.from({ length: count }, () => ({
    x: Math.random() * width,
    y: Math.random() * height,
    radius: Math.random() * 1.45 + 0.35,
    alpha: Math.random() * 0.55 + 0.18,
    phase: Math.random() * Math.PI * 2,
    speed: Math.random() * 0.018 + 0.006,
    drift: Math.random() * 0.12 + 0.02,
  }));
}

function drawFrame(time = 0) {
  const canvas = canvasRef.value;

  if (!canvas) {
    return;
  }

  const context = canvas.getContext("2d");
  const width = canvas.clientWidth;
  const height = canvas.clientHeight;
  const scale = window.devicePixelRatio || 1;

  if (
    canvas.width !== Math.floor(width * scale) ||
    canvas.height !== Math.floor(height * scale)
  ) {
    canvas.width = Math.floor(width * scale);
    canvas.height = Math.floor(height * scale);
    stars = makeStars(width, height);
  }

  context.setTransform(scale, 0, 0, scale, 0, 0);
  context.clearRect(0, 0, width, height);

  const shiftX = (pointerX - 0.5) * 12;
  const shiftY = (pointerY - 0.5) * 8;

  stars.forEach((star) => {
    const pulse = Math.sin(time * star.speed + star.phase);
    const x = star.x + shiftX + Math.sin(time * 0.00016 + star.phase) * 8;
    const y =
      star.y +
      shiftY +
      Math.sin(time * 0.00012 + star.phase) * star.drift * 9;

    context.beginPath();
    context.fillStyle = `rgba(209, 235, 248, ${
      star.alpha + pulse * 0.18
    })`;
    context.arc(x, y, star.radius + pulse * 0.16, 0, Math.PI * 2);
    context.fill();
  });

  canvasAnimation = window.requestAnimationFrame(drawFrame);
}

function updatePointer(event) {
  pointerX = event.clientX / Math.max(window.innerWidth, 1);
  pointerY = event.clientY / Math.max(window.innerHeight, 1);
}

function startCanvas() {
  const reducedMotion = window.matchMedia(
    "(prefers-reduced-motion: reduce)",
  ).matches;
  const canvas = canvasRef.value;

  if (!canvas || reducedMotion) {
    drawFrame(0);
    return;
  }

  resizeObserver = new ResizeObserver(() => {
    stars = makeStars(canvas.clientWidth, canvas.clientHeight);
  });
  resizeObserver.observe(canvas);
  window.addEventListener("pointermove", updatePointer, { passive: true });
  drawFrame();
}

watch(
  () => phrases,
  () => {
    phraseIndex = 0;
    characterIndex = 0;
  },
);

onMounted(() => {
  startCanvas();
  typeNext();
});

onBeforeUnmount(() => {
  window.clearTimeout(typingTimer);
  window.cancelAnimationFrame(canvasAnimation);
  window.removeEventListener("pointermove", updatePointer);
  resizeObserver?.disconnect();
});
</script>

<template>
  <section class="hero" aria-labelledby="hero-title">
    <canvas ref="canvasRef" class="hero__canvas" aria-hidden="true"></canvas>
    <div
      v-if="cover"
      class="hero__cover"
      :style="{ backgroundImage: `url('${cover}')` }"
      aria-hidden="true"
    ></div>
    <div class="hero__shade" aria-hidden="true"></div>

    <div class="hero__content">
      <p class="hero__eyebrow">
        <PenLine :size="16" />
        Personal notes since {{ siteStore.site.startDate.slice(0, 4) }}
      </p>
      <p class="hero__typing">
        {{ typedText }}<span class="hero__caret" aria-hidden="true"></span>
      </p>
      <button class="hero__scroll" type="button" @click="scrollToContent">
        <span>继续阅读</span>
        <ArrowDown :size="18" />
      </button>
    </div>

    <div class="hero__side" aria-hidden="true">
      <span>CODE</span>
      <i></i>
      <span>THOUGHTS</span>
      <i></i>
      <span>LIFE</span>
    </div>
  </section>
</template>

<style scoped>
.hero {
  position: relative;
  display: grid;
  min-height: clamp(570px, 86svh, 900px);
  overflow: hidden;
  place-items: center;
  background: #132531;
  isolation: isolate;
}

.hero__canvas,
.hero__cover,
.hero__shade {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.hero__canvas {
  z-index: 0;
}

.hero__cover {
  z-index: 1;
  background-position: center;
  background-size: cover;
  filter: saturate(0.78);
  transform: scale(1.02);
}

.hero__shade {
  z-index: 2;
  background: rgb(8 22 32 / 64%);
}

.hero__content {
  position: relative;
  z-index: 3;
  width: min(840px, calc(100% - 44px));
  padding: 6rem 0 3rem;
  color: #fff;
  text-align: center;
}

.hero__eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1.2rem;
  color: rgb(222 244 255 / 76%);
  font-size: 0.7rem;
  font-weight: 650;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.hero__typing {
  min-height: 4.4rem;
  margin: 0 auto;
  color: rgb(244 251 255 / 94%);
  font-size: clamp(1.6rem, 3.4vw, 2.7rem);
  font-weight: 600;
  letter-spacing: -0.02em;
  line-height: 1.5;
  text-shadow: 0 8px 24px rgb(0 0 0 / 18%);
}

.hero__caret {
  display: inline-block;
  width: 2px;
  height: 1.2em;
  margin-left: 3px;
  background: #bfe9ff;
  vertical-align: -0.2em;
  animation: caret-blink 0.9s steps(1) infinite;
}

.hero__scroll {
  display: inline-flex;
  margin-top: 3rem;
  align-items: center;
  gap: 0.65rem;
  padding: 0.72rem 1rem;
  border: 1px solid rgb(232 248 255 / 34%);
  border-radius: 999px;
  background: rgb(12 31 43 / 24%);
  color: rgb(242 252 255 / 88%);
  cursor: pointer;
  font-size: 0.82rem;
  transition:
    border-color 0.2s ease,
    background-color 0.2s ease,
    transform 0.2s ease;
}

.hero__scroll:hover {
  border-color: rgb(232 248 255 / 76%);
  background: rgb(12 31 43 / 46%);
  transform: translateY(2px);
}

.hero__scroll :deep(svg) {
  animation: scroll-bounce 1.8s ease-in-out infinite;
}

.hero__side {
  position: absolute;
  z-index: 3;
  right: 2.2rem;
  bottom: 2.4rem;
  display: flex;
  align-items: center;
  gap: 0.6rem;
  color: rgb(226 246 255 / 42%);
  font-size: 0.63rem;
  letter-spacing: 0.17em;
  writing-mode: vertical-rl;
}

.hero__side i {
  width: 1px;
  height: 18px;
  background: rgb(226 246 255 / 26%);
}

@keyframes caret-blink {
  0%,
  48% {
    opacity: 1;
  }

  49%,
  100% {
    opacity: 0;
  }
}

@keyframes scroll-bounce {
  0%,
  100% {
    transform: translateY(-2px);
  }

  50% {
    transform: translateY(3px);
  }
}

@media (max-width: 760px) {
  .hero {
    min-height: 76svh;
  }

  .hero__content {
    width: calc(100% - 32px);
    padding-top: 5rem;
  }

  .hero__eyebrow {
    font-size: 0.61rem;
    letter-spacing: 0.11em;
  }

  .hero__typing {
    max-width: 100%;
    min-height: 3.8rem;
    font-size: clamp(1.35rem, 6vw, 2rem);
    line-height: 1.55;
  }

  .hero__side {
    display: none;
  }
}
</style>
