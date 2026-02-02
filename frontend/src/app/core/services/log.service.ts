import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';

export interface LogEntry {
  id: string;
  timestamp: string;
  level: 'TRACE' | 'DEBUG' | 'INFO' | 'WARN' | 'ERROR' | 'FATAL';
  message: string;
  service: string;
  host: string;
  source?: string;
  traceId?: string;
  spanId?: string;
  logger?: string;
  thread?: string;
  exception?: string;
  attributes?: Record<string, any>;
}

export interface LogSearchRequest {
  query?: string;
  startTime?: string;
  endTime?: string;
  levels?: string[];
  services?: string[];
  hosts?: string[];
  traceId?: string;
  page?: number;
  size?: number;
  sortField?: string;
  sortOrder?: 'ASC' | 'DESC';
}

export interface HistogramBucket {
  timestamp: number;
  count: number;
}

export interface LogSearchResponse {
  logs: LogEntry[];
  total: number;
  page: number;
  size: number;
  totalPages: number;
  levelCounts: Record<string, number>;
  serviceCounts: Record<string, number>;
  histogram: HistogramBucket[];
}

export interface ApiResponse<T> {
  success: boolean;
  data?: T;
  error?: {
    code: string;
    message: string;
  };
  timestamp: string;
}

@Injectable({
  providedIn: 'root'
})
export class LogService {
  private apiUrl = `${environment.apiUrl}/logs`;

  constructor(private http: HttpClient) {}

  search(request: LogSearchRequest): Observable<LogSearchResponse> {
    return this.http.post<ApiResponse<LogSearchResponse>>(`${this.apiUrl}/search`, request)
      .pipe(map(response => response.data!));
  }

  getById(id: string): Observable<LogEntry> {
    return this.http.get<ApiResponse<LogEntry>>(`${this.apiUrl}/${id}`)
      .pipe(map(response => response.data!));
  }

  getServices(): Observable<string[]> {
    return this.http.get<ApiResponse<string[]>>(`${this.apiUrl}/services`)
      .pipe(map(response => response.data || []));
  }

  getLevels(): Observable<string[]> {
    return this.http.get<ApiResponse<string[]>>(`${this.apiUrl}/levels`)
      .pipe(map(response => response.data || []));
  }
}
