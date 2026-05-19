package com.music.music_app.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "points_records")
@Data
public class PointsRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "action_type", nullable = false, length = 20)
    private String actionType;

    @Column(nullable = false)
    private Integer points;

    @Column(nullable = false, length = 50)
    private String action;

    @Column(name = "ref_id")
    private Long refId = 0L;

    @Column(length = 200)
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
