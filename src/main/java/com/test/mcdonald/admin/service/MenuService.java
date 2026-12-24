package com.test.mcdonald.admin.service;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.test.mcdonald.admin.dto.MenuAdminReadResult;
import com.test.mcdonald.admin.entity.Menu;
import com.test.mcdonald.admin.mapper.MenuMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class MenuService {

    private final MenuMapper menuMapper;

    @Value("${app.upload-dir}")
    private String uploadDir;

    public MenuService(MenuMapper menuMapper) {
        this.menuMapper = menuMapper;
    }

    public String uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件为空");
        }
        String original = file.getOriginalFilename();
        int dot = original == null ? -1 : original.lastIndexOf('.');
        String ext = dot < 0 ? "" : original.substring(dot).toLowerCase(Locale.ROOT);
        if (!Set.of(".png", ".jpg", ".jpeg", ".gif", ".webp").contains(ext)) {
            throw new IllegalArgumentException("仅支持 png/jpg/jpeg/gif/webp 图片");
        }
        String filename = UUID.randomUUID() + ext;
        try {
            Path dir = Path.of(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(filename));
        } catch (IOException e) {
            throw new UncheckedIOException("图片保存失败", e);
        }
        return "/img/menu/" + filename;
    }

    public List<String> getCategory() {
        return new QueryChainWrapper<>(menuMapper)
                .select("DISTINCT category")
                .list().stream().map(Menu::getCategory).toList();
    }

    public List<Menu> getByCategory(String category) {
        return new LambdaQueryChainWrapper<>(menuMapper)
                .eq(Menu::getCategory, category)
                .list();
    }

    public Menu getById(Long id) {
        return menuMapper.selectById(id);
    }

    public List<Menu> getByName(String name) {
        return new LambdaQueryChainWrapper<>(menuMapper)
                .like(Menu::getName, name)
                .list();
    }

    public List<Menu> getAll() {
        return menuMapper.selectList(null);
    }

    public List<Menu> search(String category, String keyword) {
        return new LambdaQueryChainWrapper<>(menuMapper)
                .eq(category != null && !category.isBlank(), Menu::getCategory, category)
                .like(keyword != null && !keyword.isBlank(), Menu::getName, keyword)
                .orderByAsc(Menu::getSort)
                .list();
    }

    public int createNew(Menu menu) {
        menu.setCreateTime(LocalDateTime.now());
        menu.setUpdateTime(LocalDateTime.now());
        return menuMapper.insert(menu);
    }

    public int edit(Menu menu) {
        menu.setUpdateTime(LocalDateTime.now());
        return menuMapper.updateById(menu);
    }

    public int delete(Long id) {
        return menuMapper.deleteById(id);
    }

    public MenuAdminReadResult toMenuAdminReadResult(Menu menu) {
        MenuAdminReadResult result = new MenuAdminReadResult();
        result.setId(menu.getId());
        result.setName(menu.getName());
        result.setCategory(menu.getCategory());
        result.setDescription(menu.getDescription());
        result.setPrice(menu.getPrice());
        result.setImage(menu.getImage());
        result.setStock(menu.getStock());
        result.setSales(menu.getSales());
        result.setCombo(menu.getIsCombo() != null && menu.getIsCombo() == 1);
        result.setStatus(menu.getStatus());
        result.setSort(menu.getSort());
        return result;
    }

    public int changeStatus(Long id, Integer status) {
        return new LambdaUpdateChainWrapper<>(menuMapper)
                .set(Menu::getStatus, status)
                .set(Menu::getUpdateTime, LocalDateTime.now())
                .eq(Menu::getId, id)
                .update() ? 1 : 0;
    }
}