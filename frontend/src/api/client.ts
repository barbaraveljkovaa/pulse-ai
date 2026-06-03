import axios, { type AxiosError } from 'axios';
import type { ErrorResponse } from './types';

const baseURL = import.meta.env.VITE_API_BASE_URL ?? '';

export const apiClient = axios.create({
  baseURL,
  headers: { 'Content-Type': 'application/json' },
});

export function setApiKey(key: string | null) {
  if (key) {
    apiClient.defaults.headers.common['X-API-Key'] = key;
  } else {
    delete apiClient.defaults.headers.common['X-API-Key'];
  }
}

export function getApiErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const axiosError = error as AxiosError<ErrorResponse>;
    const data = axiosError.response?.data;
    if (data?.message) return data.message;
    if (axiosError.message) return axiosError.message;
  }
  if (error instanceof Error) return error.message;
  return 'An unexpected error occurred';
}
