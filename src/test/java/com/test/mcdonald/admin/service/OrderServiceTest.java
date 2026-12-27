package com.test.mcdonald.admin.service;

import com.test.mcdonald.admin.dto.OrderAdminDetailResult;
import com.test.mcdonald.admin.dto.OrderAdminReadResult;
import com.test.mcdonald.admin.dto.OrderDetailReadResult;
import com.test.mcdonald.admin.entity.Order;
import com.test.mcdonald.admin.entity.OrderDetail;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Test
    void getAllOrder() {
        List<Order> orders = orderService.getAllOrder();
        assertFalse(orders.isEmpty());
        // 按状态码递增排序：前面状态码不应大于后面
        for (int i = 1; i < orders.size(); i++) {
            assertTrue(orders.get(i - 1).getStatus() <= orders.get(i).getStatus());
        }
    }

    @Test
    void getOrderById() {
        Order order = orderService.getOrderById(1L);
        assertNotNull(order);
        assertEquals("MC202611160001", order.getOrderNo());
        assertNull(orderService.getOrderById(999999L));
    }

    @Test
    void findOrderDetail() {
        List<OrderDetail> details = orderService.findOrderDetail(1L);
        assertEquals(3, details.size());
        assertTrue(details.stream().allMatch(d -> d.getOrderId().equals(1L)));
    }

    @Test
    void changeStatus() {
        // 订单 2 初始为制作中(0)，出餐后应变为已完成(1) 并填充完成时间
        assertEquals(1, orderService.changeStatus(2L));
        Order updated = orderService.getOrderById(2L);
        assertEquals(1, updated.getStatus());
        assertNotNull(updated.getFinishTime());
        assertNotNull(updated.getUpdateTime());
    }

    @Test
    void delete() {
        orderService.delete(1L);
        assertNull(orderService.getOrderById(1L));
        assertTrue(orderService.findOrderDetail(1L).isEmpty());
    }

    @Test
    void toOrderAdminReadResult() {
        Order order = orderService.getOrderById(1L);
        OrderAdminReadResult result = orderService.toOrderAdminReadResult(order);
        assertEquals(order.getId(), result.getId());
        assertEquals(order.getOrderNo(), result.getOrderNo());
        assertEquals(order.getUserId(), result.getUserId());
        assertEquals("张三", result.getUsername());
        assertEquals(order.getOrderType(), result.getOrderType());
        assertEquals(order.getPayAmount(), result.getPayAmount());
        assertEquals(order.getStatus(), result.getStatus());
    }

    @Test
    void toOrderAdminDetailResult() {
        Order order = orderService.getOrderById(1L);
        OrderAdminDetailResult result = orderService.toOrderAdminDetailResult(order);
        assertEquals(order.getOrderNo(), result.getOrderNo());
        assertEquals("张三", result.getUsername());
        assertEquals(order.getTotalAmount(), result.getTotalAmount());
        assertEquals(order.getStatus(), result.getStatus());
        assertEquals(order.getCreateTime(), result.getCreateTime());
    }

    @Test
    void toOrderDetailReadResult() {
        OrderDetail detail = orderService.findOrderDetail(1L).get(0);
        OrderDetailReadResult result = orderService.toOrderDetailReadResult(detail);
        assertEquals(detail.getMenuName(), result.getMenuName());
        assertEquals(detail.getQuantity(), result.getQuantity());
    }
}
