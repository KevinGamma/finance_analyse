import { apiClient } from './client';
import type { IntradayInterval, PaperOrderPayload, PaperTradingSummaryDto } from '../types';

export async function fetchPaperTradingSummary(interval?: IntradayInterval) {
  const { data } = await apiClient.get<PaperTradingSummaryDto>('/paper-trade/summary', {
    params: interval ? { interval } : undefined
  });
  return data;
}

export async function placePaperOrder(payload: PaperOrderPayload) {
  const { data } = await apiClient.post<PaperTradingSummaryDto>('/paper-trade/orders', payload);
  return data;
}
