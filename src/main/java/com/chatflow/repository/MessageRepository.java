package com.chatflow.repository;

import com.chatflow.model.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    @Query("SELECT m FROM Message m JOIN FETCH m.sender WHERE m.chatRoom.id = :roomId ORDER BY m.sentAt DESC")
    Page<Message> findByRoomIdWithSender(@Param("roomId") Long roomId, Pageable pageable);

    long countByChatRoomId(Long roomId);

    @Query("SELECT m FROM Message m JOIN FETCH m.sender WHERE m.chatRoom.id = :roomId AND m.sentAt > :since ORDER BY m.sentAt ASC")
    List<Message> findMessagesSince(@Param("roomId") Long roomId, @Param("since") LocalDateTime since);
}
