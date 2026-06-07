CREATE TABLE IF NOT EXISTS operation_records (
  id INT AUTO_INCREMENT PRIMARY KEY,
  module_name VARCHAR(120) NOT NULL,
  owner_name VARCHAR(80) NOT NULL,
  status VARCHAR(40) NOT NULL,
  metric VARCHAR(40) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO operation_records (module_name, owner_name, status, metric)
VALUES ('楼层座位图可视化', '运营组', 'ready', '100%');

CREATE TABLE IF NOT EXISTS messages (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  type VARCHAR(20) NOT NULL COMMENT 'ANNOUNCEMENT-公告, REMINDER-提醒',
  title VARCHAR(200) NOT NULL,
  content TEXT NOT NULL,
  target_username VARCHAR(80) DEFAULT NULL COMMENT '定向提醒的目标用户，公告为NULL',
  sender VARCHAR(80) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS user_message_status (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  message_id BIGINT NOT NULL,
  username VARCHAR(80) NOT NULL,
  is_read BOOLEAN DEFAULT FALSE,
  read_at TIMESTAMP NULL,
  UNIQUE KEY uk_message_user (message_id, username),
  FOREIGN KEY (message_id) REFERENCES messages(id) ON DELETE CASCADE
);

CREATE INDEX idx_messages_type ON messages(type);
CREATE INDEX idx_messages_created_at ON messages(created_at DESC);
CREATE INDEX idx_messages_target ON messages(target_username);
CREATE INDEX idx_user_message_status_user ON user_message_status(username, is_read);

INSERT INTO messages (type, title, content, target_username, sender) VALUES
('ANNOUNCEMENT', '系统升级通知', '本系统将于本周五22:00-24:00进行系统升级维护，期间暂停服务，给您带来不便敬请谅解。', NULL, '系统管理员'),
('ANNOUNCEMENT', '端午节开放时间调整', '端午节期间（6月10日-6月12日）图书馆开放时间调整为8:00-18:00，请合理安排您的学习时间。', NULL, '系统管理员'),
('REMINDER', '预约即将到期提醒', '您预约的三楼302号座位将于30分钟后到期，请及时续座或扫码签退。', 'zhangsan', '系统管理员'),
('REMINDER', '违约提醒', '您昨日预约的二楼215号座位未按时签到，已记违约一次，累计3次将暂停预约资格7天。', 'lisi', '系统管理员');
