<script setup lang="ts">
import { onMounted, ref, computed, watch } from "vue";
import { fetchOverview, fetchUnreadCount } from "./api/client";
import { APP_CODE, APP_NAME } from "./constants/app";
import { REQUEST_MESSAGES } from "./constants/messages";
import { routes } from "./routes";
import { createFallbackOverview } from "./state/dashboard";
import type { OverviewResponse, UnreadCountResponse } from "./types";
import FeatureStrip from "./components/FeatureStrip.vue";
import MetricGrid from "./components/MetricGrid.vue";
import OperationsTable from "./components/OperationsTable.vue";
import MessagesView from "./views/MessagesView.vue";
import MessageAdminView from "./views/MessageAdminView.vue";

const currentPath = ref(window.location.hash.slice(1) || "/");
const overview = ref<OverviewResponse>(createFallbackOverview());
const notice = ref(REQUEST_MESSAGES.overviewFallback);
const unreadCount = ref<UnreadCountResponse>({
  total: 0,
  announcementCount: 0,
  reminderCount: 0,
});
const currentUsername = ref("zhangsan");

const currentRoute = computed(() =>
  routes.find((r) => r.path === currentPath.value)
);

function navigate(path: string) {
  currentPath.value = path;
  window.location.hash = path;
}

function goHealth() {
  window.location.href = REQUEST_MESSAGES.healthPath;
}

async function loadUnreadCount() {
  try {
    unreadCount.value = await fetchUnreadCount(currentUsername.value);
  } catch {
    // ignore
  }
}

async function loadOverview() {
  try {
    overview.value = await fetchOverview();
    notice.value = "后端服务已联通，当前展示实时接口数据。";
  } catch {
    notice.value = REQUEST_MESSAGES.overviewFallback;
  }
}

watch(currentPath, (newPath) => {
  if (newPath === "/") {
    loadOverview();
  }
  if (newPath === "/messages") {
    loadUnreadCount();
  }
});

window.addEventListener("hashchange", () => {
  currentPath.value = window.location.hash.slice(1) || "/";
});

onMounted(() => {
  loadOverview();
  loadUnreadCount();
});
</script>

<template>
  <main class="app-shell">
    <header class="topbar">
      <div class="topbar-left">
        <div class="brand-info" @click="navigate('/')">
          <span class="brand-code">{{ APP_CODE }}</span>
          <h1 class="brand-title">{{ APP_NAME }}</h1>
        </div>
        <nav class="main-nav">
          <template v-for="route in routes" :key="route.path">
            <button
              class="nav-item"
              :class="{ active: currentPath === route.path }"
              @click="navigate(route.path)"
            >
              <span>{{ route.label }}</span>
              <el-badge
                v-if="
                  route.path === '/messages' && unreadCount.total > 0
                "
                :value="unreadCount.total"
                class="nav-badge"
              />
            </button>
          </template>
        </nav>
      </div>
      <div class="topbar-right">
        <span class="user-badge">用户：{{ currentUsername }}</span>
        <el-button type="primary" @click="goHealth">API Health</el-button>
      </div>
    </header>

    <section class="workspace">
      <div v-if="currentPath === '/'">
        <div class="lead-grid">
          <article class="hero-panel">
            <span class="pill">{{ notice }}</span>
            <h2>{{ overview.appName }}</h2>
            <p>{{ overview.description }}</p>
          </article>
          <MetricGrid :items="overview.kpis" />
        </div>
        <FeatureStrip :items="overview.features" />
        <section class="work-panel">
          <h2>运营任务流</h2>
          <OperationsTable :records="overview.records" />
        </section>
      </div>

      <MessagesView v-else-if="currentPath === '/messages'" />
      <MessageAdminView v-else-if="currentPath === '/message-admin'" />

      <div v-else class="empty-route">
        <el-empty description="页面开发中..." />
      </div>
    </section>
  </main>
</template>

<style scoped>
.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 22px clamp(20px, 4vw, 56px);
  background: color-mix(in srgb, #eef7fa 86%, white 14%);
  border-bottom: 1px solid color-mix(in srgb, #162329 12%, transparent);
  flex-wrap: wrap;
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 32px;
  flex-wrap: wrap;
}

.brand-info {
  cursor: pointer;
}

.brand-code {
  font-size: 12px;
  text-transform: uppercase;
  color: color-mix(in srgb, #162329 58%, #257998 42%);
}

.brand-title {
  margin: 4px 0 0;
  font-size: clamp(20px, 2.5vw, 32px);
  line-height: 1.06;
  font-weight: 800;
}

.main-nav {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.nav-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border: none;
  background: transparent;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  color: color-mix(in srgb, #162329 60%, transparent);
  cursor: pointer;
  transition: all 0.2s ease;
}

.nav-item:hover {
  background: color-mix(in srgb, #257998 10%, transparent);
  color: #162329;
}

.nav-item.active {
  background: var(--accent, #257998);
  color: #ffffff;
}

.nav-badge {
  margin-left: 4px;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-badge {
  padding: 6px 14px;
  background: var(--surface, #d8eaf0);
  border-radius: 16px;
  font-size: 13px;
  color: var(--accent, #257998);
  font-weight: 500;
}

.empty-route {
  padding: 80px 0;
}

@media (max-width: 860px) {
  .topbar {
    align-items: flex-start;
    flex-direction: column;
  }

  .topbar-left {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
}
</style>
