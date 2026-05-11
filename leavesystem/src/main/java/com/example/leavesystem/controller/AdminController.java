package com.example.leavesystem.controller;

import com.example.leavesystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/admin")
    public String showAdminDashboard(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin";
    }
}