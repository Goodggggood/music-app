package com.music.music_app.repository;

import com.music.music_app.entity.PointsRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PointsRecordRepository extends JpaRepository<PointsRecord, Long> {

    List<PointsRecord> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<PointsRecord> findByUserIdAndActionTypeOrderByCreatedAtDesc(Long userId, String actionType);
}
