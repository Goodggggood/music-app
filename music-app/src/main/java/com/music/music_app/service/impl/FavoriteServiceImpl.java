package com.music.music_app.service.impl;

import com.music.music_app.entity.Song;
import com.music.music_app.entity.UserFavorite;
import com.music.music_app.repository.SongRepository;
import com.music.music_app.repository.UserFavoriteRepository;
import com.music.music_app.service.FavoriteService;
import com.music.music_app.vo.PageVO;
import com.music.music_app.vo.SongVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final UserFavoriteRepository favoriteRepository;
    private final SongRepository songRepository;

    @Override
    @Transactional
    public void addFavorite(Long userId, Long songId) {
        // 校验歌曲是否存在
        if (!songRepository.existsById(songId)) {
            throw new RuntimeException("歌曲不存在");
        }
        
        // 校验是否已收藏
        if (favoriteRepository.existsByUserIdAndSongId(userId, songId)) {
            throw new RuntimeException("已收藏该歌曲");
        }
        
        // 保存收藏记录
        UserFavorite favorite = new UserFavorite();
        favorite.setUserId(userId);
        favorite.setSongId(songId);
        favoriteRepository.save(favorite);
        
        // 可选：首次收藏送积分
        // pointsService.rewardPoints(userId, "first_favorite", 5, "首次收藏歌曲");
    }

    @Override
    @Transactional
    public void removeFavorite(Long userId, Long songId) {
        UserFavorite favorite = favoriteRepository.findByUserIdAndSongId(userId, songId)
                .orElseThrow(() -> new RuntimeException("未收藏该歌曲"));
        favoriteRepository.delete(favorite);
    }

    @Override
    public PageVO<SongVO> listFavorites(Long userId, Pageable pageable) {
        List<UserFavorite> favorites = favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId);
        
        // 提取songId并查询歌曲详情
        List<Long> songIds = favorites.stream()
                .map(UserFavorite::getSongId)
                .collect(Collectors.toList());
        
        List<Song> songs = songRepository.findAllById(songIds);
        
        // 按收藏顺序排序
        List<SongVO> voList = favorites.stream()
                .map(fav -> songs.stream()
                        .filter(s -> s.getId().equals(fav.getSongId()))
                        .findFirst()
                        .orElse(null))
                .filter(s -> s != null)
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        // 手动分页
        int start = (int) pageable.getOffset();
        int total = voList.size();
        
        // 边界检查：如果 start 超出范围，返回空列表
        if (start >= total) {
            PageVO<SongVO> emptyVo = new PageVO<>();
            emptyVo.setList(List.of());
            emptyVo.setTotal((long) total);
            emptyVo.setPage(pageable.getPageNumber());
            emptyVo.setSize(pageable.getPageSize());
            return emptyVo;
        }
        
        int end = Math.min(start + pageable.getPageSize(), total);
        List<SongVO> pageContent = voList.subList(start, end);
        
        PageVO<SongVO> vo = new PageVO<>();
        vo.setList(pageContent);
        vo.setTotal((long) total);
        vo.setPage(pageable.getPageNumber());
        vo.setSize(pageable.getPageSize());
        return vo;
    }

    private SongVO convertToVO(Song song) {
        SongVO vo = new SongVO();
        BeanUtils.copyProperties(song, vo);
        return vo;
    }
}
