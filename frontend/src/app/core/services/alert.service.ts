import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { ApiService } from './api.service';
import {
  AlertRule,
  AlertRuleCreateRequest,
  AlertRuleUpdateRequest,
  AlertInstance,
  AlertSilence,
  AlertSilenceCreateRequest,
  AlertStats
} from '../models/alert.model';

@Injectable({
  providedIn: 'root'
})
export class AlertService {
  private rulesUrl = '/alerts/rules';
  private instancesUrl = '/alerts/instances';
  private silencesUrl = '/alerts/silences';

  constructor(private api: ApiService) {}

  // Alert Rules
  getRules(source?: string, severity?: string): Observable<AlertRule[]> {
    const params: any = {};
    if (source) params.source = source;
    if (severity) params.severity = severity;
    return this.api.get<AlertRule[]>(this.rulesUrl, params).pipe(map(res => res.data || []));
  }

  getRule(id: string): Observable<AlertRule> {
    return this.api.get<AlertRule>(`${this.rulesUrl}/${id}`).pipe(map(res => res.data!));
  }

  createRule(request: AlertRuleCreateRequest): Observable<AlertRule> {
    return this.api.post<AlertRule>(this.rulesUrl, request).pipe(map(res => res.data!));
  }

  updateRule(id: string, request: AlertRuleUpdateRequest): Observable<AlertRule> {
    return this.api.put<AlertRule>(`${this.rulesUrl}/${id}`, request).pipe(map(res => res.data!));
  }

  deleteRule(id: string): Observable<void> {
    return this.api.delete<void>(`${this.rulesUrl}/${id}`).pipe(map(res => res.data!));
  }

  toggleRule(id: string): Observable<AlertRule> {
    return this.api.post<AlertRule>(`${this.rulesUrl}/${id}/toggle`, {}).pipe(map(res => res.data!));
  }

  // Alert Instances
  getInstances(params?: { status?: string; statuses?: string[]; ruleId?: string }): Observable<AlertInstance[]> {
    const queryParams: any = {};
    if (params?.status) queryParams.status = params.status;
    if (params?.statuses) queryParams.statuses = params.statuses;
    if (params?.ruleId) queryParams.ruleId = params.ruleId;
    return this.api.get<AlertInstance[]>(this.instancesUrl, queryParams).pipe(map(res => res.data || []));
  }

  getInstance(id: string): Observable<AlertInstance> {
    return this.api.get<AlertInstance>(`${this.instancesUrl}/${id}`).pipe(map(res => res.data!));
  }

  acknowledgeInstance(id: string): Observable<AlertInstance> {
    return this.api.post<AlertInstance>(`${this.instancesUrl}/${id}/acknowledge`, {}).pipe(map(res => res.data!));
  }

  resolveInstance(id: string): Observable<AlertInstance> {
    return this.api.post<AlertInstance>(`${this.instancesUrl}/${id}/resolve`, {}).pipe(map(res => res.data!));
  }

  silenceInstance(id: string): Observable<AlertInstance> {
    return this.api.post<AlertInstance>(`${this.instancesUrl}/${id}/silence`, {}).pipe(map(res => res.data!));
  }

  getStats(): Observable<AlertStats> {
    return this.api.get<AlertStats>(`${this.instancesUrl}/stats`).pipe(map(res => res.data!));
  }

  // Alert Silences
  getSilences(activeOnly?: boolean): Observable<AlertSilence[]> {
    const params: any = {};
    if (activeOnly) params.activeOnly = 'true';
    return this.api.get<AlertSilence[]>(this.silencesUrl, params).pipe(map(res => res.data || []));
  }

  getSilence(id: string): Observable<AlertSilence> {
    return this.api.get<AlertSilence>(`${this.silencesUrl}/${id}`).pipe(map(res => res.data!));
  }

  createSilence(request: AlertSilenceCreateRequest): Observable<AlertSilence> {
    return this.api.post<AlertSilence>(this.silencesUrl, request).pipe(map(res => res.data!));
  }

  deleteSilence(id: string): Observable<void> {
    return this.api.delete<void>(`${this.silencesUrl}/${id}`).pipe(map(res => res.data!));
  }

  expireSilence(id: string): Observable<AlertSilence> {
    return this.api.post<AlertSilence>(`${this.silencesUrl}/${id}/expire`, {}).pipe(map(res => res.data!));
  }
}
