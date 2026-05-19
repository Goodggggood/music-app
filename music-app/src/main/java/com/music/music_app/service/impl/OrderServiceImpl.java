package com.music.music_app.service.impl;

import com.music.music_app.dto.CreateOrderDTO;
import com.music.music_app.entity.Order;
import com.music.music_app.entity.Song;
import com.music.music_app.entity.User;
import com.music.music_app.repository.OrderRepository;
import com.music.music_app.repository.SongRepository;
import com.music.music_app.repository.UserRepository;
import com.music.music_app.service.OrderService;
import com.music.music_app.service.PointsService;
import com.music.music_app.service.UserService;
import com.music.music_app.vo.OrderVO;
import com.music.music_app.vo.PageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final SongRepository songRepository;
    private final UserService userService;
    private final PointsService pointsService;

    @Override
    @Transactional
    public OrderVO createOrder(Long userId, CreateOrderDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // 生成订单号
        String orderNo = generateOrderNo();
        
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setOrderType(dto.getOrderType());
        
        // 根据订单类型计算金额
        BigDecimal amount = BigDecimal.ZERO;
        switch (dto.getOrderType()) {
            case "song":
                Song song = songRepository.findById(dto.getSongId())
                        .orElseThrow(() -> new RuntimeException("歌曲不存在"));
                amount = song.getPrice();
                order.setSongId(song.getId());
                break;
            case "vip":
                amount = calculateVipPrice(dto.getVipDays());
                order.setVipDays(dto.getVipDays());
                break;
            case "recharge":
                amount = dto.getAmount();
                break;
            default:
                throw new RuntimeException("不支持的订单类型");
        }
        
        order.setAmount(amount);
        order.setStatus("pending");
        
        // 余额支付直接扣款
        if ("balance".equals(dto.getPayChannel())) {
            userService.deductBalance(userId, amount);
            order.setStatus("paid");
            order.setPayChannel("balance");
            order.setPaidAt(LocalDateTime.now());
            
            // 处理订单完成后的逻辑
            processOrderCompleted(order, user);
        }
        // 第三方支付创建预支付订单（后续实现回调处理）
        
        orderRepository.save(order);
        return convertToVO(order);
    }

    @Override
    @Transactional
    public void payCallback(String orderNo, String payChannel, String tradeNo, String status) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        
        if (!"pending".equals(order.getStatus())) {
            throw new RuntimeException("订单状态异常");
        }
        
        if ("success".equals(status)) {
            order.setStatus("paid");
            order.setPayChannel(payChannel);
            order.setPaidAt(LocalDateTime.now());
            orderRepository.save(order);
            
            // 处理订单完成
            User user = userRepository.findById(order.getUserId()).orElse(null);
            if (user != null) {
                processOrderCompleted(order, user);
            }
        } else {
            order.setStatus("failed");
            orderRepository.save(order);
        }
    }

    @Override
    public PageVO<OrderVO> listOrders(Long userId, Pageable pageable) {
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        
        // 手动分页
        int start = (int) pageable.getOffset();
        int total = orders.size();
        
        // 边界检查：如果 start 超出范围，返回空列表
        if (start >= total) {
            PageVO<OrderVO> emptyVo = new PageVO<>();
            emptyVo.setList(List.of());
            emptyVo.setTotal((long) total);
            emptyVo.setPage(pageable.getPageNumber());
            emptyVo.setSize(pageable.getPageSize());
            return emptyVo;
        }
        
        int end = Math.min(start + pageable.getPageSize(), total);
        List<OrderVO> pageContent = orders.subList(start, end)
                .stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        PageVO<OrderVO> vo = new PageVO<>();
        vo.setList(pageContent);
        vo.setTotal((long) total);
        vo.setPage(pageable.getPageNumber());
        vo.setSize(pageable.getPageSize());
        return vo;
    }

    @Override
    public OrderVO getOrderDetail(String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        return convertToVO(order);
    }

    private void processOrderCompleted(Order order, User user) {
        switch (order.getOrderType()) {
            case "vip":
                userService.upgradeVip(user.getId(), order.getVipDays());
                break;
            case "recharge":
                user.setBalance(user.getBalance().add(order.getAmount()));
                userRepository.save(user);
                break;
            case "song":
                // 单曲购买无需额外处理，播放时检查订单即可
                break;
        }
        
        // 消费送积分（消费1元=1积分）
        int rewardPoints = order.getAmount().intValue();
        if (rewardPoints > 0) {
            pointsService.rewardPoints(user.getId(), "consumption", rewardPoints, "消费赠送积分");
        }
    }

    private String generateOrderNo() {
        return "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + 
               UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private BigDecimal calculateVipPrice(Integer days) {
        // 简单定价：1天=1元，30天=25元，90天=70元，365天=250元
        if (days >= 365) return new BigDecimal("250");
        if (days >= 90) return new BigDecimal("70");
        if (days >= 30) return new BigDecimal("25");
        return new BigDecimal(days);
    }

    private OrderVO convertToVO(Order order) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        return vo;
    }
}
