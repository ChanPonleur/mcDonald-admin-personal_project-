package com.test.mcdonald.admin.controller;

import com.test.mcdonald.admin.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/admin/order")
    public String showOrUpdateTable(Model model) {
        model.addAttribute("orders", orderService.getAllOrder().stream()
                .map(orderService::toOrderAdminReadResult)
                .toList());
        return "order/list";
    }

    @GetMapping(path = "/admin/order", params = "dialog=detail")
    public String getOrderInfoUI(@RequestParam Long id, Model model) {
        model.addAttribute("order", orderService.toOrderAdminDetailResult(orderService.getOrderById(id)));
        model.addAttribute("details", orderService.findOrderDetail(id).stream()
                .map(orderService::toOrderDetailReadResult)
                .toList());
        return "order/detail";
    }

    @PostMapping("/admin/order/ready")
    public String orderToReady(@RequestParam Long id) {
        orderService.changeStatus(id);
        return "redirect:/admin/order";
    }

    @PostMapping("/admin/order/delete")
    public String deleteOrder(@RequestParam Long id) {
        orderService.delete(id);
        return "redirect:/admin/order";
    }
}
