import axios from "axios";
import { ElMessage } from "element-plus";

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
  timeout: 15000,
  withCredentials: true,
  headers: {
    "X-Requested-With": "XMLHttpRequest",
  },
});

http.interceptors.response.use(
  (response) => {
    const body = response.data;

    if (
      body &&
      typeof body === "object" &&
      Object.prototype.hasOwnProperty.call(body, "resultCode")
    ) {
      if (body.resultCode !== 200) {
        const error = new Error(body.message || "请求失败");
        error.resultCode = body.resultCode;
        return Promise.reject(error);
      }
    }

    return body;
  },
  (error) => {
    const status = error.response?.status;
    const message =
      error.response?.data?.message ||
      error.message ||
      "请求失败，请稍后重试";

    if (status === 401) {
      window.dispatchEvent(new CustomEvent("admin:unauthorized"));
    }

    if (!error.config?.silent) {
      ElMessage.error(message);
    }

    return Promise.reject(error);
  },
);

export default http;
