import { apiClient } from './client';
import type {
  AiChatRequest,
  AiChatResponse,
  AiCompareRequest,
  AiCompareResponse,
  AiSimulateRequest,
  AiSimulateResponse,
  PageResponse,
  QuotaResponse,
  SubscriptionPlanResponse,
  UsageIngestRequest,
  UsageLogResponse,
} from './types';

export async function fetchSubscription(): Promise<SubscriptionPlanResponse> {
  const { data } = await apiClient.get<SubscriptionPlanResponse>('/api/v1/subscription');
  return data;
}

export async function fetchQuota(): Promise<QuotaResponse> {
  const { data } = await apiClient.get<QuotaResponse>('/api/v1/quota');
  return data;
}

export async function fetchUsageLogs(
  page = 0,
  size = 50,
): Promise<PageResponse<UsageLogResponse>> {
  const { data } = await apiClient.get<PageResponse<UsageLogResponse>>('/api/v1/usage/logs', {
    params: { page, size, sort: 'recordedAt,desc' },
  });
  return data;
}

export async function ingestUsage(body: UsageIngestRequest): Promise<UsageLogResponse> {
  const { data } = await apiClient.post<UsageLogResponse>('/api/v1/usage/events', body);
  return data;
}

export async function simulateAi(body: AiSimulateRequest): Promise<AiSimulateResponse> {
  const { data } = await apiClient.post<AiSimulateResponse>('/api/v1/ai/simulate', body);
  return data;
}

export async function chatAi(body: AiChatRequest): Promise<AiChatResponse> {
  const { data } = await apiClient.post<AiChatResponse>('/api/v1/ai/chat', body);
  return data;
}

export async function compareModels(body: AiCompareRequest): Promise<AiCompareResponse> {
  const { data } = await apiClient.post<AiCompareResponse>('/api/v1/ai/compare', body);
  return data;
}
