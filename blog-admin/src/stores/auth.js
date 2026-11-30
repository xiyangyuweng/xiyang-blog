import { computed, ref } from "vue";
import { defineStore } from "pinia";
import {
  getProfile,
  login as loginRequest,
  logout as logoutRequest,
} from "@/api/auth";

export const useAuthStore = defineStore("auth", () => {
  const profile = ref(null);
  const initialized = ref(false);
  const loading = ref(false);
  const isAuthenticated = computed(() => Boolean(profile.value));

  async function login(payload) {
    loading.value = true;

    try {
      const response = await loginRequest(payload);
      profile.value = response.data;
      initialized.value = true;
      return response.data;
    } finally {
      loading.value = false;
    }
  }

  async function fetchProfile() {
    if (loading.value) {
      return profile.value;
    }

    loading.value = true;

    try {
      const response = await getProfile();
      profile.value = response.data;
      return profile.value;
    } catch {
      profile.value = null;
      return null;
    } finally {
      loading.value = false;
      initialized.value = true;
    }
  }

  async function logout() {
    try {
      await logoutRequest();
    } finally {
      clearProfile();
    }
  }

  function clearProfile() {
    profile.value = null;
    initialized.value = true;
  }

  return {
    profile,
    initialized,
    loading,
    isAuthenticated,
    login,
    logout,
    fetchProfile,
    clearProfile,
  };
});
