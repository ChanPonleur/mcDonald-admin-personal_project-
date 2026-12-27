package com.test.mcdonald.admin.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class OrderAdminDetailResult {

    private Long id;

    private String orderNo;

    private Long userId;

    private String username;

    private Integer orderType;

    private BigDecimal totalAmount;

    private BigDecimal deliveryFee;

    private BigDecimal payAmount;

    private Integer status;

    private LocalDateTime finishTime;

    private String receiverName;

    private String receiverPhone;

    private String address;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
