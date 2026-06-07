package com.generated.ldlibseat.model;

import java.time.LocalDateTime;

public record MessageResponse(
  Long id,
  String type,
  String typeLabel,
  String title,
  String content,
  String sender,
  LocalDateTime createdAt,
  Boolean isRead
) {
}
