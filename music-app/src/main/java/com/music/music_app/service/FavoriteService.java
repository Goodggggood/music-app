package com.music.music_app.service;

import com.music.music_app.vo.PageVO;
import com.music.music_app.vo.SongVO;
import org.springframework.data.domain.Pageable;

public interface FavoriteService {

    void addFavorite(Long userId, Long songId);

    void removeFavorite(Long userId, Long songId);

    PageVO<SongVO> listFavorites(Long userId, Pageable pageable);
}
