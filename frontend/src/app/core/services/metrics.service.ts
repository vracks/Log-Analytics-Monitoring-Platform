import { Injectable } from '@angular/core';
import { Observable, map, catchError, of } from 'rxjs';
import { ApiService } from './api.service';
import {
  MetricsQueryRequest,
  MetricsQueryResponse,
  LabelValuesResponse,
  TargetsResponse
} from '../models/metrics.model';

@Injectable({
  providedIn: 'root'
})
export class MetricsService {
  private basePath = '/metrics';

  constructor(private api: ApiService) {}

  /**
   * Execute an instant PromQL query
   */
  instantQuery(query: string, time?: Date, timeout?: number): Observable<MetricsQueryResponse> {
    const request: MetricsQueryRequest = {
      query,
      time: time?.toISOString(),
      timeout
    };
    return this.api.post<MetricsQueryResponse>(`${this.basePath}/query`, request).pipe(
      map(response => response.data!),
      catchError(error => {
        console.error('Instant query failed:', error);
        return of({
          status: 'error',
          error: error.message || 'Query failed',
          errorType: 'api_error'
        });
      })
    );
  }

  /**
   * Execute a range PromQL query
   */
  rangeQuery(
    query: string,
    start: Date,
    end: Date,
    step?: string,
    timeout?: number
  ): Observable<MetricsQueryResponse> {
    const request: MetricsQueryRequest = {
      query,
      start: start.toISOString(),
      end: end.toISOString(),
      step: step || '15s',
      timeout
    };
    return this.api.post<MetricsQueryResponse>(`${this.basePath}/query_range`, request).pipe(
      map(response => response.data!),
      catchError(error => {
        console.error('Range query failed:', error);
        return of({
          status: 'error',
          error: error.message || 'Query failed',
          errorType: 'api_error'
        });
      })
    );
  }

  /**
   * Get available label names
   */
  getLabels(start?: Date, end?: Date): Observable<LabelValuesResponse> {
    const params: Record<string, any> = {};
    if (start) params['start'] = start.toISOString();
    if (end) params['end'] = end.toISOString();

    return this.api.get<LabelValuesResponse>(`${this.basePath}/labels`, params).pipe(
      map(response => response.data!),
      catchError(error => {
        console.error('Get labels failed:', error);
        return of({
          status: 'error',
          error: error.message || 'Failed to get labels',
          errorType: 'api_error'
        });
      })
    );
  }

  /**
   * Get values for a specific label
   */
  getLabelValues(labelName: string, start?: Date, end?: Date): Observable<LabelValuesResponse> {
    const params: Record<string, any> = {};
    if (start) params['start'] = start.toISOString();
    if (end) params['end'] = end.toISOString();

    return this.api.get<LabelValuesResponse>(`${this.basePath}/label/${labelName}/values`, params).pipe(
      map(response => response.data!),
      catchError(error => {
        console.error('Get label values failed:', error);
        return of({
          status: 'error',
          error: error.message || 'Failed to get label values',
          errorType: 'api_error'
        });
      })
    );
  }

  /**
   * Get metric series
   */
  getSeries(match: string[], start?: Date, end?: Date): Observable<MetricsQueryResponse> {
    const params: Record<string, any> = { 'match[]': match };
    if (start) params['start'] = start.toISOString();
    if (end) params['end'] = end.toISOString();

    return this.api.get<MetricsQueryResponse>(`${this.basePath}/series`, params).pipe(
      map(response => response.data!),
      catchError(error => {
        console.error('Get series failed:', error);
        return of({
          status: 'error',
          error: error.message || 'Failed to get series',
          errorType: 'api_error'
        });
      })
    );
  }

  /**
   * Get scrape targets
   */
  getTargets(state?: string): Observable<TargetsResponse> {
    const params: Record<string, any> = {};
    if (state) params['state'] = state;

    return this.api.get<TargetsResponse>(`${this.basePath}/targets`, params).pipe(
      map(response => response.data!),
      catchError(error => {
        console.error('Get targets failed:', error);
        return of({
          status: 'error',
          error: error.message || 'Failed to get targets',
          errorType: 'api_error'
        });
      })
    );
  }

  /**
   * Helper to calculate time range based on shorthand
   */
  getTimeRange(range: string): { start: Date; end: Date; step: string } {
    const end = new Date();
    const start = new Date();
    let step = '15s';

    switch (range) {
      case '15m':
        start.setMinutes(start.getMinutes() - 15);
        step = '15s';
        break;
      case '1h':
        start.setHours(start.getHours() - 1);
        step = '30s';
        break;
      case '6h':
        start.setHours(start.getHours() - 6);
        step = '2m';
        break;
      case '24h':
        start.setHours(start.getHours() - 24);
        step = '5m';
        break;
      case '7d':
        start.setDate(start.getDate() - 7);
        step = '30m';
        break;
      default:
        start.setHours(start.getHours() - 1);
        step = '30s';
    }

    return { start, end, step };
  }
}
