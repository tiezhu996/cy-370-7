<script setup lang="ts">
import { ref, reactive } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { sendMessage } from "../api/client";
import type { SendMessageRequest } from "../types";

const formRef = ref();
const form = reactive<SendMessageRequest>({
  type: "ANNOUNCEMENT",
  title: "",
  content: "",
  targetUsername: "",
  sender: "系统管理员",
});

const rules = {
  type: [{ required: true, message: "请选择消息类型", trigger: "change" }],
  title: [
    { required: true, message: "请输入消息标题", trigger: "blur" },
    { max: 200, message: "标题长度不能超过200字符", trigger: "blur" },
  ],
  content: [{ required: true, message: "请输入消息内容", trigger: "blur" }],
  targetUsername: [
    {
      required: true,
      message: "请输入目标用户名",
      trigger: "blur",
    },
  ],
};

const typeOptions = [
  { value: "ANNOUNCEMENT", label: "全馆公告" },
  { value: "REMINDER", label: "定向提醒" },
];

const presetUsers = [
  { value: "zhangsan", label: "张三 (zhangsan)" },
  { value: "lisi", label: "李四 (lisi)" },
  { value: "wangwu", label: "王五 (wangwu)" },
  { value: "zhaoliu", label: "赵六 (zhaoliu)" },
];

async function handleSubmit() {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return;

    if (form.type === "REMINDER" && !form.targetUsername?.trim()) {
      ElMessage.warning("定向提醒请输入目标用户名");
      return;
    }

    try {
      await ElMessageBox.confirm(
        `确认发送${form.type === "ANNOUNCEMENT" ? "全馆公告" : "定向提醒"}？`,
        "发送确认",
        {
          confirmButtonText: "确认发送",
          cancelButtonText: "取消",
          type: "warning",
        }
      );

      const requestData: SendMessageRequest = {
        type: form.type,
        title: form.title.trim(),
        content: form.content.trim(),
        sender: form.sender.trim(),
      };

      if (form.type === "REMINDER" && form.targetUsername) {
        requestData.targetUsername = form.targetUsername.trim();
      }

      await sendMessage(requestData);
      ElMessage.success("发送成功");
      form.title = "";
      form.content = "";
      form.targetUsername = "";
      formRef.value?.resetFields();
    } catch (error) {
      if ((error as { action?: string }).action !== "cancel") {
        ElMessage.error("发送失败");
      }
    }
  });
}

function handleReset() {
  formRef.value?.resetFields();
  form.targetUsername = "";
}
</script>

<template>
  <div class="admin-container">
    <div class="admin-header">
      <h2>消息管理</h2>
      <p class="subtitle">发送全馆公告或定向提醒给用户</p>
    </div>

    <div class="form-card">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        size="large"
      >
        <el-form-item label="消息类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio
              v-for="option in typeOptions"
              :key="option.value"
              :value="option.value"
            >
              {{ option.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="消息标题" prop="title">
          <el-input
            v-model="form.title"
            placeholder="请输入消息标题"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <el-form-item
          v-if="form.type === 'REMINDER'"
          label="目标用户"
          prop="targetUsername"
        >
          <div class="target-user-wrapper">
            <el-input
              v-model="form.targetUsername"
              placeholder="请输入目标用户名，如 zhangsan"
            />
            <div class="preset-users">
              <span class="preset-label">快捷选择：</span>
              <el-tag
                v-for="user in presetUsers"
                :key="user.value"
                class="preset-tag"
                effect="plain"
                @click="form.targetUsername = user.value"
              >
                {{ user.label }}
              </el-tag>
            </div>
          </div>
        </el-form-item>

        <el-form-item label="消息内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            placeholder="请输入消息内容"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="发送人" prop="sender">
          <el-input v-model="form.sender" placeholder="请输入发送人名称" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" @click="handleSubmit">
            发送消息
          </el-button>
          <el-button size="large" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="tips-card">
      <h3>发送说明</h3>
      <ul>
        <li><strong>全馆公告：</strong>所有用户都能看到此消息</li>
        <li><strong>定向提醒：</strong>只有指定用户才能看到此消息</li>
        <li>消息发送后，用户在「消息中心」可以查看</li>
        <li>未读消息会显示红点提示，点击即可标记为已读</li>
      </ul>
    </div>
  </div>
</template>

<style scoped>
.admin-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
}

.admin-header {
  margin-bottom: 24px;
}

.admin-header h2 {
  margin: 0 0 8px 0;
  color: var(--ink, #162329);
}

.subtitle {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.form-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 32px;
  border: 1px solid var(--surface, #d8eaf0);
  margin-bottom: 24px;
}

.target-user-wrapper {
  width: 100%;
}

.preset-users {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.preset-label {
  font-size: 13px;
  color: #909399;
}

.preset-tag {
  cursor: pointer;
  transition: all 0.2s ease;
}

.preset-tag:hover {
  background: var(--accent, #257998);
  color: #ffffff;
  border-color: var(--accent, #257998);
}

.tips-card {
  background: var(--paper, #eef7fa);
  border-radius: 12px;
  padding: 24px;
  border: 1px solid var(--surface, #d8eaf0);
}

.tips-card h3 {
  margin: 0 0 16px 0;
  color: var(--accent, #257998);
  font-size: 16px;
}

.tips-card ul {
  margin: 0;
  padding-left: 20px;
  color: #606266;
  line-height: 2;
  font-size: 14px;
}

.tips-card li strong {
  color: var(--ink, #162329);
}
</style>
