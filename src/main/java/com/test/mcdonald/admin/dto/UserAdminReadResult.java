package com.test.mcdonald.admin.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UserAdminReadResult {

    private Long id;

    private String username;

    private String phone;

    private Integer gender;

    private String address;

    private BigDecimal balance;
}