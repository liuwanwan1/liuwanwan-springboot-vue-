<script setup lang="ts">
import {
  BookOpenCheck,
  ClipboardList,
  FileQuestion,
  GraduationCap,
  LayoutDashboard,
  LogOut,
  Menu,
  Trophy,
  X
} from 'lucide-vue-next';
import { computed, ref } from 'vue';
import { RouterLink, RouterView, useRoute, useRouter } from 'vue-router';

import { useAuthStore } from '@/stores/auth';

const auth = useAuthStore();
const router = useRouter();
const route = useRoute();
const sidebarOpen = ref(false);

const navItems = computed(() => {
  const base = [
    { to: '/dashboard', label: '工作台', icon: LayoutDashboard, roles: ['ADMIN', 'STUDENT'] }
  ];

  if (auth.role === 'ADMIN') {
    base.push(
      { to: '/admin/questions', label: '题库管理', icon: FileQuestion, roles: ['ADMIN'] },
      { to: '/admin/exams', label: '考试管理', icon: ClipboardList, roles: ['ADMIN'] }
    );
  }

  if (auth.role === 'STUDENT') {
    base.push(
      { to: '/student/exams', label: '我的考试', icon: BookOpenCheck, roles: ['STUDENT'] },
      { to: '/student/attempts', label: '成绩记录', icon: Trophy, roles: ['STUDENT'] }
    );
  }

  return base;
});

const pageTitle = computed(() => {
  const active = navItems.value.find((item) => route.path.startsWith(item.to));
  return active?.label ?? '在线考试系统';
});

function logout() {
  auth.logout();
  router.replace('/login');
}
</script>

<template>
  <div class="shell">
    <aside class="sidebar" :class="{ 'sidebar-open': sidebarOpen }">
      <div class="brand">
        <div class="brand-mark">
          <GraduationCap :size="24" />
        </div>
        <div>
          <strong>在线考试系统</strong>
          <span>{{ auth.role === 'ADMIN' ? '管理员端' : '学生端' }}</span>
        </div>
      </div>

      <nav class="nav-list" aria-label="主导航">
        <RouterLink
          v-for="item in navItems"
          :key="item.to"
          class="nav-link"
          active-class="active"
          :to="item.to"
          @click="sidebarOpen = false"
        >
          <component :is="item.icon" :size="18" />
          <span>{{ item.label }}</span>
        </RouterLink>
      </nav>

      <button class="ghost-button logout-button" type="button" @click="logout">
        <LogOut :size="18" />
        <span>退出登录</span>
      </button>
    </aside>

    <div v-if="sidebarOpen" class="backdrop" @click="sidebarOpen = false" />

    <div class="main-area">
      <header class="topbar">
        <button class="icon-button mobile-only" type="button" aria-label="打开导航" @click="sidebarOpen = true">
          <Menu :size="20" />
        </button>
        <div class="topbar-title">
          <span>{{ pageTitle }}</span>
          <small>{{ auth.displayName }}</small>
        </div>
        <button class="icon-button mobile-only" type="button" aria-label="退出登录" @click="logout">
          <X :size="20" />
        </button>
      </header>

      <main class="content">
        <RouterView />
      </main>
    </div>
  </div>
</template>
