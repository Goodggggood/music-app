package com.music.music_app.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "play_history")
@Data
public class PlayHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "song_id", nullable = false)
    private Long songId;

    @Column
    private Integer progress = 0;

    @Column
    private Integer duration = 0;

    @Column(name = "played_at")
    private LocalDateTime playedAt = LocalDateTime.now();
}
