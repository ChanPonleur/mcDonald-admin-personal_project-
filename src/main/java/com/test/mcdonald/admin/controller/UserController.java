package com.test.mcdonald.admin.controller;

import com.test.mcdonald.admin.entity.User;
import com.test.mcdonald.admin.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/admin/userctrl")
    public String showOrUpdateTable(Model model) {
        model.addAttribute("users", userService.getAllUser());
        return "user/list";
    }

    @GetMapping(path = "/admin/userctrl", params = "dialog=detail")
    public String getUserInfoUI(@RequestParam Long id, Model model) {
        model.addAttribute("user", userService.getUserById(id));
        return "user/detail";
    }

    @GetMapping(path = "/admin/userctrl", params = "dialog=edit")
    public String getEditUserUI(@RequestParam Long id, Model model) {
        model.addAttribute("user", userService.getUserById(id));
        return "user/edit";
    }

    @PostMapping("/admin/userctrl/update")
    public String editUserItem(User user) {
        userService.editUser(user);
        return "redirect:/admin/userctrl";
    }
}