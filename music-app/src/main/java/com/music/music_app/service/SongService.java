package com.music.music_app.service;

import com.music.music_app.dto.SongQueryDTO;
import com.music.music_app.dto.SongUploadDTO;
import com.music.music_app.vo.PageVO;
import com.music.music_app.vo.SongVO;

import java.util.List;

public interface SongService {

    PageVO<SongVO> listSongs(SongQueryDTO query);

    SongVO getSongDetail(Long songId, Long userId);

    List<SongVO> searchSongs(String keyword);

    void uploadSong(SongUploadDTO dto);

    void incrementPlayCount(Long songId);
}
