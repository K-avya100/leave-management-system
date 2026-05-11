package com.example.leavesystem.controller;

import com.example.leavesystem.model.Leave;
import com.example.leavesystem.repository.LeaveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ReportController {

    @Autowired
    private LeaveRepository leaveRepository;

    @GetMapping("/reports")
    public String showReports(Model model) {
        model.addAttribute("leaves", leaveRepository.findAll());
        return "reports";
    }
}