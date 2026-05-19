package com.music.music_app.repository;

import com.music.music_app.entity.AiGenerationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiGenerationRecordRepository extends JpaRepository<AiGenerationRecord, Long> {

    List<AiGenerationRecord> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<AiGenerationRecord> findByUserIdAndGenTypeOrderByCreatedAtDesc(Long userId, String genType);

    List<AiGenerationRecord> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, String status);
}
