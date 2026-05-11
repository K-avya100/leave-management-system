package com.example.leavesystem.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.example.leavesystem.model.User;
import com.example.leavesystem.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepo;

    // 👉 Show registration page
    @GetMapping("/register")
    public String showRegister() {
        return "register";
    }

    // 👉 Handle registration
    @PostMapping("/register")
    public String register(User user) {

        if (userRepo.existsByEmail(user.getEmail())) {
            return "register";
        }

        userRepo.save(user);
        return "redirect:/login";
    }

    // 👉 Show login page
    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    // 👉 Handle login
    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session) {

        User user = userRepo.findByEmail(email).orElse(null);

        if (user != null && user.getPassword().equals(password)) {
            session.setAttribute("loggedUser", user);
            return "redirect:/";
        }

        return "login";
    }

    // 👉 Logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // ==============================
    // 🔥 NEW: Change Password
    // ==============================

    // 👉 Show change password page
    @GetMapping("/change-password")
    public String showChangePassword(HttpSession session) {

        if (session.getAttribute("loggedUser") == null) {
            return "redirect:/login";
        }

        return "change-password";
    }

    // 👉 Handle change password
    @PostMapping("/change-password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 HttpSession session) {

        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login";
        }

        // ❗ validate old password
        if (!user.getPassword().equals(oldPassword)) {
            return "redirect:/change-password";
        }

        // 🔥 update password
        user.setPassword(newPassword);
        userRepo.save(user);

        // update session
        session.setAttribute("loggedUser", user);

        return "redirect:/";
    }
}