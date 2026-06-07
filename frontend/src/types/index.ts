export interface FeatureItem {
  id: number;
  title: string;
  description: string;
  status: string;
  metric: string;
}

export interface KpiItem {
  label: string;
  value: string;
  trend: string;
  tone: string;
}

export interface OperationRecord {
  key: string;
  name: string;
  owner: string;
  status: string;
  metric: string;
  priority: string;
}

export interface OverviewResponse {
  appName: string;
  appCode: string;
  description: string;
  features: FeatureItem[];
  kpis: KpiItem[];
  records: OperationRecord[];
}

export interface MessageResponse {
  id: number;
  type: string;
  typeLabel: string;
  title: string;
  content: string;
  sender: string;
  createdAt: string;
  isRead: boolean;
}

export interface MessageListResponse {
  content: MessageResponse[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface UnreadCountResponse {
  total: number;
  announcementCount: number;
  reminderCount: number;
}

export interface SendMessageRequest {
  type: string;
  title: string;
  content: string;
  targetUsername?: string;
  sender: string;
}
