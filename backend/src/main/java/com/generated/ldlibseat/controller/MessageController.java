package com.generated.ldlibseat.controller;

import com.generated.ldlibseat.entity.Message;
import com.generated.ldlibseat.model.MessageResponse;
import com.generated.ldlibseat.model.SendMessageRequest;
import com.generated.ldlibseat.model.UnreadCountResponse;
import com.generated.ldlibseat.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
public class MessageController {

  private final MessageService messageService;

  public MessageController(MessageService messageService) {
    this.messageService = messageService;
  }

  @GetMapping({"/messages", "/api/messages"})
  public Map<String, Object> getMessages(
    @RequestParam(defaultValue = "zhangsan") String username,
    @RequestParam(required = false) String type,
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size
  ) {
    Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
    Page<MessageResponse> messagePage = messageService.getUserMessages(username, type, pageable);

    Map<String, Object> result = new HashMap<>();
    result.put("content", messagePage.getContent());
    result.put("totalElements", messagePage.getTotalElements());
    result.put("totalPages", messagePage.getTotalPages());
    result.put("number", messagePage.getNumber());
    result.put("size", messagePage.getSize());

    return result;
  }

  @PostMapping({"/messages", "/api/messages"})
  public Message sendMessage(@Valid @RequestBody SendMessageRequest request) {
    return messageService.sendMessage(request);
  }

  @PutMapping({"/messages/{id}/read", "/api/messages/{id}/read"})
  public Map<String, String> markAsRead(
    @PathVariable Long id,
    @RequestParam(defaultValue = "zhangsan") String username
  ) {
    messageService.markAsRead(id, username);
    Map<String, String> result = new HashMap<>();
    result.put("message", "标记成功");
    return result;
  }

  @PutMapping({"/messages/read-all", "/api/messages/read-all"})
  public Map<String, String> markAllAsRead(@RequestParam(defaultValue = "zhangsan") String username) {
    messageService.markAllAsRead(username);
    Map<String, String> result = new HashMap<>();
    result.put("message", "全部标记已读成功");
    return result;
  }

  @GetMapping({"/messages/unread-count", "/api/messages/unread-count"})
  public UnreadCountResponse getUnreadCount(@RequestParam(defaultValue = "zhangsan") String username) {
    return messageService.getUnreadCount(username);
  }
}
