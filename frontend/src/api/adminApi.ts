import axios from 'axios';
import type {
  AdminLoginResponse,
  BillingSimulationResponse,
  SubscriptionPlanResponse,
} from './types';

const adminClient = axios.create({
  headers: { 'Content-Type': 'application/json' },
});

export function setAdminToken(token: string | null, baseUrl = '') {
  adminClient.defaults.baseURL = baseUrl;
  if (token) {
    adminClient.defaults.headers.common.Authorization = `Bearer ${token}`;
  } else {
    delete adminClient.defaults.headers.common.Authorization;
  }
}

export async function adminLogin(
  email: string,
  password: string,
  baseUrl = '',
): Promise<AdminLoginResponse> {
  const { data } = await adminClient.post<AdminLoginResponse>('/admin/v1/auth/login', {
    email,
    password,
  }, { baseURL: baseUrl });
  return data;
}

export async function listPlans(): Promise<SubscriptionPlanResponse[]> {
  const { data } = await adminClient.get<SubscriptionPlanResponse[]>('/admin/v1/plans');
  return data;
}

export async function assignPlan(applicationId: string, planCode: string): Promise<SubscriptionPlanResponse> {
  const { data } = await adminClient.put<SubscriptionPlanResponse>(
    `/admin/v1/applications/${applicationId}/subscription`,
    { planCode },
  );
  return data;
}

export async function simulateBilling(applicationId: string): Promise<BillingSimulationResponse> {
  const { data } = await adminClient.post<BillingSimulationResponse>('/admin/v1/billing/simulate', {
    applicationId,
  });
  return data;
}
