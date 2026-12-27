package com.test.mcdonald.admin.service;

import com.test.mcdonald.admin.dto.UserAdminReadResult;
import com.test.mcdonald.admin.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    void getAllUser() {
        List<UserAdminReadResult> users = userService.getAllUser();
        assertFalse(users.isEmpty());
        users.forEach(user -> assertNotNull(user.getUsername()));
    }

    @Test
    void getUserById() {
        User user = userService.getUserById(1L);
        assertNotNull(user);
        assertEquals("张三", user.getUsername());

        assertNull(userService.getUserById(999999L));
    }

    @Test
    void editUser() {
        User user = userService.getUserById(1L);
        user.setUsername("测试昵称");
        user.setPassword("new-password");
        user.setAddress("广州市天河区测试路1号");
        assertEquals(1, userService.editUser(user));

        User updated = userService.getUserById(1L);
        assertEquals("测试昵称", updated.getUsername());
        assertEquals("new-password", updated.getPassword());
        assertEquals("广州市天河区测试路1号", updated.getAddress());
        assertNotNull(updated.getUpdateTime());
    }

    @Test
    void toUserAdminReadResult() {
        User user = userService.getUserById(1L);
        UserAdminReadResult result = userService.toUserAdminReadResult(user);
        assertEquals(user.getId(), result.getId());
        assertEquals(user.getUsername(), result.getUsername());
        assertEquals(user.getPhone(), result.getPhone());
        assertEquals(user.getGender(), result.getGender());
        assertEquals(user.getAddress(), result.getAddress());
        assertEquals(user.getBalance(), result.getBalance());
    }

    @Test
    void editUserBalance() {
        User user = userService.getUserById(1L);
        user.setBalance(new BigDecimal("999.99"));
        assertEquals(1, userService.editUser(user));

        User updated = userService.getUserById(1L);
        assertEquals(new BigDecimal("999.99"), updated.getBalance());
    }
}