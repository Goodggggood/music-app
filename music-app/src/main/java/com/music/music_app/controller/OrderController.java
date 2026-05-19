package com.music.music_app.controller;

import com.music.music_app.common.Result;
import com.music.music_app.dto.CreateOrderDTO;
import com.music.music_app.service.OrderService;
import com.music.music_app.vo.OrderVO;
import com.music.music_app.vo.PageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create")
    public Result<OrderVO> createOrder(
            @RequestAttribute("userId") Long userId,
            @RequestBody CreateOrderDTO dto) {
        OrderVO vo = orderService.createOrder(userId, dto);
        return Result.success(vo);
    }

    @GetMapping("/list")
    public Result<PageVO<OrderVO>> getUserOrders(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Pageable pageable = PageRequest.of(page, size);
        PageVO<OrderVO> vo = orderService.listOrders(userId, pageable);
        return Result.success(vo);
    }

    @GetMapping("/{orderNo}")
    public Result<OrderVO> getOrderDetail(@PathVariable String orderNo) {
        OrderVO vo = orderService.getOrderDetail(orderNo);
        return Result.success(vo);
    }

    @PostMapping("/pay/callback")
    public Result<Void> handlePayCallback(
            @RequestParam String orderNo,
            @RequestParam String payChannel,
            @RequestParam String tradeNo,
            @RequestParam String status) {
        orderService.payCallback(orderNo, payChannel, tradeNo, status);
        return Result.success();
    }
}
