package com.music.music_app.service.impl;

import com.music.music_app.dto.SongQueryDTO;
import com.music.music_app.dto.SongUploadDTO;
import com.music.music_app.entity.Song;
import com.music.music_app.repository.SongRepository;
import com.music.music_app.service.SongService;
import com.music.music_app.service.UserService;
import com.music.music_app.vo.PageVO;
import com.music.music_app.vo.SongVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SongServiceImpl implements SongService {

    private final SongRepository songRepository;
    private final UserService userService;

    @Override
    public PageVO<SongVO> listSongs(SongQueryDTO query) {
        Pageable pageable = PageRequest.of(query.getPage(), query.getSize());
        Page<Song> page = null;
        
        // 根据条件查询
        List<Song> songList;
        if (query.getCategoryId() != null) {
            songList = songRepository.findByCategoryIdAndStatus(query.getCategoryId(), "active");
            // 手动分页
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), songList.size());
            List<Song> pagedList = songList.subList(start, end);
            page = new org.springframework.data.domain.PageImpl<>(pagedList, pageable, songList.size());
        } else if (query.getIsVipOnly() != null) {
            songList = songRepository.findByIsVipOnlyAndStatus(query.getIsVipOnly(), "active");
            // 手动分页
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), songList.size());
            List<Song> pagedList = songList.subList(start, end);
            page = new org.springframework.data.domain.PageImpl<>(pagedList, pageable, songList.size());
        } else {
            page = songRepository.findByStatus("active", pageable);
        }
        
        List<SongVO> voList = page.getContent().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        PageVO<SongVO> vo = new PageVO<>();
        vo.setList(voList);
        vo.setTotal(page.getTotalElements());
        vo.setPage(page.getNumber());
        vo.setSize(page.getSize());
        return vo;
    }

    @Override
    public SongVO getSongDetail(Long songId, Long userId) {
        Song song = songRepository.findByIdAndStatus(songId, "active")
                .orElseThrow(() -> new RuntimeException("歌曲不存在"));
        
        // 检查VIP权限（游客视为非VIP）
        if (Boolean.TRUE.equals(song.getIsVipOnly())) {
            if (userId == null || !userService.isVip(userId)) {
                throw new RuntimeException("该歌曲需要VIP权限，请先登录");
            }
        }
        
        // 检查付费权限（price > 0 且未购买）
        if (song.getPrice().compareTo(java.math.BigDecimal.ZERO) > 0 && userId != null) {
            // 后续检查用户是否已购买
        }
        
        return convertToVO(song);
    }

    @Override
    public List<SongVO> searchSongs(String keyword) {
        // 同时搜索标题和歌手
        List<Song> byTitle = songRepository.findByTitleContainingAndStatus(keyword, "active", PageRequest.of(0, 50)).getContent();
        List<Song> byArtist = songRepository.findByArtistContainingAndStatus(keyword, "active", PageRequest.of(0, 50)).getContent();
        
        // 合并去重
        byTitle.addAll(byArtist.stream()
                .filter(s -> byTitle.stream().noneMatch(t -> t.getId().equals(s.getId())))
                .collect(Collectors.toList()));
        
        return byTitle.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public void uploadSong(SongUploadDTO dto) {
        Song song = new Song();
        song.setTitle(dto.getTitle());
        song.setArtist(dto.getArtist());
        song.setAlbum(dto.getAlbum());
        song.setAudioUrl(dto.getAudioUrl());
        song.setCoverUrl(dto.getCoverUrl());
        song.setLyrics(dto.getLyrics());
        song.setDuration(dto.getDuration());
        song.setCategoryId(dto.getCategoryId());
        song.setTags(dto.getTags());
        song.setPrice(dto.getPrice());
        song.setIsVipOnly(dto.getIsVipOnly());
        song.setStatus("active");
        
        songRepository.save(song);
    }

    @Override
    public void incrementPlayCount(Long songId) {
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new RuntimeException("歌曲不存在"));
        song.setPlayCount(song.getPlayCount() + 1);
        songRepository.save(song);
    }

    private SongVO convertToVO(Song song) {
        SongVO vo = new SongVO();
        BeanUtils.copyProperties(song, vo);
        return vo;
    }
}
