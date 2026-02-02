export interface MetricsQueryRequest {
  query: string;
  time?: string;
  start?: string;
  end?: string;
  step?: string;
  timeout?: number;
}

export interface MetricsQueryResponse {
  status: string;
  resultType?: string;
  result?: MetricResult[];
  error?: string;
  errorType?: string;
  warnings?: string[];
}

export interface MetricResult {
  metric: Record<string, string>;
  value?: [number, string];
  values?: [number, string][];
}

export interface LabelValuesResponse {
  status: string;
  data?: string[];
  error?: string;
  errorType?: string;
}

export interface TargetsResponse {
  status: string;
  data?: TargetsData;
  error?: string;
  errorType?: string;
}

export interface TargetsData {
  activeTargets: ActiveTarget[];
  droppedTargets: DroppedTarget[];
}

export interface ActiveTarget {
  discoveredLabels: Record<string, string>;
  labels: Record<string, string>;
  scrapePool: string;
  scrapeUrl: string;
  globalUrl: string;
  lastError: string;
  lastScrape: string;
  lastScrapeDuration: number;
  health: string;
  scrapeInterval?: number;
  scrapeTimeout?: number;
}

export interface DroppedTarget {
  discoveredLabels: Record<string, string>;
}

export interface TimeSeriesData {
  labels: Record<string, string>;
  dataPoints: DataPoint[];
}

export interface DataPoint {
  timestamp: number;
  value: number;
}
