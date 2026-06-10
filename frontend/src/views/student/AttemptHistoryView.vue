<script setup lang="ts">
import { Eye } from 'lucide-vue-next';
import { onMounted, ref } from 'vue';

import { getErrorMessage, toArray } from '@/api/http';
import { studentApi } from '@/api/student';
import type { AttemptRecord } from '@/types';
import { displayAnswer, formatDateTime, formatScore, statusClass, statusLabel } from '@/utils/format';

const attempts = ref<AttemptRecord[]>([]);
const selected = ref<AttemptRecord | null>(null);
const loading = ref(false);
const detailLoading = ref(false);
const error = ref('');

async function loadAttempts() {
  loading.value = true;
  error.value = '';
  try {
    attempts.value = toArray<AttemptRecord>(await studentApi.listAttempts());
  } catch (err) {
    error.value = getErrorMessage(err, '成绩记录加载失败');
  } finally {
    loading.value = false;
  }
}

async function openDetail(record: AttemptRecord) {
  const id = record.id ?? record.attemptId;
  if (!id) {
    return;
  }
  detailLoading.value = true;
  error.value = '';
  try {
    selected.value = (await studentApi.getAttempt(id)) as AttemptRecord;
  } catch (err) {
    error.value = getErrorMessage(err, '成绩详情加载失败');
  } finally {
    detailLoading.value = false;
  }
}

onMounted(loadAttempts);
</script>

<template>
  <div class="page-stack">
    <section class="page-header">
      <div>
        <h1>成绩记录</h1>
        <p>查看历史答题记录、总分和每题得分。</p>
      </div>
      <button class="secondary-button" type="button" @click="loadAttempts">刷新</button>
    </section>

    <div v-if="error" class="alert">{{ error }}</div>

    <section class="split-grid">
      <div class="panel">
        <div class="panel-header">
          <div class="panel-title">
            <h2>记录列表</h2>
            <p>共 {{ attempts.length }} 条</p>
          </div>
        </div>
        <div class="panel-body">
          <div v-if="loading" class="loading-state">正在加载记录...</div>
          <div v-else-if="!attempts.length" class="empty-state">暂无成绩记录</div>
          <div v-else class="table-wrap">
            <table class="data-table">
              <thead>
                <tr>
                  <th>考试</th>
                  <th>状态</th>
                  <th>得分</th>
                  <th>提交时间</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="record in attempts" :key="record.id ?? record.attemptId">
                  <td>{{ record.examTitle || record.examName }}</td>
                  <td><span :class="statusClass(record.status)">{{ statusLabel(record.status) }}</span></td>
                  <td>{{ formatScore(record.totalScore) }} / {{ formatScore(record.maxScore) }}</td>
                  <td>{{ formatDateTime(record.submittedAt ?? record.startedAt) }}</td>
                  <td>
                    <button class="secondary-button" type="button" @click="openDetail(record)">
                      <Eye :size="17" />
                      <span>详情</span>
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <div class="panel">
        <div class="panel-header">
          <div class="panel-title">
            <h2>答题详情</h2>
            <p>{{ selected ? selected.examTitle : '选择一条记录查看' }}</p>
          </div>
        </div>
        <div class="panel-body">
          <div v-if="detailLoading" class="loading-state">正在加载详情...</div>
          <div v-else-if="!selected" class="empty-state">未选择记录</div>
          <div v-else class="page-stack">
            <div class="score-summary">
              <span>总分</span>
              <strong>{{ formatScore(selected.totalScore) }} / {{ formatScore(selected.maxScore) }}</strong>
            </div>
            <div v-if="!selected.answers?.length" class="empty-state">暂无答题明细</div>
            <div v-else class="question-list">
              <article v-for="answer in selected.answers" :key="answer.id" class="question-item">
                <div class="toolbar">
                  <strong>{{ answer.questionTitle }}</strong>
                  <span :class="answer.correct ? 'status-pill' : 'status-pill danger'">
                    {{ answer.correct ? '正确' : '错误' }}
                  </span>
                </div>
                <p class="muted">你的答案：{{ (answer.selectedAnswers ?? []).map(displayAnswer).join(' / ') || '-' }}</p>
                <p class="muted">正确答案：{{ (answer.correctAnswers ?? []).map(displayAnswer).join(' / ') }}</p>
                <p>得分：{{ formatScore(answer.scoreAwarded) }} / {{ formatScore(answer.maxScore) }}</p>
              </article>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>
