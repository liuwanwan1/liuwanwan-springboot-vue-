import { http, unwrap } from './http';
import type { Question } from '@/types';

export const questionsApi = {
  async list(params?: Record<string, unknown>): Promise<unknown> {
    return unwrap(await http.get('/questions', { params }));
  },

  async get(id: number | string): Promise<Question> {
    return unwrap<Question>(await http.get(`/questions/${id}`));
  },

  async create(payload: Partial<Question>): Promise<Question> {
    return unwrap<Question>(await http.post('/questions', payload));
  },

  async update(id: number | string, payload: Partial<Question>): Promise<Question> {
    return unwrap<Question>(await http.put(`/questions/${id}`, payload));
  },

  async remove(id: number | string): Promise<void> {
    await http.delete(`/questions/${id}`);
  }
};
