package com.test.mcdonald.admin.service;

import com.test.mcdonald.admin.dto.MenuAdminReadResult;
import com.test.mcdonald.admin.entity.Menu;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class MenuServiceTest {

    @Autowired
    private MenuService menuService;

    @Test
    void getCategory() {
        List<String> categories = menuService.getCategory();
        assertFalse(categories.isEmpty());
        assertTrue(categories.contains("汉堡"));
    }

    @Test
    void getByCategory() {
        List<Menu> menus = menuService.getByCategory("汉堡");
        assertFalse(menus.isEmpty());
        menus.forEach(menu -> assertEquals("汉堡", menu.getCategory()));
    }

    @Test
    void getById() {
        Menu menu = menuService.getById(1L);
        assertNotNull(menu);
        assertEquals("巨无霸", menu.getName());
    }

    @Test
    void getByName() {
        List<Menu> menus = menuService.getByName("薯条");
        assertFalse(menus.isEmpty());
        menus.forEach(menu -> assertTrue(menu.getName().contains("薯条")));
    }

    @Test
    void getAll() {
        List<Menu> menus = menuService.getAll();
        assertFalse(menus.isEmpty());
    }

    @Test
    void createNew() {
        Menu menu = buildTestMenu();
        assertEquals(1, menuService.createNew(menu));
        assertNotNull(menu.getId());

        Menu saved = menuService.getById(menu.getId());
        assertNotNull(saved);
        assertEquals("测试汉堡", saved.getName());
        assertNotNull(saved.getCreateTime());
        assertNotNull(saved.getUpdateTime());
    }

    @Test
    void edit() {
        Menu menu = menuService.getById(1L);
        menu.setPrice(new BigDecimal("33.50"));
        assertEquals(1, menuService.edit(menu));

        Menu updated = menuService.getById(1L);
        assertEquals(new BigDecimal("33.50"), updated.getPrice());
        assertNotNull(updated.getUpdateTime());
    }

    @Test
    void delete() {
        Menu menu = buildTestMenu();
        menuService.createNew(menu);
        Long id = menu.getId();

        assertEquals(1, menuService.delete(id));
        assertNull(menuService.getById(id));
    }

    @Test
    void toMenuAdminReadResult() {
        Menu menu = menuService.getById(1L);
        MenuAdminReadResult result = menuService.toMenuAdminReadResult(menu);
        assertEquals(menu.getId(), result.getId());
        assertEquals(menu.getName(), result.getName());
        assertEquals(menu.getCategory(), result.getCategory());
        assertEquals(menu.getDescription(), result.getDescription());
        assertEquals(menu.getPrice(), result.getPrice());
        assertEquals(menu.getImage(), result.getImage());
        assertEquals(menu.getStock(), result.getStock());
        assertEquals(menu.getSales(), result.getSales());
        assertFalse(result.isCombo());
        assertEquals(menu.getStatus(), result.getStatus());
        assertEquals(menu.getSort(), result.getSort());

        Menu combo = menuService.getById(13L);
        assertTrue(menuService.toMenuAdminReadResult(combo).isCombo());
    }

    @Test
    void changeStatus() {
        assertEquals(1, menuService.changeStatus(1L, 0));
        assertEquals(0, menuService.getById(1L).getStatus());

        assertEquals(1, menuService.changeStatus(1L, 1));
        assertEquals(1, menuService.getById(1L).getStatus());
    }

    private Menu buildTestMenu() {
        Menu menu = new Menu();
        menu.setName("测试汉堡");
        menu.setCategory("汉堡");
        menu.setDescription("集成测试用商品");
        menu.setPrice(new BigDecimal("1.00"));
        menu.setImage("/img/menu/test.png");
        menu.setStock(10);
        menu.setSales(0);
        menu.setIsCombo(0);
        menu.setStatus(1);
        menu.setSort(999);
        return menu;
    }
}