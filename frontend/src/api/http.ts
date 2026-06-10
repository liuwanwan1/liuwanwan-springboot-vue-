import axios, { type AxiosError, type AxiosResponse } from 'axios';

export const TOKEN_KEY = 'online-exam-token';
export const USER_KEY = 'online-exam-user';

export const http = axios.create({
  baseURL: '/api',
  timeout: 15000
});

http.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

http.interceptors.response.use(
  (response) => response,
  (error: AxiosError) => {
    if (error.response?.status === 401) {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
    }
    return Promise.reject(error);
  }
);

export function unwrap<T>(response: AxiosResponse<T> | AxiosResponse<{ data?: T; result?: T }>): T {
  const body = response.data as unknown;
  if (body && typeof body === 'object') {
    const record = body as Record<string, unknown>;
    if ('data' in record && record.data !== undefined) {
      return record.data as T;
    }
    if ('result' in record && record.result !== undefined) {
      return record.result as T;
    }
  }
  return body as T;
}

export function toArray<T>(payload: unknown): T[] {
  const candidate = unwrapNested(payload);
  if (Array.isArray(candidate)) {
    return candidate as T[];
  }

  if (candidate && typeof candidate === 'object') {
    const record = candidate as Record<string, unknown>;
    for (const key of ['content', 'records', 'items', 'list', 'rows']) {
      if (Array.isArray(record[key])) {
        return record[key] as T[];
      }
    }
  }

  return [];
}

export function getErrorMessage(error: unknown, fallback = '请求失败，请稍后重试'): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data as Record<string, unknown> | string | undefined;
    if (typeof data === 'string') {
      return data;
    }
    if (data) {
      const message = data.message ?? data.error ?? data.msg;
      if (typeof message === 'string') {
        return message;
      }
    }
    if (error.message) {
      return error.message;
    }
  }

  if (error instanceof Error) {
    return error.message;
  }

  return fallback;
}

function unwrapNested(payload: unknown): unknown {
  if (payload && typeof payload === 'object') {
    const record = payload as Record<string, unknown>;
    if ('data' in record && record.data !== undefined) {
      return unwrapNested(record.data);
    }
    if ('result' in record && record.result !== undefined) {
      return unwrapNested(record.result);
    }
  }
  return payload;
}
