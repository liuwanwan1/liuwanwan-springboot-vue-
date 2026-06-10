<script setup lang="ts">
import { Edit3, Plus, Save, Trash2 } from 'lucide-vue-next';
import { computed, onMounted, reactive, ref } from 'vue';

import { getErrorMessage, toArray } from '@/api/http';
import { questionsApi } from '@/api/questions';
import type { Question } from '@/types';
import { displayAnswer, normalizeOptions, questionTypeLabel } from '@/utils/format';

type QuestionForm = {
  id: number | string | null;
  title: string;
  type: 'SINGLE' | 'MULTIPLE' | 'TRUE_FALSE';
  category: string;
  optionsText: string;
  correctText: string;
  explanation: string;
};

const questions = ref<Question[]>([]);
const loading = ref(false);
const saving = ref(false);
const error = ref('');
const success = ref('');
const form = reactive<QuestionForm>(blankForm());

const isEditing = computed(() => form.id !== null);

function blankForm(): QuestionForm {
  return {
    id: null,
    title: '',
    type: 'SINGLE',
    category: '',
    optionsText: 'A\nB\nC\nD',
    correctText: 'A',
    explanation: ''
  };
}

function splitLines(value: string): string[] {
  return value
    .split(/\r?\n|,/)
    .map((item) => item.trim())
    .filter(Boolean);
}

function resetForm() {
  Object.assign(form, blankForm());
  error.value = '';
  success.value = '';
}

function editQuestion(question: Question) {
  form.id = question.id ?? null;
  form.title = question.title ?? question.stem ?? question.content ?? '';
  form.type = (question.type as QuestionForm['type']) ?? 'SINGLE';
  form.category = String(question.category ?? '');
  form.optionsText = normalizeOptions(question).join('\n');
  form.correctText = (question.correctAnswers ?? []).join('\n');
  form.explanation = String(question.explanation ?? question.analysis ?? '');
  success.value = '';
  error.value = '';
}

function payload() {
  const isTrueFalse = form.type === 'TRUE_FALSE';
  return {
    title: form.title,
    type: form.type,
    category: form.category,
    options: isTrueFalse ? ['true', 'false'] : splitLines(form.optionsText),
    correctAnswers: isTrueFalse ? [form.correctText] : splitLines(form.correctText),
    explanation: form.explanation
  };
}

async function loadQuestions() {
  loading.value = true;
  error.value = '';
  try {
    questions.value = toArray<Question>(await questionsApi.list());
  } catch (err) {
    error.value = getErrorMessage(err, '题库加载失败');
  } finally {
    loading.value = false;
  }
}

async function saveQuestion() {
  saving.value = true;
  error.value = '';
  success.value = '';
  try {
    if (form.id) {
      await questionsApi.update(form.id, payload());
      success.value = '题目已更新';
    } else {
      await questionsApi.create(payload());
      success.value = '题目已创建';
    }
    resetForm();
    await loadQuestions();
  } catch (err) {
    error.value = getErrorMessage(err, '题目保存失败');
  } finally {
    saving.value = false;
  }
}

async function removeQuestion(question: Question) {
  if (!question.id || !window.confirm('确认删除这道题目？')) {
    return;
  }
  error.value = '';
  success.value = '';
  try {
    await questionsApi.remove(question.id);
    success.value = '题目已删除';
    await loadQuestions();
  } catch (err) {
    error.value = getErrorMessage(err, '删除失败，可能已有考试引用该题目');
  }
}

onMounted(loadQuestions);
</script>

<template>
  <div class="page-stack">
    <section class="page-header">
      <div>
        <h1>题库管理</h1>
        <p>维护单选、多选和判断题，供考试组卷时选择。</p>
      </div>
      <button class="primary-button" type="button" @click="resetForm">
        <Plus :size="18" />
        <span>新建题目</span>
      </button>
    </section>

    <div v-if="error" class="alert">{{ error }}</div>
    <div v-if="success" class="alert success-alert">{{ success }}</div>

    <section class="split-grid">
      <div class="panel">
        <div class="panel-header">
          <div class="panel-title">
            <h2>题目列表</h2>
            <p>共 {{ questions.length }} 道题</p>
          </div>
          <button class="secondary-button" type="button" @click="loadQuestions">刷新</button>
        </div>

        <div class="panel-body">
          <div v-if="loading" class="loading-state">正在加载题库...</div>
          <div v-else-if="!questions.length" class="empty-state">暂无题目</div>
          <div v-else class="table-wrap">
            <table class="data-table">
              <thead>
                <tr>
                  <th>题干</th>
                  <th>类型</th>
                  <th>分类</th>
                  <th>答案</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="question in questions" :key="question.id">
                  <td>
                    <strong class="line-clamp">{{ question.title }}</strong>
                    <small class="muted">{{ normalizeOptions(question).join(' / ') }}</small>
                  </td>
                  <td>
                    <span class="tag">{{ questionTypeLabel(question.type) }}</span>
                  </td>
                  <td>{{ question.category || '-' }}</td>
                  <td>{{ (question.correctAnswers ?? []).map(displayAnswer).join(' / ') }}</td>
                  <td>
                    <div class="row-actions">
                      <button class="icon-button" type="button" title="编辑" @click="editQuestion(question)">
                        <Edit3 :size="17" />
                      </button>
                      <button class="icon-button" type="button" title="删除" @click="removeQuestion(question)">
                        <Trash2 :size="17" />
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <form class="panel" @submit.prevent="saveQuestion">
        <div class="panel-header">
          <div class="panel-title">
            <h2>{{ isEditing ? '编辑题目' : '新建题目' }}</h2>
            <p>答案必须和选项文本完全一致。</p>
          </div>
        </div>

        <div class="panel-body form-grid">
          <div class="field full">
            <label>题干</label>
            <textarea v-model.trim="form.title" class="textarea" required />
          </div>

          <div class="field">
            <label>题型</label>
            <select v-model="form.type" class="select">
              <option value="SINGLE">单选题</option>
              <option value="MULTIPLE">多选题</option>
              <option value="TRUE_FALSE">判断题</option>
            </select>
          </div>

          <div class="field">
            <label>分类</label>
            <input v-model.trim="form.category" class="input" placeholder="例如 Java" />
          </div>

          <div v-if="form.type !== 'TRUE_FALSE'" class="field full">
            <label>选项，每行一个</label>
            <textarea v-model="form.optionsText" class="textarea" required />
          </div>

          <div class="field full">
            <label>{{ form.type === 'TRUE_FALSE' ? '正确答案' : '正确答案，每行一个' }}</label>
            <select v-if="form.type === 'TRUE_FALSE'" v-model="form.correctText" class="select">
              <option value="true">正确</option>
              <option value="false">错误</option>
            </select>
            <textarea v-else v-model="form.correctText" class="textarea" required />
          </div>

          <div class="field full">
            <label>解析</label>
            <textarea v-model.trim="form.explanation" class="textarea" />
          </div>
        </div>

        <div class="panel-footer toolbar">
          <button class="secondary-button" type="button" @click="resetForm">重置</button>
          <button class="primary-button" type="submit" :disabled="saving">
            <Save :size="18" />
            <span>{{ saving ? '保存中' : '保存题目' }}</span>
          </button>
        </div>
      </form>
    </section>
  </div>
</template>
