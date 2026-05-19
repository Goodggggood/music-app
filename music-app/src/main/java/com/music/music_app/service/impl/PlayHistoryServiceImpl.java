package com.music.music_app.service.impl;

import com.music.music_app.entity.PlayHistory;
import com.music.music_app.entity.Song;
import com.music.music_app.repository.PlayHistoryRepository;
import com.music.music_app.repository.SongRepository;
import com.music.music_app.service.PlayHistoryService;
import com.music.music_app.vo.PlayHistoryVO;
import com.music.music_app.vo.SongVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlayHistoryServiceImpl implements PlayHistoryService {

    private final PlayHistoryRepository historyRepository;
    private final SongRepository songRepository;

    @Override
    @Transactional
    public void recordPlay(Long userId, Long songId, Integer progress, Integer duration) {
        Optional<PlayHistory> existing = historyRepository.findByUserIdAndSongId(userId, songId);
        
        if (existing.isPresent()) {
            // 更新已有记录
            PlayHistory history = existing.get();
            history.setProgress(progress);
            history.setDuration(duration);
            history.setPlayedAt(LocalDateTime.now());
            historyRepository.save(history);
        } else {
            // 创建新记录
            PlayHistory history = new PlayHistory();
            history.setUserId(userId);
            history.setSongId(songId);
            history.setProgress(progress);
            history.setDuration(duration);
            history.setPlayedAt(LocalDateTime.now());
            historyRepository.save(history);
        }
    }

    @Override
    public List<PlayHistoryVO> getHistory(Long userId, Integer limit) {
            // 从数据库查询该用户的所有播放历史，按播放时间从新到旧排序

        List<PlayHistory> histories = historyRepository.findByUserIdOrderByPlayedAtDesc(userId);
        
        if (limit != null && limit > 0) {
            histories = histories.stream()
                    .limit(limit)
                    .collect(Collectors.toList());
        }
        
        return histories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<SongVO> getRecommendations(Long userId) {
        // 简单推荐：获取用户最近播放的分类，推荐同分类热门歌曲
        List<PlayHistory> recentHistory = historyRepository.findByUserIdOrderByPlayedAtDesc(userId);
        
        if (recentHistory.isEmpty()) {
            // 返回全站热门
            return songRepository.findByStatus("active", org.springframework.data.domain.PageRequest.of(0, 10))
                    .getContent()
                    .stream()
                    .map(this::convertToSongVO)
                    .collect(Collectors.toList());
        }
        
        // 取最近播放的分类
        Long recentCategoryId = recentHistory.get(0).getSongId();
        Song recentSong = songRepository.findById(recentCategoryId).orElse(null);
        
        if (recentSong == null || recentSong.getCategoryId() == null) {
            return songRepository.findByStatus("active", org.springframework.data.domain.PageRequest.of(0, 10))
                    .getContent()
                    .stream()
                    .map(this::convertToSongVO)
                    .collect(Collectors.toList());
        }
        
        // 推荐同分类歌曲（排除已播放的）
        List<Long> playedSongIds = recentHistory.stream()
                .map(PlayHistory::getSongId)
                .collect(Collectors.toList());
        
        return songRepository.findByCategoryIdAndStatus(recentSong.getCategoryId(), "active")
                .stream()
                .filter(s -> !playedSongIds.contains(s.getId()))
                .limit(10)
                .map(this::convertToSongVO)
                .collect(Collectors.toList());
    }

    private PlayHistoryVO convertToVO(PlayHistory history) {
        PlayHistoryVO vo = new PlayHistoryVO();
        BeanUtils.copyProperties(history, vo);
        
        // 填充歌曲信息
        songRepository.findById(history.getSongId()).ifPresent(song -> {
            vo.setSongTitle(song.getTitle());
            vo.setSongArtist(song.getArtist());
            vo.setSongCoverUrl(song.getCoverUrl());
        });
        
        return vo;
    }

    private SongVO convertToSongVO(Song song) {
        SongVO vo = new SongVO();
        BeanUtils.copyProperties(song, vo);
        return vo;
    }

    @Override
    public Long getTotalPlayCount(Long userId) {
        return historyRepository.countByUserId(userId);
    }
}

