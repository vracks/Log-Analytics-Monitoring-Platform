import { Injectable } from '@angular/core';
import { Observable, map, catchError, of } from 'rxjs';
import { ApiService } from './api.service';
import {
  Dashboard,
  DashboardCreateRequest,
  DashboardUpdateRequest,
  Widget,
  WidgetCreateRequest,
  WidgetUpdateRequest
} from '../models/dashboard.model';

@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  private dashboardsPath = '/dashboards';
  private widgetsPath = '/widgets';

  constructor(private api: ApiService) {}

  // ==================== Dashboard Operations ====================

  /**
   * Get all accessible dashboards
   */
  getDashboards(search?: string): Observable<Dashboard[]> {
    const params: Record<string, any> = {};
    if (search) params['search'] = search;

    return this.api.get<Dashboard[]>(this.dashboardsPath, params).pipe(
      map(response => response.data || []),
      catchError(error => {
        console.error('Get dashboards failed:', error);
        return of([]);
      })
    );
  }

  /**
   * Get a dashboard by ID
   */
  getDashboardById(id: string): Observable<Dashboard | null> {
    return this.api.get<Dashboard>(`${this.dashboardsPath}/${id}`).pipe(
      map(response => response.data || null),
      catchError(error => {
        console.error('Get dashboard failed:', error);
        return of(null);
      })
    );
  }

  /**
   * Get a dashboard by slug
   */
  getDashboardBySlug(slug: string): Observable<Dashboard | null> {
    return this.api.get<Dashboard>(`${this.dashboardsPath}/slug/${slug}`).pipe(
      map(response => response.data || null),
      catchError(error => {
        console.error('Get dashboard by slug failed:', error);
        return of(null);
      })
    );
  }

  /**
   * Create a new dashboard
   */
  createDashboard(request: DashboardCreateRequest): Observable<Dashboard | null> {
    return this.api.post<Dashboard>(this.dashboardsPath, request).pipe(
      map(response => response.data || null),
      catchError(error => {
        console.error('Create dashboard failed:', error);
        return of(null);
      })
    );
  }

  /**
   * Update a dashboard
   */
  updateDashboard(id: string, request: DashboardUpdateRequest): Observable<Dashboard | null> {
    return this.api.put<Dashboard>(`${this.dashboardsPath}/${id}`, request).pipe(
      map(response => response.data || null),
      catchError(error => {
        console.error('Update dashboard failed:', error);
        return of(null);
      })
    );
  }

  /**
   * Delete a dashboard
   */
  deleteDashboard(id: string): Observable<boolean> {
    return this.api.delete<void>(`${this.dashboardsPath}/${id}`).pipe(
      map(() => true),
      catchError(error => {
        console.error('Delete dashboard failed:', error);
        return of(false);
      })
    );
  }

  /**
   * Toggle dashboard star
   */
  toggleStar(id: string): Observable<Dashboard | null> {
    return this.api.post<Dashboard>(`${this.dashboardsPath}/${id}/star`, {}).pipe(
      map(response => response.data || null),
      catchError(error => {
        console.error('Toggle star failed:', error);
        return of(null);
      })
    );
  }

  // ==================== Widget Operations ====================

  /**
   * Get widgets for a dashboard
   */
  getWidgets(dashboardId: string): Observable<Widget[]> {
    return this.api.get<Widget[]>(this.widgetsPath, { dashboardId }).pipe(
      map(response => response.data || []),
      catchError(error => {
        console.error('Get widgets failed:', error);
        return of([]);
      })
    );
  }

  /**
   * Get a widget by ID
   */
  getWidgetById(id: string): Observable<Widget | null> {
    return this.api.get<Widget>(`${this.widgetsPath}/${id}`).pipe(
      map(response => response.data || null),
      catchError(error => {
        console.error('Get widget failed:', error);
        return of(null);
      })
    );
  }

  /**
   * Create a new widget
   */
  createWidget(request: WidgetCreateRequest): Observable<Widget | null> {
    return this.api.post<Widget>(this.widgetsPath, request).pipe(
      map(response => response.data || null),
      catchError(error => {
        console.error('Create widget failed:', error);
        return of(null);
      })
    );
  }

  /**
   * Update a widget
   */
  updateWidget(id: string, request: WidgetUpdateRequest): Observable<Widget | null> {
    return this.api.put<Widget>(`${this.widgetsPath}/${id}`, request).pipe(
      map(response => response.data || null),
      catchError(error => {
        console.error('Update widget failed:', error);
        return of(null);
      })
    );
  }

  /**
   * Delete a widget
   */
  deleteWidget(id: string): Observable<boolean> {
    return this.api.delete<void>(`${this.widgetsPath}/${id}`).pipe(
      map(() => true),
      catchError(error => {
        console.error('Delete widget failed:', error);
        return of(false);
      })
    );
  }
}
