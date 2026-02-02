export interface Dashboard {
  id: string;
  name: string;
  description?: string;
  slug?: string;
  layout?: Record<string, any>[];
  variables?: Record<string, any>[];
  timeRange?: TimeRange;
  refreshInterval?: number;
  tags?: string[];
  isPublic?: boolean;
  isStarred?: boolean;
  version?: number;
  folderId?: string;
  createdBy?: string;
  createdAt?: string;
  updatedAt?: string;
  widgets?: Widget[];
  widgetCount?: number;
}

export interface DashboardCreateRequest {
  name: string;
  description?: string;
  slug?: string;
  layout?: Record<string, any>[];
  variables?: Record<string, any>[];
  timeRange?: TimeRange;
  refreshInterval?: number;
  tags?: string[];
  isPublic?: boolean;
  folderId?: string;
}

export interface DashboardUpdateRequest {
  name?: string;
  description?: string;
  slug?: string;
  layout?: Record<string, any>[];
  variables?: Record<string, any>[];
  timeRange?: TimeRange;
  refreshInterval?: number;
  tags?: string[];
  isPublic?: boolean;
  isStarred?: boolean;
  folderId?: string;
}

export interface Widget {
  id: string;
  dashboardId: string;
  type: string;
  title?: string;
  description?: string;
  config: Record<string, any>;
  position: WidgetPosition;
  dataSource: 'logs' | 'metrics' | 'traces' | 'static';
  query?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface WidgetCreateRequest {
  dashboardId: string;
  type: string;
  title?: string;
  description?: string;
  config: Record<string, any>;
  position: WidgetPosition;
  dataSource: 'logs' | 'metrics' | 'traces' | 'static';
  query?: string;
}

export interface WidgetUpdateRequest {
  type?: string;
  title?: string;
  description?: string;
  config?: Record<string, any>;
  position?: WidgetPosition;
  dataSource?: string;
  query?: string;
}

export interface WidgetPosition {
  x: number;
  y: number;
  w: number;
  h: number;
  size?: string;
}

export interface TimeRange {
  from: string;
  to: string;
}
