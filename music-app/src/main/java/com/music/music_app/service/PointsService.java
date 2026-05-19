package com.music.music_app.service;

import com.music.music_app.vo.PageVO;
import com.music.music_app.vo.PointsRecordVO;
import org.springframework.data.domain.Pageable;

public interface PointsService {

    PageVO<PointsRecordVO> getPointsRecords(Long userId, Pageable pageable);

    void exchangePoints(Long userId, Integer points, String type);

    void rewardPoints(Long userId, String action, Integer points, String description);
}
