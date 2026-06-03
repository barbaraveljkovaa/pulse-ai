export interface QuotaResponse {
  monthlyTokenQuota: number;
  tokensConsumedInPeriod: number;
  tokensRemaining: number;
  periodStart: string;
  periodEnd: string;
  unlimited: boolean;
  planCode: string;
  overageCentsPerMillionTokens: number;
  estimatedPeriodCostUsd: number;
}

export interface UsageLogResponse {
  id: string;
  model: string | null;
  operation: string | null;
  promptTokens: number;
  completionTokens: number;
  totalTokens: number;
  estimatedCostUsd: number;
  externalRequestId: string | null;
  metadataJson: string | null;
  recordedAt: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
}

export interface UsageIngestRequest {
  model?: string;
  operation?: string;
  promptTokens?: number;
  completionTokens?: number;
  totalTokens?: number;
  externalRequestId?: string;
  metadata?: Record<string, unknown>;
  recordedAt?: string;
}

export interface AiSimulateRequest {
  prompt: string;
  model?: string;
  maxCompletionTokens?: number;
}

export interface AiSimulateResponse {
  usageLogId: string;
  model: string;
  operation: string;
  promptTokens: number;
  completionTokens: number;
  totalTokens: number;
  simulatedCompletion: string;
}

export interface AiChatRequest {
  prompt: string;
  model?: string;
  maxCompletionTokens?: number;
  openaiApiKey?: string;
  anthropicApiKey?: string;
}

export interface AiChatResponse {
  usageLogId: string;
  model: string;
  operation: string;
  promptTokens: number;
  completionTokens: number;
  totalTokens: number;
  estimatedCostUsd: number;
  completion: string;
  mode: 'live' | 'simulated';
}

export interface AiCompareRequest {
  prompt: string;
  models: string[];
  maxCompletionTokens?: number;
  openaiApiKey?: string;
  anthropicApiKey?: string;
}

export interface ModelCompareResult {
  model: string;
  mode: string;
  promptTokens: number;
  completionTokens: number;
  totalTokens: number;
  estimatedCostUsd: number;
  completionPreview: string;
}

export interface AiCompareResponse {
  prompt: string;
  planCode: string;
  overageCentsPerMillionTokens: number;
  results: ModelCompareResult[];
  cheapestModel: string | null;
}

export interface ErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
}

export interface SubscriptionPlanResponse {
  id: string;
  code: string;
  name: string;
  description: string | null;
  monthlyTokenQuota: number;
  basePriceCents: number;
  overageCentsPerMillionTokens: number;
}

export interface AdminLoginResponse {
  accessToken: string;
  tokenType: string;
  expiresAt: string;
  email: string;
}

export interface BillingSimulationResponse {
  invoiceId: string;
  applicationId: string;
  planCode: string;
  periodStart: string;
  periodEnd: string;
  tokensBilled: number;
  amountCents: number;
  currency: string;
  status: string;
  lineItems: { description: string; quantity: number; amountCents: number }[];
}

export interface LiveAnalyticsEvent {
  type: string;
  applicationId: string;
  model: string | null;
  operation: string | null;
  eventTokens: number;
  tokensConsumedInPeriod: number;
  monthlyTokenQuota: number;
  recordedAt: string;
}
