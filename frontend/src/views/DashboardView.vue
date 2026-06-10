<script setup lang="ts">
import { BookOpenCheck, ClipboardCheck, FileQuestion, GraduationCap, Users } from 'lucide-vue-next';
import { computed, onMounted, ref } from 'vue';

import { dashboardApi } from '@/api/dashboard';
import { getErrorMessage } from '@/api/http';
import { useAuthStore } from '@/stores/auth';
import type { DashboardData } from '@/types';
import { formatScore, toNumber } from '@/utils/format';

const auth = useAuthStore();
const loading = ref(true);
const error = ref('');
const stats = ref<DashboardData>({});

const cards = computed(() => [
  { label: '用户数', value: toNumber(stats.value.users), icon: Users },
  { label: '学生数', value: toNumber(stats.value.students), icon: GraduationCap },
  { label: '题目数', value: toNumber(stats.value.questions ?? stats.value.totalQuestions), icon: FileQuestion },
  { label: '考试数', value: toNumber(stats.value.exams ?? stats.value.totalExams), icon: BookOpenCheck },
  { label: '已发布', value: toNumber(stats.value.publishedExams ?? stats.value.activeExams), icon: ClipboardCheck },
  { label: '考试记录', value: toNumber(stats.value.attempts), icon: ClipboardCheck },
  { label: '已提交', value: toNumber(stats.value.submittedAttempts ?? stats.value.completedAttempts), icon: ClipboardCheck },
  { label: '平均分', value: formatScore(stats.value.averageScore), icon: ClipboardCheck }
]);

async function load() {
  loading.value = true;
  error.value = '';
  try {
    stats.value = await dashboardApi.getDashboard();
  } catch (err) {
    error.value = getErrorMessage(err, '仪表盘数据加载失败');
  } finally {
    loading.value = false;
  }
}

onMounted(load);
</script>

<template>
  <div class="page-stack">
    <section class="page-header">
      <div>
        <h1>{{ auth.role === 'ADMIN' ? '管理工作台' : '学习工作台' }}</h1>
        <p>查看系统运行概况，快速进入题库、考试和成绩流程。</p>
      </div>
      <button class="secondary-button" type="button" @click="load">刷新</button>
    </section>

    <div v-if="loading" class="loading-state">正在加载数据...</div>
    <div v-else-if="error" class="error-state">{{ error }}</div>

    <section v-else class="stats-grid">
      <article v-for="card in cards" :key="card.label" class="stat-card">
        <component :is="card.icon" :size="22" />
        <span>{{ card.label }}</span>
        <strong>{{ card.value }}</strong>
      </article>
    </section>
  </div>
</template>
