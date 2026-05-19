package com.music.music_app.repository;

import com.music.music_app.entity.Song;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SongRepository extends JpaRepository<Song, Long> {

    Page<Song> findByStatus(String status, Pageable pageable);

    List<Song> findByCategoryIdAndStatus(Long categoryId, String status);

    Page<Song> findByTitleContainingAndStatus(String title, String status, Pageable pageable);

    Page<Song> findByArtistContainingAndStatus(String artist, String status, Pageable pageable);

    Optional<Song> findByIdAndStatus(Long id, String status);

    List<Song> findByIsVipOnlyAndStatus(Boolean isVipOnly, String status);
}
