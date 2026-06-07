package com.generated.ldlibseat.repository;

import com.generated.ldlibseat.entity.UserMessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserMessageStatusRepository extends JpaRepository<UserMessageStatus, Long> {

  Optional<UserMessageStatus> findByMessageIdAndUsername(Long messageId, String username);

  @Query("SELECT s.messageId FROM UserMessageStatus s WHERE s.username = :username AND s.isRead = false")
  List<Long> findUnreadMessageIdsByUsername(@Param("username") String username);

  long countByUsernameAndIsReadFalse(String username);

  List<UserMessageStatus> findByUsername(String username);
}
