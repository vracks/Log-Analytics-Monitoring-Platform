export interface TraceSearchResponse {
  traces: TraceDto[];
  total: number;
}

export interface TraceDto {
  traceID: string;
  spans: SpanDto[];
  processes: Record<string, ProcessDto>;
  spanCount: number;
  serviceCount: number;
  duration: number;
  rootServiceName: string;
  rootOperationName: string;
  startTime: number;
}

export interface SpanDto {
  traceID: string;
  spanID: string;
  parentSpanID: string;
  operationName: string;
  serviceName: string;
  startTime: number;
  duration: number;
  status: string;
  tags: Record<string, any>;
  logs: LogEntry[];
  references: SpanReference[];
  processID: string;
}

export interface ProcessDto {
  serviceName: string;
  tags: KeyValue[];
}

export interface LogEntry {
  timestamp: number;
  fields: KeyValue[];
}

export interface SpanReference {
  refType: string;
  traceID: string;
  spanID: string;
}

export interface KeyValue {
  key: string;
  type: string;
  value: any;
}

export interface ServiceDto {
  id: string;
  name: string;
  displayName: string;
  description: string;
  owner: string;
  team: string;
  tags: Record<string, string>;
  metadata: Record<string, string>;
  firstSeenAt: string;
  lastSeenAt: string;
}

export interface ServiceOperationDto {
  id: string;
  serviceId: string;
  name: string;
  spanKind: string;
  firstSeenAt: string;
  lastSeenAt: string;
}
