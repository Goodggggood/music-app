package com.music.music_app.service;

import com.music.music_app.vo.AiGenerationRecordVO;

import java.util.List;

public interface AiService {

    String generatePlaylist(String description, Long userId);

    String generateLyrics(String theme, Long userId);

    String chatWithAi(String message, Long userId);

    List<AiGenerationRecordVO> getGenerationHistory(Long userId);
}
