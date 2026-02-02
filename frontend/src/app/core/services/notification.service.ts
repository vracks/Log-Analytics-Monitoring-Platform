import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { ApiService } from './api.service';
import {
  NotificationChannel,
  NotificationChannelCreateRequest,
  NotificationChannelUpdateRequest,
  NotificationHistory,
  TestNotificationRequest
} from '../models/notification.model';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private channelsUrl = '/notification-channels';
  private historyUrl = '/notifications/history';

  constructor(private api: ApiService) {}

  // Notification Channels
  getChannels(type?: string, enabledOnly?: boolean): Observable<NotificationChannel[]> {
    const params: any = {};
    if (type) params.type = type;
    if (enabledOnly) params.enabledOnly = 'true';
    return this.api.get<NotificationChannel[]>(this.channelsUrl, params).pipe(map(res => res.data || []));
  }

  getChannel(id: string): Observable<NotificationChannel> {
    return this.api.get<NotificationChannel>(`${this.channelsUrl}/${id}`).pipe(map(res => res.data!));
  }

  createChannel(request: NotificationChannelCreateRequest): Observable<NotificationChannel> {
    return this.api.post<NotificationChannel>(this.channelsUrl, request).pipe(map(res => res.data!));
  }

  updateChannel(id: string, request: NotificationChannelUpdateRequest): Observable<NotificationChannel> {
    return this.api.put<NotificationChannel>(`${this.channelsUrl}/${id}`, request).pipe(map(res => res.data!));
  }

  deleteChannel(id: string): Observable<void> {
    return this.api.delete<void>(`${this.channelsUrl}/${id}`).pipe(map(res => res.data!));
  }

  toggleChannel(id: string): Observable<NotificationChannel> {
    return this.api.post<NotificationChannel>(`${this.channelsUrl}/${id}/toggle`, {}).pipe(map(res => res.data!));
  }

  testChannel(request: TestNotificationRequest): Observable<string> {
    return this.api.post<string>(`${this.channelsUrl}/test`, request).pipe(map(res => res.data || ''));
  }

  // Notification History
  getHistory(params?: { alertInstanceId?: string; channelId?: string; status?: string }): Observable<NotificationHistory[]> {
    const queryParams: any = {};
    if (params?.alertInstanceId) queryParams.alertInstanceId = params.alertInstanceId;
    if (params?.channelId) queryParams.channelId = params.channelId;
    if (params?.status) queryParams.status = params.status;
    return this.api.get<NotificationHistory[]>(this.historyUrl, queryParams).pipe(map(res => res.data || []));
  }

  getHistoryEntry(id: string): Observable<NotificationHistory> {
    return this.api.get<NotificationHistory>(`${this.historyUrl}/${id}`).pipe(map(res => res.data!));
  }
}
