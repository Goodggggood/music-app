package com.music.music_app.repository;

import com.music.music_app.entity.PlayHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayHistoryRepository extends JpaRepository<PlayHistory, Long> {

    List<PlayHistory> findByUserIdOrderByPlayedAtDesc(Long userId);

    Optional<PlayHistory> findByUserIdAndSongId(Long userId, Long songId);

    Long countByUserId(Long userId);
}
