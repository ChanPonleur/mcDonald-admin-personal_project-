package com.test.mcdonald.admin.controller;

import com.test.mcdonald.admin.entity.Menu;
import com.test.mcdonald.admin.service.MenuService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MenuControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MenuService menuService;

    @Test
    void index() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("forward:/index.html"));
    }

    @Test
    void showOrUpdateTable() throws Exception {
        mockMvc.perform(get("/admin/menu"))
                .andExpect(status().isOk())
                .andExpect(view().name("menu/list"))
                .andExpect(model().attribute("menus", hasSize(15)))
                .andExpect(model().attribute("categories", not(hasSize(0))));

        mockMvc.perform(get("/admin/menu").param("category", "汉堡"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("menus", hasSize(4)))
                .andExpect(model().attribute("category", is("汉堡")));

        mockMvc.perform(get("/admin/menu").param("keyword", "鸡"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("menus", hasSize(3)))
                .andExpect(model().attribute("keyword", is("鸡")));
    }

    @Test
    void getMenuInfoUI() throws Exception {
        mockMvc.perform(get("/admin/menu/detail").param("id", "13"))
                .andExpect(status().isOk())
                .andExpect(view().name("menu/detail"))
                .andExpect(model().attribute("menu", hasProperty("name", is("巨无霸超值套餐"))))
                .andExpect(model().attribute("menu", hasProperty("combo", is(true))));
    }

    @Test
    void getEditMenuUI() throws Exception {
        mockMvc.perform(get("/admin/menu/edit").param("id", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("menu/edit"))
                .andExpect(model().attribute("menu", hasProperty("name", is("巨无霸"))));
    }

    @Test
    void addMenuItem() throws Exception {
        mockMvc.perform(post("/admin/menu/add")
                        .param("name", "控制器测试汉堡")
                        .param("category", "汉堡")
                        .param("description", "controller 测试新增")
                        .param("price", "12.34")
                        .param("stock", "5")
                        .param("sales", "0")
                        .param("isCombo", "0")
                        .param("status", "1")
                        .param("sort", "998"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/menu"));

        Menu added = menuService.getByName("控制器测试汉堡").getFirst();
        assertNotNull(added);
        assertEquals(new BigDecimal("12.34"), added.getPrice());
        assertNotNull(added.getCreateTime());
    }

    @Test
    void editMenuItem() throws Exception {
        mockMvc.perform(post("/admin/menu/update")
                        .param("id", "1")
                        .param("name", "巨无霸(新)")
                        .param("category", "汉堡")
                        .param("price", "35.00")
                        .param("stock", "88")
                        .param("sales", "520")
                        .param("isCombo", "0")
                        .param("status", "1")
                        .param("sort", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/menu"));

        Menu updated = menuService.getById(1L);
        assertEquals("巨无霸(新)", updated.getName());
        assertEquals(new BigDecimal("35.00"), updated.getPrice());
    }

    @Test
    void changeItemStatus() throws Exception {
        mockMvc.perform(post("/admin/menu/status")
                        .param("id", "1")
                        .param("status", "0"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/menu"));

        assertEquals(0, menuService.getById(1L).getStatus());
    }

    @Test
    void deleteMenuItem() throws Exception {
        Menu menu = menuService.getById(15L);
        assertNotNull(menu);

        mockMvc.perform(post("/admin/menu/delete").param("id", "15"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/menu"));

        assertNull(menuService.getById(15L));
    }
}