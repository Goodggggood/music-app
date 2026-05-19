package com.music.music_app.service;

import com.music.music_app.dto.CreateOrderDTO;
import com.music.music_app.vo.OrderVO;
import com.music.music_app.vo.PageVO;
import org.springframework.data.domain.Pageable;

public interface OrderService {

    OrderVO createOrder(Long userId, CreateOrderDTO dto);

    void payCallback(String orderNo, String payChannel, String tradeNo, String status);

    PageVO<OrderVO> listOrders(Long userId, Pageable pageable);

    OrderVO getOrderDetail(String orderNo);
}
