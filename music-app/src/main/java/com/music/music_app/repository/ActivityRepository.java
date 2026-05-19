package com.music.music_app.repository;

import com.music.music_app.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findByStatusAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(
            String status, LocalDateTime now1, LocalDateTime now2);

    List<Activity> findByStatusOrderByStartTimeDesc(String status);
}
