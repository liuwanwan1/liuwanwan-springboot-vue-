import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router';

import { useAuthStore } from '@/stores/auth';

const LoginView = () => import('@/views/LoginView.vue');
const DashboardView = () => import('@/views/DashboardView.vue');
const QuestionBankView = () => import('@/views/admin/QuestionBankView.vue');
const ExamManageView = () => import('@/views/admin/ExamManageView.vue');
const StudentExamsView = () => import('@/views/student/StudentExamsView.vue');
const ExamAttemptView = () => import('@/views/student/ExamAttemptView.vue');
const AttemptHistoryView = () => import('@/views/student/AttemptHistoryView.vue');

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'login',
    component: LoginView,
    meta: { public: true }
  },
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/dashboard',
    name: 'dashboard',
    component: DashboardView,
    meta: { requiresAuth: true }
  },
  {
    path: '/admin/questions',
    name: 'admin-questions',
    component: QuestionBankView,
    meta: { requiresAuth: true, roles: ['ADMIN'] }
  },
  {
    path: '/admin/exams',
    name: 'admin-exams',
    component: ExamManageView,
    meta: { requiresAuth: true, roles: ['ADMIN'] }
  },
  {
    path: '/student/exams',
    name: 'student-exams',
    component: StudentExamsView,
    meta: { requiresAuth: true, roles: ['STUDENT'] }
  },
  {
    path: '/student/exams/:examId/attempt/:attemptId',
    name: 'student-attempt',
    component: ExamAttemptView,
    meta: { requiresAuth: true, roles: ['STUDENT'] }
  },
  {
    path: '/student/attempts',
    name: 'student-attempts',
    component: AttemptHistoryView,
    meta: { requiresAuth: true, roles: ['STUDENT'] }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach(async (to) => {
  const auth = useAuthStore();
  auth.restore();

  if (to.meta.public) {
    return auth.isAuthenticated ? { name: 'dashboard' } : true;
  }

  if (to.meta.requiresAuth && !auth.isAuthenticated) {
    return { name: 'login', query: { redirect: to.fullPath } };
  }

  if (auth.isAuthenticated && !auth.user && !auth.bootstrapped) {
    try {
      await auth.fetchMe();
    } catch {
      auth.logout();
      return { name: 'login', query: { redirect: to.fullPath } };
    }
  }

  const allowedRoles = to.meta.roles as string[] | undefined;
  if (allowedRoles?.length && !allowedRoles.includes(auth.role)) {
    return { name: 'dashboard' };
  }

  return true;
});

export default router;
