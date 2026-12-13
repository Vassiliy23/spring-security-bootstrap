package ru.kata.spring.boot_security.demo.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.entity.User;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.HashSet;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RoleRepository roleRepository;

    public AdminController(UserService userService, RoleRepository roleRepository) {
        this.userService = userService;
        this.roleRepository = roleRepository;
    }

    @ModelAttribute("currentUser")
    public User currentUser(@AuthenticationPrincipal User principal) {
        return principal;
    }

    @GetMapping
    public String showAllUsers(@AuthenticationPrincipal User currentUser, Model model) {
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("allUsers", userService.getAllUsers());
        return "all-users-admin";
    }
    @GetMapping("/addNewUser")
    public String addNewUser(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("allRoles", roleRepository.findAll());
        return "user-info-admin";
    }

    @GetMapping("/updateInfo")
    public String updateInfo(@RequestParam("userId") int id, Model model) {
        model.addAttribute("user", userService.findUserById(id));
        model.addAttribute("allRoles", roleRepository.findAll());
        return "user-info-admin";
    }

    @PostMapping("/saveUser")
    public String saveUser(@ModelAttribute("user") User user,
                           @RequestParam(value = "roleIds", required = false) List<Integer> roleIds,
                           Model model) {
        if (roleIds != null) {
            user.setRoles(new HashSet<>(roleRepository.findAllById(roleIds)));
        }
        if (user.getId() != 0) {
            userService.updateUser(user);
        } else if (!userService.saveUser(user)) {
            model.addAttribute("error", "Такой логин уже занят");
            model.addAttribute("allRoles", roleRepository.findAll());
            return "user-info-admin";
        }
        return "redirect:/admin";
    }

    @PostMapping("/deleteUser")
    public String deleteUser(@RequestParam("userId") int id) {
        userService.deleteUser(id);
        return "redirect:/admin";
    }
}
