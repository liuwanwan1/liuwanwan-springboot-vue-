import { http, unwrap } from './http';
import type { Exam } from '@/types';

export const examsApi = {
  async list(params?: Record<string, unknown>): Promise<unknown> {
    return unwrap(await http.get('/exams', { params }));
  },

  async get(id: number | string): Promise<Exam> {
    return unwrap<Exam>(await http.get(`/exams/${id}`));
  },

  async create(payload: Partial<Exam>): Promise<Exam> {
    return unwrap<Exam>(await http.post('/exams', payload));
  },

  async update(id: number | string, payload: Partial<Exam>): Promise<Exam> {
    return unwrap<Exam>(await http.put(`/exams/${id}`, payload));
  },

  async remove(id: number | string): Promise<void> {
    await http.delete(`/exams/${id}`);
  },

  async publish(id: number | string): Promise<Exam> {
    return unwrap<Exam>(await http.post(`/exams/${id}/publish`));
  }
};
