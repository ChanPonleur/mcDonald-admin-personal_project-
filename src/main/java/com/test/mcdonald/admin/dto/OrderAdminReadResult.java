package com.test.mcdonald.admin.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class OrderAdminReadResult {

    private Long id;

    private String orderNo;

    private Long userId;

    private String username;

    private Integer orderType;

    private BigDecimal payAmount;

    private Integer status;
}
