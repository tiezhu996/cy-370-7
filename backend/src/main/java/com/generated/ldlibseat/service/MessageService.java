package com.generated.ldlibseat.service;

import com.generated.ldlibseat.entity.Message;
import com.generated.ldlibseat.entity.UserMessageStatus;
import com.generated.ldlibseat.model.MessageResponse;
import com.generated.ldlibseat.model.SendMessageRequest;
import com.generated.ldlibseat.model.UnreadCountResponse;
import com.generated.ldlibseat.repository.MessageRepository;
import com.generated.ldlibseat.repository.UserMessageStatusRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MessageService {

  private final MessageRepository messageRepository;
  private final UserMessageStatusRepository userMessageStatusRepository;

  public MessageService(MessageRepository messageRepository, UserMessageStatusRepository userMessageStatusRepository) {
    this.messageRepository = messageRepository;
    this.userMessageStatusRepository = userMessageStatusRepository;
  }

  private String getTypeLabel(String type) {
    return "ANNOUNCEMENT".equals(type) ? "全馆公告" : "定向提醒";
  }

  @Transactional
  public Message sendMessage(SendMessageRequest request) {
    Message message = new Message();
    message.setType(request.getType());
    message.setTitle(request.getTitle());
    message.setContent(request.getContent());
    message.setSender(request.getSender());

    if ("REMINDER".equals(request.getType())) {
      message.setTargetUsername(request.getTargetUsername());
    }

    return messageRepository.save(message);
  }

  public Page<MessageResponse> getUserMessages(String username, String type, Pageable pageable) {
    List<UserMessageStatus> statuses = userMessageStatusRepository.findByUsername(username);
    Map<Long, Boolean> readStatusMap = new HashMap<>();
    for (UserMessageStatus status : statuses) {
      readStatusMap.put(status.getMessageId(), status.getIsRead());
    }

    Page<Message> messagePage = messageRepository.findMessagesForUser(username, type, pageable);

    return messagePage.map(message -> {
      Boolean isRead = readStatusMap.get(message.getId());
      return new MessageResponse(
        message.getId(),
        message.getType(),
        getTypeLabel(message.getType()),
        message.getTitle(),
        message.getContent(),
        message.getSender(),
        message.getCreatedAt(),
        Boolean.TRUE.equals(isRead)
      );
    });
  }

  @Transactional
  public void markAsRead(Long messageId, String username) {
    Optional<UserMessageStatus> statusOpt = userMessageStatusRepository.findByMessageIdAndUsername(messageId, username);

    if (statusOpt.isPresent()) {
      UserMessageStatus status = statusOpt.get();
      if (!status.getIsRead()) {
        status.setIsRead(true);
        status.setReadAt(LocalDateTime.now());
        userMessageStatusRepository.save(status);
      }
    } else {
      UserMessageStatus status = new UserMessageStatus();
      status.setMessageId(messageId);
      status.setUsername(username);
      status.setIsRead(true);
      status.setReadAt(LocalDateTime.now());
      userMessageStatusRepository.save(status);
    }
  }

  @Transactional
  public void markAllAsRead(String username) {
    List<Message> allMessages = messageRepository.findAllMessagesForUser(username);
    List<Long> messageIds = allMessages.stream().map(Message::getId).collect(Collectors.toList());

    List<UserMessageStatus> existingStatuses = userMessageStatusRepository.findByUsername(username);
    Set<Long> existingMessageIds = existingStatuses.stream()
      .map(UserMessageStatus::getMessageId)
      .collect(Collectors.toSet());

    for (Long messageId : messageIds) {
      if (existingMessageIds.contains(messageId)) {
        for (UserMessageStatus status : existingStatuses) {
          if (status.getMessageId().equals(messageId) && !status.getIsRead()) {
            status.setIsRead(true);
            status.setReadAt(LocalDateTime.now());
            userMessageStatusRepository.save(status);
          }
        }
      } else {
        UserMessageStatus status = new UserMessageStatus();
        status.setMessageId(messageId);
        status.setUsername(username);
        status.setIsRead(true);
        status.setReadAt(LocalDateTime.now());
        userMessageStatusRepository.save(status);
      }
    }
  }

  public UnreadCountResponse getUnreadCount(String username) {
    List<UserMessageStatus> statuses = userMessageStatusRepository.findByUsername(username);
    Map<Long, Boolean> readStatusMap = new HashMap<>();
    for (UserMessageStatus status : statuses) {
      readStatusMap.put(status.getMessageId(), status.getIsRead());
    }

    List<Message> allMessages = messageRepository.findAllMessagesForUser(username);

    long total = 0;
    long announcementCount = 0;
    long reminderCount = 0;

    for (Message message : allMessages) {
      Boolean isRead = readStatusMap.get(message.getId());
      if (!Boolean.TRUE.equals(isRead)) {
        total++;
        if ("ANNOUNCEMENT".equals(message.getType())) {
          announcementCount++;
        } else {
          reminderCount++;
        }
      }
    }

    return new UnreadCountResponse(total, announcementCount, reminderCount);
  }
}
