package com.music.music_app.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_activity_records")
@Data
public class UserActivityRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "activity_id", nullable = false)
    private Long activityId;

    @Column(name = "record_type", nullable = false, length = 30)
    private String recordType;

    @Column(name = "activity_date", nullable = false)
    private LocalDate activityDate;

    @Column(name = "points_earned")
    private Integer pointsEarned = 0;

    @Column(name = "extra_data", columnDefinition = "jsonb")
    private String extraData;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
