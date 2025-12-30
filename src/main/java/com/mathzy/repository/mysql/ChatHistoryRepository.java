package com.mathzy.repository.mysql;
import com.mathzy.entity.mysql.ChatRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatHistoryRepository extends JpaRepository<ChatRecord, Long> {
    List<ChatRecord> findByUserIdOrderByCreateTimeDesc(Long userId);
}