package com.music.music_app.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "songs")
@Data
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 100)
    private String artist;

    @Column(length = 100)
    private String album;

    @Column(name = "cover_url", length = 500)
    private String coverUrl;

    @Column(name = "audio_url", nullable = false, length = 500)
    private String audioUrl;

    @Column(columnDefinition = "TEXT")
    private String lyrics;

    @Column
    private Integer duration = 0;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(length = 200)
    private String tags;

    @Column(precision = 10, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(name = "is_vip_only")
    private Boolean isVipOnly = false;

    @Column(name = "play_count")
    private Integer playCount = 0;

    @Column(length = 20)
    private String status = "active";

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
