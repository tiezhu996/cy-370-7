import { API_BASE_URL } from "../constants/app";
import type {
  OverviewResponse,
  MessageListResponse,
  UnreadCountResponse,
  SendMessageRequest,
} from "../types";

export async function fetchOverview(): Promise<OverviewResponse> {
  const response = await fetch(`${API_BASE_URL}/overview`, {
    headers: { Accept: "application/json" },
  });

  if (!response.ok) {
    throw new Error(`Overview request failed: ${response.status}`);
  }

  return response.json() as Promise<OverviewResponse>;
}

export async function fetchMessages(
  username: string,
  type?: string,
  page: number = 0,
  size: number = 20
): Promise<MessageListResponse> {
  const params = new URLSearchParams({
    username,
    page: String(page),
    size: String(size),
  });
  if (type) {
    params.append("type", type);
  }

  const response = await fetch(`${API_BASE_URL}/messages?${params.toString()}`, {
    headers: { Accept: "application/json" },
  });

  if (!response.ok) {
    throw new Error(`Messages request failed: ${response.status}`);
  }

  return response.json() as Promise<MessageListResponse>;
}

export async function fetchUnreadCount(
  username: string
): Promise<UnreadCountResponse> {
  const params = new URLSearchParams({ username });

  const response = await fetch(
    `${API_BASE_URL}/messages/unread-count?${params.toString()}`,
    {
      headers: { Accept: "application/json" },
    }
  );

  if (!response.ok) {
    throw new Error(`Unread count request failed: ${response.status}`);
  }

  return response.json() as Promise<UnreadCountResponse>;
}

export async function markAsRead(
  messageId: number,
  username: string
): Promise<void> {
  const params = new URLSearchParams({ username });

  const response = await fetch(
    `${API_BASE_URL}/messages/${messageId}/read?${params.toString()}`,
    {
      method: "PUT",
      headers: { Accept: "application/json" },
    }
  );

  if (!response.ok) {
    throw new Error(`Mark as read request failed: ${response.status}`);
  }
}

export async function markAllAsRead(username: string): Promise<void> {
  const params = new URLSearchParams({ username });

  const response = await fetch(
    `${API_BASE_URL}/messages/read-all?${params.toString()}`,
    {
      method: "PUT",
      headers: { Accept: "application/json" },
    }
  );

  if (!response.ok) {
    throw new Error(`Mark all as read request failed: ${response.status}`);
  }
}

export async function sendMessage(
  request: SendMessageRequest
): Promise<unknown> {
  const response = await fetch(`${API_BASE_URL}/messages`, {
    method: "POST",
    headers: {
      Accept: "application/json",
      "Content-Type": "application/json",
    },
    body: JSON.stringify(request),
  });

  if (!response.ok) {
    throw new Error(`Send message request failed: ${response.status}`);
  }

  return response.json();
}
