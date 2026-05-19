package com.music.music_app.repository;

import com.music.music_app.entity.UserActivityRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserActivityRecordRepository extends JpaRepository<UserActivityRecord, Long> {

    List<UserActivityRecord> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<UserActivityRecord> findByUserIdAndActivityIdOrderByActivityDateDesc(Long userId, Long activityId);

    Optional<UserActivityRecord> findByUserIdAndActivityIdAndActivityDate(Long userId, Long activityId, LocalDate activityDate);
}
