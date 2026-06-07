package com.generated.ldlibseat.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SendMessageRequest {

  @NotBlank(message = "消息类型不能为空")
  private String type;

  @NotBlank(message = "标题不能为空")
  @Size(max = 200, message = "标题长度不能超过200字符")
  private String title;

  @NotBlank(message = "内容不能为空")
  private String content;

  private String targetUsername;

  @NotBlank(message = "发送人不能为空")
  private String sender;

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public String getTargetUsername() {
    return targetUsername;
  }

  public void setTargetUsername(String targetUsername) {
    this.targetUsername = targetUsername;
  }

  public String getSender() {
    return sender;
  }

  public void setSender(String sender) {
    this.sender = sender;
  }
}
