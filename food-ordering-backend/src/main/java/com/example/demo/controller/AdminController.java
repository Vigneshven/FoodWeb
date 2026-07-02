package com.example.demo.controller;

import com.example.demo.model.AdminStats;
import com.example.demo.model.User;
import com.example.demo.service.AdminService;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin("*")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserService userService;

    @GetMapping("/stats")
    public AdminStats getAdminStats() {
        return adminService.getAdminStats();
    }

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @PutMapping("/users/{userId}/toggle-block")
    public Map<String, Object> toggleUserBlock(@PathVariable int userId) {
        boolean changed = userService.toggleUserBlock(userId);
        User updatedUser = userService.getUserById(userId);
        return Map.of(
                "userId", userId,
                "success", changed,
                "blocked", updatedUser != null && updatedUser.isBlocked());
    }
}