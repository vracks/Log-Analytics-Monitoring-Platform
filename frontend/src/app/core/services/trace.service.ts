import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiService } from './api.service';
import { TraceDto, TraceSearchResponse } from '../models/trace.model';

@Injectable({
  providedIn: 'root'
})
export class TraceService {

  constructor(private api: ApiService) {}

  searchTraces(params: Record<string, any>): Observable<TraceSearchResponse> {
    return this.api.get<TraceSearchResponse>('/traces/search', params).pipe(
      map(res => res.data || { traces: [], total: 0 })
    );
  }

  getTrace(traceId: string): Observable<TraceDto> {
    return this.api.get<TraceDto>(`/traces/${traceId}`).pipe(
      map(res => res.data!)
    );
  }

  getServices(): Observable<string[]> {
    return this.api.get<string[]>('/traces/services').pipe(
      map(res => res.data || [])
    );
  }

  getOperations(service: string): Observable<string[]> {
    return this.api.get<string[]>(`/traces/services/${service}/operations`).pipe(
      map(res => res.data || [])
    );
  }
}
