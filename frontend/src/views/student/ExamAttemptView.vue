<script setup lang="ts">
import { CheckCircle2, Send } from 'lucide-vue-next';
import { computed, onBeforeUnmount, onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { getErrorMessage } from '@/api/http';
import { studentApi } from '@/api/student';
import type { AttemptRecord, ExamQuestion, SubmitAnswer } from '@/types';
import {
  displayAnswer,
  formatScore,
  getExamQuestionRows,
  getExamTitle,
  getQuestionTitle,
  normalizeOptions,
  questionTypeLabel
} from '@/utils/format';

const route = useRoute();
const router = useRouter();
const loading = ref(false);
const submitting = ref(false);
const error = ref('');
const attempt = ref<AttemptRecord | null>(null);
const answerMap = ref<Record<string, string[]>>({});
const now = ref(Date.now());
let timer: number | undefined;

const attemptId = computed(() => String(route.params.attemptId));
const questions = computed<ExamQuestion[]>(() => getExamQuestionRows(attempt.value?.exam));
const submitted = computed(() => attempt.value?.status === 'SUBMITTED');
const remainingText = computed(() => {
  const startedAt = attempt.value?.startedAt;
  const minutes = attempt.value?.exam?.durationMinutes;
  if (!startedAt || !minutes || submitted.value) {
    return '--:--';
  }
  const end = new Date(startedAt).getTime() + minutes * 60 * 1000;
  const remaining = Math.max(0, end - now.value);
  const min = Math.floor(remaining / 60000);
  const sec = Math.floor((remaining % 60000) / 1000);
  return `${String(min).padStart(2, '0')}:${String(sec).padStart(2, '0')}`;
});

function questionId(row: ExamQuestion): string {
  return String(row.questionId ?? row.question?.id ?? row.id);
}

function isMultiple(row: ExamQuestion): boolean {
  return row.question?.type === 'MULTIPLE' || row.question?.type === 'MULTIPLE_CHOICE';
}

function isSelected(id: string, option: string): boolean {
  return answerMap.value[id]?.includes(option) ?? false;
}

function selectAnswer(row: ExamQuestion, option: string, checked: boolean) {
  const id = questionId(row);
  if (isMultiple(row)) {
    const current = new Set(answerMap.value[id] ?? []);
    if (checked) {
      current.add(option);
    } else {
      current.delete(option);
    }
    answerMap.value = { ...answerMap.value, [id]: Array.from(current) };
    return;
  }
  answerMap.value = { ...answerMap.value, [id]: [option] };
}

async function loadAttempt() {
  loading.value = true;
  error.value = '';
  try {
    attempt.value = (await studentApi.getAttempt(attemptId.value)) as AttemptRecord;
    const filled: Record<string, string[]> = {};
    attempt.value.answers?.forEach((answer) => {
      if (answer.questionId) {
        filled[String(answer.questionId)] = answer.selectedAnswers ?? [];
      }
    });
    answerMap.value = filled;
  } catch (err) {
    error.value = getErrorMessage(err, '考试加载失败');
  } finally {
    loading.value = false;
  }
}

async function submitAttempt() {
  if (!attempt.value || submitted.value) {
    return;
  }
  submitting.value = true;
  error.value = '';
  try {
    const answers: SubmitAnswer[] = questions.value.map((row) => ({
      questionId: questionId(row),
      selectedAnswers: answerMap.value[questionId(row)] ?? []
    }));
    attempt.value = (await studentApi.submitAttempt(attemptId.value, answers)) as AttemptRecord;
  } catch (err) {
    error.value = getErrorMessage(err, '提交失败');
  } finally {
    submitting.value = false;
  }
}

onMounted(async () => {
  await loadAttempt();
  timer = window.setInterval(() => {
    now.value = Date.now();
  }, 1000);
});

onBeforeUnmount(() => {
  if (timer) {
    window.clearInterval(timer);
  }
});
</script>

<template>
  <div class="page-stack">
    <section class="page-header">
      <div>
        <h1>{{ getExamTitle(attempt?.exam) }}</h1>
        <p>逐题选择答案，提交后系统会立即评分。</p>
      </div>
      <div class="timer-panel">
        <span>{{ submitted ? '已提交' : '剩余时间' }}</span>
        <strong>{{ submitted ? formatScore(attempt?.totalScore) + ' 分' : remainingText }}</strong>
      </div>
    </section>

    <div v-if="error" class="alert">{{ error }}</div>
    <div v-if="loading" class="loading-state">正在加载试卷...</div>

    <template v-else-if="attempt">
      <div v-if="submitted" class="alert success-alert">
        <CheckCircle2 :size="18" />
        已提交，得分 {{ formatScore(attempt.totalScore) }} / {{ formatScore(attempt.maxScore) }}
      </div>

      <section class="question-list">
        <article v-for="(row, index) in questions" :key="questionId(row)" class="panel">
          <div class="panel-header">
            <div class="panel-title">
              <h2>{{ index + 1 }}. {{ getQuestionTitle(row.question) }}</h2>
              <p>
                {{ questionTypeLabel(row.question?.type) }}
                <span class="tag">{{ formatScore(row.score) }} 分</span>
              </p>
            </div>
          </div>
          <div class="panel-body option-list">
            <label v-for="option in normalizeOptions(row.question)" :key="option" class="answer-option">
              <input
                :type="isMultiple(row) ? 'checkbox' : 'radio'"
                :name="`question-${questionId(row)}`"
                :checked="isSelected(questionId(row), option)"
                :disabled="submitted"
                @change="selectAnswer(row, option, ($event.target as HTMLInputElement).checked)"
              />
              <span>{{ displayAnswer(option) }}</span>
            </label>
          </div>
        </article>
      </section>

      <section v-if="submitted && attempt.answers?.length" class="panel">
        <div class="panel-header">
          <div class="panel-title">
            <h2>评分明细</h2>
            <p>展示每题答案和得分。</p>
          </div>
        </div>
        <div class="panel-body table-wrap">
          <table class="data-table">
            <thead>
              <tr>
                <th>题目</th>
                <th>你的答案</th>
                <th>正确答案</th>
                <th>得分</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="answer in attempt.answers" :key="answer.id">
                <td>{{ answer.questionTitle }}</td>
                <td>{{ (answer.selectedAnswers ?? []).map(displayAnswer).join(' / ') || '-' }}</td>
                <td>{{ (answer.correctAnswers ?? []).map(displayAnswer).join(' / ') }}</td>
                <td>{{ formatScore(answer.scoreAwarded) }} / {{ formatScore(answer.maxScore) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <div class="toolbar">
        <button class="secondary-button" type="button" @click="router.push('/student/exams')">返回考试列表</button>
        <button v-if="!submitted" class="primary-button" type="button" :disabled="submitting" @click="submitAttempt">
          <Send :size="18" />
          <span>{{ submitting ? '提交中' : '提交试卷' }}</span>
        </button>
        <button v-else class="primary-button" type="button" @click="router.push('/student/attempts')">查看成绩记录</button>
      </div>
    </template>
  </div>
</template>
