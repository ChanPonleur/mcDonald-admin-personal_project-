package com.test.mcdonald.admin.service;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.test.mcdonald.admin.dto.OrderAdminDetailResult;
import com.test.mcdonald.admin.dto.OrderAdminReadResult;
import com.test.mcdonald.admin.dto.OrderDetailReadResult;
import com.test.mcdonald.admin.entity.Order;
import com.test.mcdonald.admin.entity.OrderDetail;
import com.test.mcdonald.admin.entity.User;
import com.test.mcdonald.admin.mapper.OrderDetailMapper;
import com.test.mcdonald.admin.mapper.OrderMapper;
import com.test.mcdonald.admin.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final UserMapper userMapper;

    public OrderService(OrderMapper orderMapper,
                        OrderDetailMapper orderDetailMapper,
                        UserMapper userMapper) {
        this.orderMapper = orderMapper;
        this.orderDetailMapper = orderDetailMapper;
        this.userMapper = userMapper;
    }

    public List<Order> getAllOrder() {
        return new LambdaQueryChainWrapper<>(orderMapper)
                .orderByAsc(Order::getStatus)
                .list();
    }

    public Order getOrderById(Long id) {
        return orderMapper.selectById(id);
    }

    public List<OrderDetail> findOrderDetail(Long orderId) {
        return new LambdaQueryChainWrapper<>(orderDetailMapper)
                .eq(OrderDetail::getOrderId, orderId)
                .list();
    }

    public int changeStatus(Long id) {
        LocalDateTime now = LocalDateTime.now();
        return new LambdaUpdateChainWrapper<>(orderMapper)
                .set(Order::getStatus, 1)
                .set(Order::getFinishTime, now)
                .set(Order::getUpdateTime, now)
                .eq(Order::getId, id)
                .update() ? 1 : 0;
    }

    @Transactional
    public int delete(Long id) {
        findOrderDetail(id).forEach(detail -> orderDetailMapper.deleteById(detail.getId()));
        return orderMapper.deleteById(id);
    }

    public OrderAdminReadResult toOrderAdminReadResult(Order order) {
        OrderAdminReadResult result = new OrderAdminReadResult();
        result.setId(order.getId());
        result.setOrderNo(order.getOrderNo());
        result.setUserId(order.getUserId());
        result.setUsername(findUsername(order.getUserId()));
        result.setOrderType(order.getOrderType());
        result.setPayAmount(order.getPayAmount());
        result.setStatus(order.getStatus());
        return result;
    }

    public OrderAdminDetailResult toOrderAdminDetailResult(Order order) {
        OrderAdminDetailResult result = new OrderAdminDetailResult();
        result.setId(order.getId());
        result.setOrderNo(order.getOrderNo());
        result.setUserId(order.getUserId());
        result.setUsername(findUsername(order.getUserId()));
        result.setOrderType(order.getOrderType());
        result.setTotalAmount(order.getTotalAmount());
        result.setDeliveryFee(order.getDeliveryFee());
        result.setPayAmount(order.getPayAmount());
        result.setStatus(order.getStatus());
        result.setFinishTime(order.getFinishTime());
        result.setReceiverName(order.getReceiverName());
        result.setReceiverPhone(order.getReceiverPhone());
        result.setAddress(order.getAddress());
        result.setRemark(order.getRemark());
        result.setCreateTime(order.getCreateTime());
        result.setUpdateTime(order.getUpdateTime());
        return result;
    }

    public OrderDetailReadResult toOrderDetailReadResult(OrderDetail detail) {
        OrderDetailReadResult result = new OrderDetailReadResult();
        result.setMenuName(detail.getMenuName());
        result.setQuantity(detail.getQuantity());
        return result;
    }

    private String findUsername(Long userId) {
        User user = userMapper.selectById(userId);
        return user == null ? null : user.getUsername();
    }
}
