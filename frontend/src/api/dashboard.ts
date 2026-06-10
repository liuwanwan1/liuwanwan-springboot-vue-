import { http, unwrap } from './http';
import type { DashboardData } from '@/types';

export const dashboardApi = {
  async getDashboard(): Promise<DashboardData> {
    return unwrap<DashboardData>(await http.get('/dashboard'));
  }
};
