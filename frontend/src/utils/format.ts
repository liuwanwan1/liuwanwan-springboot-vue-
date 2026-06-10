import type { Exam, ExamQuestion, Question, QuestionOption } from '@/types';

export function toNumber(value: unknown, fallback = 0): number {
  const parsed = Number(value);
  return Number.isFinite(parsed) ? parsed : fallback;
}

export function getExamTitle(exam: Exam | undefined): string {
  return exam?.title || exam?.name || '未命名考试';
}

export function getQuestionTitle(question: Question | undefined): string {
  return question?.title || question?.stem || question?.content || '未命名题目';
}

export function optionText(option: QuestionOption | string): string {
  if (typeof option === 'string') {
    return option;
  }
  return option.text || option.content || option.label || option.value || '';
}

export function questionTypeLabel(type: string | undefined): string {
  const map: Record<string, string> = {
    SINGLE: '单选题',
    SINGLE_CHOICE: '单选题',
    MULTIPLE: '多选题',
    MULTIPLE_CHOICE: '多选题',
    TRUE_FALSE: '判断题'
  };
  return map[type ?? ''] ?? '题目';
}

export function statusLabel(status: string | undefined): string {
  const map: Record<string, string> = {
    DRAFT: '草稿',
    PUBLISHED: '已发布',
    STARTED: '进行中',
    SUBMITTED: '已提交'
  };
  return map[status ?? ''] ?? status ?? '未知';
}

export function statusClass(status: string | undefined): string {
  if (status === 'PUBLISHED' || status === 'SUBMITTED') {
    return 'status-pill';
  }
  if (status === 'DRAFT' || status === 'STARTED') {
    return 'status-pill warning';
  }
  return 'status-pill neutral';
}

export function formatDateTime(value: string | undefined): string {
  if (!value) {
    return '-';
  }
  return new Intl.DateTimeFormat('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  }).format(new Date(value));
}

export function formatScore(value: unknown): string {
  return toNumber(value).toFixed(1).replace(/\.0$/, '');
}

export function getExamQuestionRows(exam: Exam | undefined): ExamQuestion[] {
  const rows = exam?.questions ?? [];
  return rows.map((item, index) => {
    const record = item as Record<string, unknown>;
    if ('question' in record || 'questionId' in record || 'sortOrder' in record) {
      return item as ExamQuestion;
    }
    const question = item as Question;
    return {
      id: question.id,
      questionId: question.id,
      score: question.score ?? 0,
      sortOrder: index + 1,
      question
    };
  });
}

export function normalizeOptions(question: Question | undefined): string[] {
  const options = question?.options ?? [];
  if (options.length) {
    return options.map(optionText).filter(Boolean);
  }
  if (question?.type === 'TRUE_FALSE') {
    return ['true', 'false'];
  }
  return [question?.optionA, question?.optionB, question?.optionC, question?.optionD].filter(Boolean) as string[];
}

export function displayAnswer(value: string): string {
  if (value === 'true') {
    return '正确';
  }
  if (value === 'false') {
    return '错误';
  }
  return value;
}
