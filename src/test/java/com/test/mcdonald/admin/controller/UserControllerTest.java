package com.test.mcdonald.admin.controller;

import com.test.mcdonald.admin.entity.User;
import com.test.mcdonald.admin.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Test
    void showOrUpdateTable() throws Exception {
        mockMvc.perform(get("/admin/userctrl"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/list"))
                .andExpect(model().attribute("users", hasSize(3)));
    }

    @Test
    void getUserInfoUI() throws Exception {
        mockMvc.perform(get("/admin/userctrl")
                        .param("dialog", "detail")
                        .param("id", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/detail"))
                .andExpect(model().attribute("user", hasProperty("username", is("张三"))));
    }

    @Test
    void getEditUserUI() throws Exception {
        mockMvc.perform(get("/admin/userctrl")
                        .param("dialog", "edit")
                        .param("id", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/edit"))
                .andExpect(model().attribute("user", hasProperty("phone", is("13900139001"))));
    }

    @Test
    void editUserItem() throws Exception {
        mockMvc.perform(post("/admin/userctrl/update")
                        .param("id", "1")
                        .param("username", "改名测试")
                        .param("password", "new-pw-123")
                        .param("phone", "13800138000")
                        .param("gender", "1")
                        .param("address", "深圳市南山区测试大道9号")
                        .param("balance", "88.88"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/userctrl"));

        User updated = userService.getUserById(1L);
        assertNotNull(updated);
        assertEquals("改名测试", updated.getUsername());
        assertEquals("new-pw-123", updated.getPassword());
        assertEquals("深圳市南山区测试大道9号", updated.getAddress());
        assertEquals(new BigDecimal("88.88"), updated.getBalance());
    }
}