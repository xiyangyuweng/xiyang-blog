import { createPinia } from "pinia";
import { createApp } from "vue";
import ElementPlus from "element-plus";
import zhCn from "element-plus/es/locale/lang/zh-cn";
import "element-plus/dist/index.css";
import "element-plus/theme-chalk/dark/css-vars.css";
import "md-editor-v3/lib/style.css";
import App from "./App.vue";
import router from "./router";
import { useAuthStore } from "./stores/auth";
import "./styles/base.scss";

const app = createApp(App);
const pinia = createPinia();

app.use(pinia);
app.use(router);
app.use(ElementPlus, { locale: zhCn });

const authStore = useAuthStore(pinia);

window.addEventListener("admin:unauthorized", () => {
  authStore.clearProfile();

  if (router.currentRoute.value.name !== "Login") {
    router.replace({
      name: "Login",
      query: { redirect: router.currentRoute.value.fullPath },
    });
  }
});

app.mount("#app");
