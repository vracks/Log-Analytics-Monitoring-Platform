export interface NotificationChannel {
  id: string;
  name: string;
  type: string;
  config: Record<string, any>;
  isDefault: boolean;
  enabled: boolean;
  createdBy: string;
  createdAt: string;
  updatedAt: string;
}

export interface NotificationChannelCreateRequest {
  name: string;
  type: string;
  config: Record<string, any>;
  isDefault?: boolean;
  enabled?: boolean;
}

export interface NotificationChannelUpdateRequest {
  name?: string;
  type?: string;
  config?: Record<string, any>;
  isDefault?: boolean;
  enabled?: boolean;
}

export interface NotificationHistory {
  id: string;
  alertInstanceId: string;
  channelId: string;
  channelType: string;
  channelName: string;
  status: string;
  errorMessage: string | null;
  retryCount: number;
  sentAt: string | null;
  createdAt: string;
}

export interface TestNotificationRequest {
  channelId: string;
  message?: string;
}
