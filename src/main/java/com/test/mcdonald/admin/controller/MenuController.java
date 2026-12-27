package com.test.mcdonald.admin.controller;

import com.test.mcdonald.admin.entity.Menu;
import com.test.mcdonald.admin.service.MenuService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/")
    public String index() {
        return "forward:/index.html";
    }

    @GetMapping("/admin/menu")
    public String showOrUpdateTable(@RequestParam(required = false) String category,
                                    @RequestParam(required = false) String keyword,
                                    Model model) {
        model.addAttribute("menus", menuService.search(category, keyword));
        model.addAttribute("categories", menuService.getCategory());
        model.addAttribute("category", category);
        model.addAttribute("keyword", keyword);
        return "menu/list";
    }

    @GetMapping("/admin/menu/detail")
    public String getMenuInfoUI(@RequestParam Long id, Model model) {
        model.addAttribute("menu", menuService.toMenuAdminReadResult(menuService.getById(id)));
        return "menu/detail";
    }

    @GetMapping("/admin/menu/edit")
    public String getEditMenuUI(@RequestParam Long id, Model model) {
        model.addAttribute("menu", menuService.getById(id));
        return "menu/edit";
    }

    @PostMapping("/admin/menu/add")
    public String addMenuItem(Menu menu, @RequestParam(required = false) MultipartFile imageFile) {
        if (imageFile != null && !imageFile.isEmpty()) {
            menu.setImage(menuService.uploadImage(imageFile));
        }
        menuService.createNew(menu);
        return "redirect:/admin/menu";
    }

    @PostMapping("/admin/menu/update")
    public String editMenuItem(Menu menu, @RequestParam(required = false) MultipartFile imageFile) {
        if (imageFile != null && !imageFile.isEmpty()) {
            menu.setImage(menuService.uploadImage(imageFile));
        }
        menuService.edit(menu);
        return "redirect:/admin/menu";
    }

    @PostMapping("/admin/menu/status")
    public String changeItemStatus(@RequestParam Long id, @RequestParam Integer status) {
        menuService.changeStatus(id, status);
        return "redirect:/admin/menu";
    }

    @PostMapping("/admin/menu/delete")
    public String deleteMenuItem(@RequestParam Long id) {
        menuService.delete(id);
        return "redirect:/admin/menu";
    }
}