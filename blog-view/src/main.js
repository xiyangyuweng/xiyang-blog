import { createPinia } from "pinia";
import { createApp } from "vue";
import {
  ElPagination,
  ElSkeleton,
  ElSkeletonItem,
} from "element-plus";
import "element-plus/theme-chalk/base.css";
import "element-plus/theme-chalk/el-message.css";
import "element-plus/theme-chalk/el-pagination.css";
import "element-plus/theme-chalk/el-skeleton.css";
import "element-plus/theme-chalk/dark/css-vars.css";
import App from "./App.vue";
import router from "./router";
import "./styles/base.scss";
import "./styles/markdown.scss";

const app = createApp(App);

app.use(createPinia());
app.use(router);
app.component("ElPagination", ElPagination);
app.component("ElSkeleton", ElSkeleton);
app.component("ElSkeletonItem", ElSkeletonItem);
app.mount("#app");
