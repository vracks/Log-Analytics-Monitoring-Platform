import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse } from './log.service';

export interface SavedSearch {
  id: string;
  name: string;
  description?: string;
  source: string;
  query: Record<string, any>;
  filters?: Record<string, any>;
  timeRange?: Record<string, any>;
  isPublic?: boolean;
  isPinned?: boolean;
  useCount?: number;
  createdBy?: string;
  createdAt: string;
  updatedAt: string;
}

export interface SavedSearchFilters {
  levels?: string[];
  services?: string[];
  hosts?: string[];
}

export interface CreateSavedSearchRequest {
  name: string;
  description?: string;
  source: string;
  query: Record<string, any>;
  filters?: Record<string, any>;
  timeRange?: Record<string, any>;
  isPublic?: boolean;
  isPinned?: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class SavedSearchService {
  private apiUrl = `${environment.apiUrl}/saved-searches`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<SavedSearch[]> {
    return this.http.get<ApiResponse<SavedSearch[]>>(this.apiUrl)
      .pipe(map(response => response.data || []));
  }

  getById(id: string): Observable<SavedSearch> {
    return this.http.get<ApiResponse<SavedSearch>>(`${this.apiUrl}/${id}`)
      .pipe(map(response => response.data!));
  }

  create(request: CreateSavedSearchRequest): Observable<SavedSearch> {
    return this.http.post<ApiResponse<SavedSearch>>(this.apiUrl, request)
      .pipe(map(response => response.data!));
  }

  update(id: string, request: CreateSavedSearchRequest): Observable<SavedSearch> {
    return this.http.put<ApiResponse<SavedSearch>>(`${this.apiUrl}/${id}`, request)
      .pipe(map(response => response.data!));
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
