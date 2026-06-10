import { http, unwrap } from './http';
import type { LoginPayload, LoginResponse, User } from '@/types';

export const authApi = {
  async login(payload: LoginPayload): Promise<LoginResponse> {
    return unwrap<LoginResponse>(await http.post('/auth/login', payload));
  },

  async me(): Promise<User> {
    return unwrap<User>(await http.get('/auth/me'));
  }
};
