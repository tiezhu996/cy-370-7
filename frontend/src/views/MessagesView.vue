<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { ElMessage } from "element-plus";
import {
  fetchMessages,
  fetchUnreadCount,
  markAsRead,
  markAllAsRead,
} from "../api/client";
import type { MessageResponse, UnreadCountResponse } from "../types";

const currentUsername = ref("zhangsan");
const activeTab = ref<string>("all");
const messages = ref<MessageResponse[]>([]);
const unreadCount = ref<UnreadCountResponse>({
  total: 0,
  announcementCount: 0,
  reminderCount: 0,
});
const loading = ref(false);

const tabs = [
  { name: "all", label: "全部" },
  { name: "ANNOUNCEMENT", label: "全馆公告" },
  { name: "REMINDER", label: "定向提醒" },
];

async function loadUnreadCount() {
  try {
    unreadCount.value = await fetchUnreadCount(currentUsername.value);
  } catch {
    // ignore
  }
}

async function loadMessages() {
  loading.value = true;
  try {
    const typeParam = activeTab.value === "all" ? undefined : activeTab.value;
    const response = await fetchMessages(currentUsername.value, typeParam, 0, 50);
    messages.value = response.content;
  } catch {
    ElMessage.error("加载消息失败");
  } finally {
    loading.value = false;
  }
}

async function handleTabChange(tab: string) {
  activeTab.value = tab;
  loadMessages();
}

async function handleMessageClick(message: MessageResponse) {
  if (!message.isRead) {
    try {
      await markAsRead(message.id, currentUsername.value);
      message.isRead = true;
      loadUnreadCount();
    } catch {
      ElMessage.error("标记已读失败");
    }
  }
}

async function handleMarkAllRead() {
  try {
    await markAllAsRead(currentUsername.value);
    messages.value.forEach((m) => (m.isRead = true));
    loadUnreadCount();
    ElMessage.success("全部标记已读");
  } catch {
    ElMessage.error("操作失败");
  }
}

function formatDate(dateStr: string) {
  const date = new Date(dateStr);
  const now = new Date();
  const diff = now.getTime() - date.getTime();
  const minutes = Math.floor(diff / 60000);
  const hours = Math.floor(diff / 3600000);
  const days = Math.floor(diff / 86400000);

  if (minutes < 1) return "刚刚";
  if (minutes < 60) return `${minutes}分钟前`;
  if (hours < 24) return `${hours}小时前`;
  if (days < 7) return `${days}天前`;

  return date.toLocaleDateString("zh-CN", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
  });
}

const badgeForTab = computed(() => (tabName: string) => {
  if (tabName === "all") return unreadCount.value.total;
  if (tabName === "ANNOUNCEMENT") return unreadCount.value.announcementCount;
  if (tabName === "REMINDER") return unreadCount.value.reminderCount;
  return 0;
});

onMounted(() => {
  loadUnreadCount();
  loadMessages();
});
</script>

<template>
  <div class="messages-container">
    <div class="messages-header">
      <div class="header-left">
        <h2>消息中心</h2>
        <span class="username-badge">当前用户：{{ currentUsername }}</span>
      </div>
      <el-button
        type="primary"
        :disabled="unreadCount.total === 0"
        @click="handleMarkAllRead"
      >
        全部标为已读
      </el-button>
    </div>

    <el-tabs
      v-model="activeTab"
      class="message-tabs"
      @tab-change="handleTabChange"
    >
      <el-tab-pane
        v-for="tab in tabs"
        :key="tab.name"
        :name="tab.name"
        :label="tab.label"
      >
        <template #label>
          <span class="tab-label">
            {{ tab.label }}
            <el-badge
              v-if="badgeForTab(tab.name) > 0"
              :value="badgeForTab(tab.name)"
              class="tab-badge"
            />
          </span>
        </template>
      </el-tab-pane>
    </el-tabs>

    <div v-loading="loading" class="message-list">
      <div
        v-for="message in messages"
        :key="message.id"
        class="message-item"
        :class="{ unread: !message.isRead }"
        @click="handleMessageClick(message)"
      >
        <div class="message-left">
          <el-tag
            :type="message.type === 'ANNOUNCEMENT' ? 'warning' : 'primary'"
            size="small"
            class="message-type"
          >
            {{ message.typeLabel }}
          </el-tag>
          <span
            v-if="!message.isRead"
            class="red-dot"
          />
        </div>
        <div class="message-content">
          <div class="message-title-row">
            <h3 class="message-title">{{ message.title }}</h3>
            <span class="message-time">{{ formatDate(message.createdAt) }}</span>
          </div>
          <p class="message-body">{{ message.content }}</p>
          <div class="message-meta">
            <span>发送人：{{ message.sender }}</span>
          </div>
        </div>
      </div>

      <div v-if="messages.length === 0 && !loading" class="empty-state">
        <el-empty description="暂无消息" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.messages-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px;
}

.messages-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h2 {
  margin: 0;
  color: var(--ink, #162329);
}

.username-badge {
  padding: 4px 12px;
  background: var(--surface, #d8eaf0);
  border-radius: 12px;
  font-size: 13px;
  color: var(--accent, #257998);
}

.message-tabs {
  margin-bottom: 20px;
}

.tab-label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.tab-badge {
  margin-left: 4px;
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.message-item {
  display: flex;
  gap: 16px;
  padding: 20px;
  background: #ffffff;
  border-radius: 12px;
  border: 1px solid var(--surface, #d8eaf0);
  cursor: pointer;
  transition: all 0.2s ease;
}

.message-item:hover {
  box-shadow: 0 4px 12px rgba(37, 121, 152, 0.1);
  border-color: var(--accent, #257998);
}

.message-item.unread {
  background: var(--paper, #eef7fa);
  border-left: 4px solid var(--accent, #257998);
}

.message-left {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  min-width: 80px;
}

.message-type {
  width: 100%;
  text-align: center;
}

.red-dot {
  width: 10px;
  height: 10px;
  background: #f56c6c;
  border-radius: 50%;
  display: inline-block;
}

.message-content {
  flex: 1;
  min-width: 0;
}

.message-title-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
  gap: 16px;
}

.message-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--ink, #162329);
  line-height: 1.4;
}

.message-item.unread .message-title {
  font-weight: 700;
}

.message-time {
  font-size: 13px;
  color: #909399;
  white-space: nowrap;
  flex-shrink: 0;
}

.message-body {
  margin: 0 0 12px 0;
  color: #606266;
  line-height: 1.6;
  font-size: 14px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.message-meta {
  font-size: 12px;
  color: #909399;
}

.empty-state {
  padding: 60px 0;
}
</style>
