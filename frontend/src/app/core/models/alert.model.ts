export interface AlertRule {
  id: string;
  name: string;
  description: string;
  type: string;
  source: string;
  query: string;
  condition: Record<string, any>;
  severity: string;
  notificationChannels: string[];
  labels: Record<string, string>;
  annotations: Record<string, string>;
  enabled: boolean;
  cooldownMinutes: number;
  evaluationIntervalSeconds: number;
  forDurationSeconds: number;
  createdBy: string;
  createdAt: string;
  updatedAt: string;
  firingCount: number;
}

export interface AlertRuleCreateRequest {
  name: string;
  description?: string;
  type: string;
  source: string;
  query: string;
  condition: Record<string, any>;
  severity: string;
  notificationChannels?: string[];
  labels?: Record<string, string>;
  annotations?: Record<string, string>;
  enabled?: boolean;
  cooldownMinutes?: number;
  evaluationIntervalSeconds?: number;
  forDurationSeconds?: number;
}

export interface AlertRuleUpdateRequest {
  name?: string;
  description?: string;
  type?: string;
  source?: string;
  query?: string;
  condition?: Record<string, any>;
  severity?: string;
  notificationChannels?: string[];
  labels?: Record<string, string>;
  annotations?: Record<string, string>;
  enabled?: boolean;
  cooldownMinutes?: number;
  evaluationIntervalSeconds?: number;
  forDurationSeconds?: number;
}

export interface AlertInstance {
  id: string;
  ruleId: string;
  fingerprint: string;
  status: string;
  severity: string;
  triggeredAt: string;
  resolvedAt: string | null;
  acknowledgedAt: string | null;
  acknowledgedBy: string | null;
  value: number | null;
  labels: Record<string, string>;
  annotations: Record<string, string>;
  createdAt: string;
  ruleName: string;
}

export interface AlertSilence {
  id: string;
  matchers: Array<Record<string, string>>;
  startsAt: string;
  endsAt: string;
  comment: string;
  createdBy: string;
  createdAt: string;
  status: string;
}

export interface AlertSilenceCreateRequest {
  matchers: Array<Record<string, string>>;
  startsAt: string;
  endsAt: string;
  comment?: string;
}

export interface AlertStats {
  firingCount: number;
  resolvedCount: number;
  silencedCount: number;
  acknowledgedCount: number;
  totalRules: number;
  enabledRules: number;
}
