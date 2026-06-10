<script setup lang="ts">
import { GraduationCap, LogIn } from 'lucide-vue-next';
import { reactive, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { getErrorMessage } from '@/api/http';
import { useAuthStore } from '@/stores/auth';
import type { LoginPayload } from '@/types';

const auth = useAuthStore();
const route = useRoute();
const router = useRouter();
const loading = ref(false);
const error = ref('');
const form = reactive<LoginPayload>({
  username: 'admin',
  password: 'admin123'
});

const demoAccounts = [
  { label: '管理员', username: 'admin', password: 'admin123' },
  { label: '学生', username: 'student', password: 'student123' }
];

function useDemo(account: (typeof demoAccounts)[number]) {
  form.username = account.username;
  form.password = account.password;
  error.value = '';
}

async function submit() {
  loading.value = true;
  error.value = '';
  try {
    await auth.login(form);
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/dashboard';
    await router.replace(redirect);
  } catch (err) {
    error.value = getErrorMessage(err, '登录失败，请检查用户名或密码');
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <main class="login-page">
    <section class="login-panel">
      <div class="login-title">
        <div class="brand-mark">
          <GraduationCap :size="26" />
        </div>
        <div>
          <h1>在线考试系统</h1>
          <p>登录后进入题库、组卷、答题和成绩记录工作台。</p>
        </div>
      </div>

      <form class="page-stack" @submit.prevent="submit">
        <div v-if="error" class="alert">{{ error }}</div>

        <div class="field">
          <label for="username">用户名</label>
          <input id="username" v-model.trim="form.username" class="input" autocomplete="username" required />
        </div>

        <div class="field">
          <label for="password">密码</label>
          <input
            id="password"
            v-model="form.password"
            class="input"
            type="password"
            autocomplete="current-password"
            required
          />
        </div>

        <div class="toolbar">
          <div class="toolbar-left">
            <button
              v-for="account in demoAccounts"
              :key="account.username"
              class="secondary-button"
              type="button"
              @click="useDemo(account)"
            >
              {{ account.label }}
            </button>
          </div>
        </div>

        <button class="primary-button" type="submit" :disabled="loading">
          <LogIn :size="18" />
          <span>{{ loading ? '登录中' : '登录' }}</span>
        </button>
      </form>
    </section>
  </main>
</template>
