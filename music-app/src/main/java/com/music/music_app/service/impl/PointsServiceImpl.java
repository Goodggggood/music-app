package com.music.music_app.service.impl;

import com.music.music_app.entity.PointsRecord;
import com.music.music_app.entity.User;
import com.music.music_app.repository.PointsRecordRepository;
import com.music.music_app.repository.UserRepository;
import com.music.music_app.service.PointsService;
import com.music.music_app.vo.PageVO;
import com.music.music_app.vo.PointsRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PointsServiceImpl implements PointsService {

    private final PointsRecordRepository pointsRecordRepository;
    private final UserRepository userRepository;

    @Override
    public PageVO<PointsRecordVO> getPointsRecords(Long userId, Pageable pageable) {
        List<PointsRecord> records = pointsRecordRepository.findByUserIdOrderByCreatedAtDesc(userId);
        
        // 手动分页
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), records.size());
        List<PointsRecordVO> pageContent = records.subList(start, end)
                .stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        PageVO<PointsRecordVO> vo = new PageVO<>();
        vo.setList(pageContent);
        vo.setTotal((long) records.size());
        vo.setPage(pageable.getPageNumber());
        vo.setSize(pageable.getPageSize());
        return vo;
    }

    @Override
    @Transactional
    public void exchangePoints(Long userId, Integer points, String type) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // 校验积分是否足够
        if (user.getPoints() < points) {
            throw new RuntimeException("积分不足");
        }
        
        // 扣减积分
        user.setPoints(user.getPoints() - points);
        userRepository.save(user);
        
        // 记录积分消费
        recordPoints(userId, "spend", points, type, "积分兑换");
        
        // 根据type执行兑换逻辑
        // type = "vip_7days" -> 兑换7天VIP
        // type = "song_xxx" -> 兑换指定歌曲
    }

    @Override
    @Transactional
    public void rewardPoints(Long userId, String action, Integer points, String description) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // 增加积分
        user.setPoints(user.getPoints() + points);
        userRepository.save(user);
        
        // 记录积分获得
        recordPoints(userId, "earn", points, action, description);
    }

    private void recordPoints(Long userId, String actionType, Integer points, String action, String description) {
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setActionType(actionType);
        record.setPoints(actionType.equals("spend") ? -points : points);
        record.setAction(action);
        record.setDescription(description);
        record.setCreatedAt(LocalDateTime.now());
        pointsRecordRepository.save(record);
    }

    private PointsRecordVO convertToVO(PointsRecord record) {
        PointsRecordVO vo = new PointsRecordVO();
        BeanUtils.copyProperties(record, vo);
        return vo;
    }
}
