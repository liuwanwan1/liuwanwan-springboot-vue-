<script setup lang="ts">
import { PlayCircle } from 'lucide-vue-next';
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';

import { getErrorMessage, toArray } from '@/api/http';
import { studentApi } from '@/api/student';
import type { Exam } from '@/types';
import { formatScore, getExamTitle, statusClass, statusLabel } from '@/utils/format';

const router = useRouter();
const exams = ref<Exam[]>([]);
const loading = ref(false);
const startingId = ref<number | string | null>(null);
const error = ref('');

async function loadExams() {
  loading.value = true;
  error.value = '';
  try {
    exams.value = toArray<Exam>(await studentApi.listExams());
  } catch (err) {
    error.value = getErrorMessage(err, '考试列表加载失败');
  } finally {
    loading.value = false;
  }
}

async function startExam(exam: Exam) {
  if (!exam.id) {
    return;
  }
  startingId.value = exam.id;
  error.value = '';
  try {
    const attempt = await studentApi.startExam(exam.id);
    const attemptId = attempt.id ?? attempt.attemptId;
    await router.push(`/student/exams/${exam.id}/attempt/${attemptId}`);
  } catch (err) {
    error.value = getErrorMessage(err, '无法开始考试');
  } finally {
    startingId.value = null;
  }
}

onMounted(loadExams);
</script>

<template>
  <div class="page-stack">
    <section class="page-header">
      <div>
        <h1>我的考试</h1>
        <p>选择已发布考试并进入答题。</p>
      </div>
      <button class="secondary-button" type="button" @click="loadExams">刷新</button>
    </section>

    <div v-if="error" class="alert">{{ error }}</div>
    <div v-if="loading" class="loading-state">正在加载考试...</div>
    <div v-else-if="!exams.length" class="empty-state">暂无可参加考试</div>

    <section v-else class="exam-card-grid">
      <article v-for="exam in exams" :key="exam.id" class="panel exam-card">
        <div class="panel-body">
          <div class="toolbar">
            <h2>{{ getExamTitle(exam) }}</h2>
            <span :class="statusClass(exam.status)">{{ statusLabel(exam.status) }}</span>
          </div>
          <p class="muted">{{ exam.description || '暂无考试说明' }}</p>
          <div class="meta-grid">
            <span>{{ exam.durationMinutes ?? exam.duration }} 分钟</span>
            <span>{{ exam.questionCount ?? 0 }} 题</span>
            <span>{{ formatScore(exam.totalScore) }} 分</span>
          </div>
        </div>
        <div class="panel-footer">
          <button class="primary-button" type="button" :disabled="startingId === exam.id" @click="startExam(exam)">
            <PlayCircle :size="18" />
            <span>{{ startingId === exam.id ? '正在进入' : '开始考试' }}</span>
          </button>
        </div>
      </article>
    </section>
  </div>
</template>
