package com.test.mcdonald.admin.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MenuAdminReadResult {

    private Long id;

    private String name;

    private String category;

    private String description;

    private BigDecimal price;

    private String image;

    private Integer stock;

    private Integer sales;

    private boolean combo;

    private Integer status;

    private Integer sort;
}