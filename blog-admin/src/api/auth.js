import http from "./request";

export function encodeForm(data = {}) {
  const params = new URLSearchParams();

  Object.entries(data).forEach(([key, value]) => {
    if (value !== undefined && value !== null) {
      params.append(key, String(value));
    }
  });

  return params;
}

export function loginWithPassword(payload) {
  return {
    data: encodeForm(payload),
    headers: {
      "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8",
    },
  };
}

export async function login(payload) {
  const request = loginWithPassword(payload);
  return http.post("/admin/login", request.data, {
    headers: request.headers,
  });
}

export async function logout() {
  return http.post("/admin/logout");
}

export async function getProfile() {
  return http.get("/admin/profile", { silent: true });
}

export async function updatePassword(originalPassword, newPassword) {
  return http.post(
    "/admin/profile/password",
    encodeForm({ originalPassword, newPassword }),
    {
      headers: {
        "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8",
      },
    },
  );
}

export function getCaptchaUrl() {
  return `/common/kaptcha?t=${Date.now()}`;
}
