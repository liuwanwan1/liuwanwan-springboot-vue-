import { defineStore } from 'pinia';

import { authApi } from '@/api/auth';
import { TOKEN_KEY, USER_KEY } from '@/api/http';
import type { LoginPayload, User } from '@/types';

interface AuthState {
  token: string;
  user: User | null;
  bootstrapped: boolean;
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: localStorage.getItem(TOKEN_KEY) ?? '',
    user: readStoredUser(),
    bootstrapped: false
  }),

  getters: {
    isAuthenticated: (state) => Boolean(state.token),
    role: (state) => state.user?.role ?? '',
    displayName: (state) => state.user?.displayName || state.user?.username || '用户'
  },

  actions: {
    async login(payload: LoginPayload) {
      const result = await authApi.login(payload);
      this.token = result.token;
      this.user = result.user;
      localStorage.setItem(TOKEN_KEY, result.token);
      localStorage.setItem(USER_KEY, JSON.stringify(result.user));
      return result.user;
    },

    async fetchMe() {
      const user = await authApi.me();
      this.user = user;
      this.bootstrapped = true;
      localStorage.setItem(USER_KEY, JSON.stringify(user));
      return user;
    },

    restore() {
      this.token = localStorage.getItem(TOKEN_KEY) ?? '';
      this.user = readStoredUser();
    },

    logout() {
      this.token = '';
      this.user = null;
      this.bootstrapped = false;
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
    }
  }
});

function readStoredUser(): User | null {
  const raw = localStorage.getItem(USER_KEY);
  if (!raw) {
    return null;
  }

  try {
    return JSON.parse(raw) as User;
  } catch {
    localStorage.removeItem(USER_KEY);
    return null;
  }
}
