import { apiClient } from './client';
import type { DecisionSupportRequestPayload, DecisionSupportResponseDto } from '../types';

export async function evaluateDecisionSupport(payload: DecisionSupportRequestPayload) {
  const response = await apiClient.post<DecisionSupportResponseDto>('/decision-support', payload);
  return response.data;
}

export async function fetchDecisionSupportHistory() {
  const response = await apiClient.get<DecisionSupportResponseDto[]>('/decision-support/history');
  return response.data;
}

export async function resetDecisionSupportHistory() {
  await apiClient.delete('/decision-support/history');
}
