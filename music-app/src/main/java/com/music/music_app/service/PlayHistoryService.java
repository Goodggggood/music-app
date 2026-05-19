package com.music.music_app.service;

import com.music.music_app.vo.PlayHistoryVO;
import com.music.music_app.vo.SongVO;

import java.util.List;

public interface PlayHistoryService {

    void recordPlay(Long userId, Long songId, Integer progress, Integer duration);

    List<PlayHistoryVO> getHistory(Long userId, Integer limit);

    List<SongVO> getRecommendations(Long userId);

    Long getTotalPlayCount(Long userId);
}
