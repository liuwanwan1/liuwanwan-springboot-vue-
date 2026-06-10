<script setup lang="ts">
import { Edit3, Rocket, Save, Trash2 } from 'lucide-vue-next';
import { computed, onMounted, reactive, ref } from 'vue';

import { examsApi } from '@/api/exams';
import { getErrorMessage, toArray } from '@/api/http';
import { questionsApi } from '@/api/questions';
import type { Exam, ExamQuestion, Question } from '@/types';
import { formatScore, getExamQuestionRows, questionTypeLabel, statusClass, statusLabel, toNumber } from '@/utils/format';

type PickRow = {
  questionId: number | string;
  selected: boolean;
  score: number;
};

const exams = ref<Exam[]>([]);
const questions = ref<Question[]>([]);
const picks = ref<PickRow[]>([]);
const loading = ref(false);
const saving = ref(false);
const error = ref('');
const success = ref('');
const form = reactive({
  id: null as number | string | null,
  title: '',
  description: '',
  durationMinutes: 45
});

const selectedCount = computed(() => picks.value.filter((row) => row.selected).length);
const selectedScore = computed(() => picks.value.filter((row) => row.selected).reduce((sum, row) => sum + toNumber(row.score), 0));

function blankForm() {
  form.id = null;
  form.title = '';
  form.description = '';
  form.durationMinutes = 45;
  picks.value = questions.value.map((question) => ({
    questionId: question.id ?? '',
    selected: false,
    score: 10
  }));
  error.value = '';
  success.value = '';
}

function questionById(id: number | string | undefined): Question | undefined {
  return questions.value.find((question) => String(question.id) === String(id));
}

function asBackendId(id: number | string): number | string {
  const parsed = Number(id);
  return Number.isFinite(parsed) ? parsed : id;
}

function editExam(exam: Exam) {
  form.id = exam.id ?? null;
  form.title = exam.title ?? exam.name ?? '';
  form.description = exam.description ?? '';
  form.durationMinutes = toNumber(exam.durationMinutes ?? exam.duration, 45);
  const existing = new Map<string, ExamQuestion>();
  getExamQuestionRows(exam).forEach((row) => {
    existing.set(String(row.questionId ?? row.question?.id), row);
  });
  picks.value = questions.value.map((question) => {
    const row = existing.get(String(question.id));
    return {
      questionId: question.id ?? '',
      selected: Boolean(row),
      score: toNumber(row?.score, 10)
    };
  });
  success.value = '';
  error.value = '';
}

function payload() {
  return {
    title: form.title,
    description: form.description,
    durationMinutes: form.durationMinutes,
    questions: picks.value
      .filter((row) => row.selected)
      .map((row, index) => ({
        questionId: asBackendId(row.questionId),
        score: row.score,
        sortOrder: index + 1
      }))
  };
}

async function loadAll() {
  loading.value = true;
  error.value = '';
  try {
    const [examPayload, questionPayload] = await Promise.all([examsApi.list(), questionsApi.list()]);
    exams.value = toArray<Exam>(examPayload);
    questions.value = toArray<Question>(questionPayload);
    if (!picks.value.length) {
      blankForm();
    }
  } catch (err) {
    error.value = getErrorMessage(err, '考试数据加载失败');
  } finally {
    loading.value = false;
  }
}

async function saveExam() {
  saving.value = true;
  error.value = '';
  success.value = '';
  try {
    if (form.id) {
      await examsApi.update(form.id, payload());
      success.value = '考试已更新';
    } else {
      await examsApi.create(payload());
      success.value = '考试已创建';
    }
    await loadAll();
    blankForm();
  } catch (err) {
    error.value = getErrorMessage(err, '考试保存失败');
  } finally {
    saving.value = false;
  }
}

async function publishExam(exam: Exam) {
  if (!exam.id) {
    return;
  }
  error.value = '';
  success.value = '';
  try {
    await examsApi.publish(exam.id);
    success.value = '考试已发布';
    await loadAll();
  } catch (err) {
    error.value = getErrorMessage(err, '发布失败，请确认考试至少包含一道题');
  }
}

async function removeExam(exam: Exam) {
  if (!exam.id || !window.confirm('确认删除这场考试？')) {
    return;
  }
  error.value = '';
  success.value = '';
  try {
    await examsApi.remove(exam.id);
    success.value = '考试已删除';
    await loadAll();
    if (String(form.id) === String(exam.id)) {
      blankForm();
    }
  } catch (err) {
    error.value = getErrorMessage(err, '删除考试失败');
  }
}

onMounted(loadAll);
</script>

<template>
  <div class="page-stack">
    <section class="page-header">
      <div>
        <h1>考试管理</h1>
        <p>创建考试、从题库选题并发布给学生。</p>
      </div>
      <button class="primary-button" type="button" @click="blankForm">新建考试</button>
    </section>

    <div v-if="error" class="alert">{{ error }}</div>
    <div v-if="success" class="alert success-alert">{{ success }}</div>

    <section class="split-grid">
      <div class="panel">
        <div class="panel-header">
          <div class="panel-title">
            <h2>考试列表</h2>
            <p>共 {{ exams.length }} 场考试</p>
          </div>
          <button class="secondary-button" type="button" @click="loadAll">刷新</button>
        </div>
        <div class="panel-body">
          <div v-if="loading" class="loading-state">正在加载考试...</div>
          <div v-else-if="!exams.length" class="empty-state">暂无考试</div>
          <div v-else class="question-list">
            <article v-for="exam in exams" :key="exam.id" class="exam-row">
              <div class="toolbar">
                <div>
                  <strong>{{ exam.title || exam.name }}</strong>
                  <p class="muted">{{ exam.description || '暂无说明' }}</p>
                </div>
                <span :class="statusClass(exam.status)">{{ statusLabel(exam.status) }}</span>
              </div>
              <div class="meta-grid">
                <span>时长 {{ exam.durationMinutes ?? exam.duration }} 分钟</span>
                <span>{{ exam.questionCount ?? getExamQuestionRows(exam).length }} 题</span>
                <span>{{ formatScore(exam.totalScore) }} 分</span>
              </div>
              <div class="row-actions">
                <button class="secondary-button" type="button" @click="editExam(exam)">
                  <Edit3 :size="17" />
                  <span>编辑</span>
                </button>
                <button class="primary-button" type="button" :disabled="exam.status === 'PUBLISHED'" @click="publishExam(exam)">
                  <Rocket :size="17" />
                  <span>发布</span>
                </button>
                <button class="danger-button" type="button" @click="removeExam(exam)">
                  <Trash2 :size="17" />
                  <span>删除</span>
                </button>
              </div>
            </article>
          </div>
        </div>
      </div>

      <form class="panel" @submit.prevent="saveExam">
        <div class="panel-header">
          <div class="panel-title">
            <h2>{{ form.id ? '编辑考试' : '新建考试' }}</h2>
            <p>已选 {{ selectedCount }} 题，合计 {{ selectedScore }} 分</p>
          </div>
        </div>

        <div class="panel-body form-grid">
          <div class="field full">
            <label>考试名称</label>
            <input v-model.trim="form.title" class="input" required />
          </div>
          <div class="field">
            <label>考试时长（分钟）</label>
            <input v-model.number="form.durationMinutes" class="input" type="number" min="1" required />
          </div>
          <div class="field full">
            <label>考试说明</label>
            <textarea v-model.trim="form.description" class="textarea" />
          </div>

          <div class="field full">
            <label>选择题目</label>
            <div v-if="!questions.length" class="empty-state">题库暂无题目</div>
            <div v-else class="pick-list">
              <label v-for="row in picks" :key="row.questionId" class="pick-row">
                <input v-model="row.selected" type="checkbox" />
                <span>
                  <strong>{{ questionById(row.questionId)?.title }}</strong>
                  <small>{{ questionTypeLabel(questionById(row.questionId)?.type) }}</small>
                </span>
                <input v-model.number="row.score" class="input score-input" type="number" min="1" step="0.5" />
              </label>
            </div>
          </div>
        </div>

        <div class="panel-footer toolbar">
          <button class="secondary-button" type="button" @click="blankForm">重置</button>
          <button class="primary-button" type="submit" :disabled="saving || !selectedCount">
            <Save :size="18" />
            <span>{{ saving ? '保存中' : '保存考试' }}</span>
          </button>
        </div>
      </form>
    </section>
  </div>
</template>
