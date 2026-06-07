package com.generated.ldlibseat.repository;

import com.generated.ldlibseat.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

  @Query("SELECT m FROM Message m WHERE (m.type = 'ANNOUNCEMENT' OR (m.type = 'REMINDER' AND m.targetUsername = :username)) AND (:type IS NULL OR m.type = :type) ORDER BY m.createdAt DESC")
  Page<Message> findMessagesForUser(@Param("username") String username, @Param("type") String type, Pageable pageable);

  @Query("SELECT m FROM Message m WHERE m.type = 'ANNOUNCEMENT' OR (m.type = 'REMINDER' AND m.targetUsername = :username)")
  List<Message> findAllMessagesForUser(@Param("username") String username);
}
