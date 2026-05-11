package com.example.leavesystem.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.leavesystem.model.Leave;
import com.example.leavesystem.model.User;
import com.example.leavesystem.repository.LeaveRepository;
import com.example.leavesystem.repository.UserRepository;
import com.example.leavesystem.service.EmailService;

import jakarta.servlet.http.HttpSession;

import java.util.List;

@Controller
public class LeaveController {

    @Autowired
    private LeaveRepository leaveRepo;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    // Show apply page
    @GetMapping("/apply")
    public String showForm(HttpSession session) {
        if (session.getAttribute("loggedUser") == null) {
            return "redirect:/login";
        }
        return "apply";
    }

    // Apply leave
    @PostMapping("/apply")
    public String applyLeave(Leave leave, HttpSession session) {

        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login";
        }

        // Validate dates
        if (leave.getFromDate().isAfter(leave.getToDate())) {
            return "redirect:/apply";
        }

        // Calculate number of days
        long days = java.time.temporal.ChronoUnit.DAYS.between(
                leave.getFromDate(), leave.getToDate()
        ) + 1;

        // Check leave balance
        if (user.getLeaveBalance() < days) {
            return "redirect:/apply";
        }

        leave.setUser(user);
        leave.setStatus("PENDING");

        leaveRepo.save(leave);

        // Email to manager when leave is applied
        if (leave.getManagerEmail() != null && !leave.getManagerEmail().isBlank()) {
            emailService.sendEmail(
                    leave.getManagerEmail(),
                    "New Leave Application",
                    "A new leave request has been submitted by " + user.getName()
                            + "\nFrom: " + leave.getFromDate()
                            + "\nTo: " + leave.getToDate()
                            + "\nReason: " + leave.getReason()
            );
        }

        return "redirect:/";
    }

    // View leave history
    @GetMapping("/history")
    public String viewHistory(Model model, HttpSession session) {

        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login";
        }

        List<Leave> leaves = leaveRepo.findByUserId(user.getId());
        model.addAttribute("leaves", leaves);

        return "history";
    }

    // Withdraw leave
    @GetMapping("/withdraw/{id}")
    public String withdrawLeave(@PathVariable Long id, HttpSession session) {

        User sessionUser = (User) session.getAttribute("loggedUser");

        if (sessionUser == null) {
            return "redirect:/login";
        }

        // Reload fresh user data from DB
        User user = userRepository.findById(sessionUser.getId()).orElseThrow();

        Leave leave = leaveRepo.findById(id).orElseThrow();

        // Only owner can withdraw
        if (!leave.getUser().getId().equals(user.getId())) {
            return "redirect:/history";
        }

        // Only pending requests can be withdrawn
        if ("PENDING".equals(leave.getStatus())) {

            // Get manager email from leave record
            String managerEmail = leave.getManagerEmail();

            // If not available, use the employee's saved manager email
            if (managerEmail == null || managerEmail.isBlank()) {
                managerEmail = user.getManagerEmail();
            }

            // Delete leave request
            leaveRepo.delete(leave);

            // Send email to manager
            if (managerEmail != null && !managerEmail.isBlank()) {
                emailService.sendEmail(
                        managerEmail,
                        "Leave Withdrawn",
                        "Leave request has been withdrawn by " + user.getName()
                );
            }
        }

        return "redirect:/history";
    }

    // Manager dashboard
    @GetMapping("/manager")
    public String managerDashboard(Model model, HttpSession session) {

        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login";
        }

        if (!"MANAGER".equals(user.getRole())) {
            return "redirect:/";
        }

        List<Leave> leaves = leaveRepo.findByStatus("PENDING");
        model.addAttribute("leaves", leaves);

        return "manager";
    }

    // Approve leave
    @GetMapping("/approve/{id}")
    public String approveLeave(@PathVariable Long id, HttpSession session) {

        User manager = (User) session.getAttribute("loggedUser");

        if (manager == null || !"MANAGER".equals(manager.getRole())) {
            return "redirect:/login";
        }

        Leave leave = leaveRepo.findById(id).orElseThrow();

        long days = java.time.temporal.ChronoUnit.DAYS.between(
                leave.getFromDate(), leave.getToDate()
        ) + 1;

        User emp = leave.getUser();

        // Check leave balance
        if (emp.getLeaveBalance() < days) {
            return "redirect:/manager";
        }

        // Deduct leave balance
        emp.setLeaveBalance(emp.getLeaveBalance() - (int) days);
        userRepository.save(emp);

        // Update leave status
        leave.setStatus("APPROVED");
        leaveRepo.save(leave);

        // Email to employee
        emailService.sendEmail(
                emp.getEmail(),
                "Leave Approved",
                "Your leave request from " + leave.getFromDate()
                        + " to " + leave.getToDate()
                        + " has been approved."
        );

        return "redirect:/manager";
    }

    // Reject leave
    @GetMapping("/reject/{id}")
    public String rejectLeave(@PathVariable Long id, HttpSession session) {

        User manager = (User) session.getAttribute("loggedUser");

        if (manager == null || !"MANAGER".equals(manager.getRole())) {
            return "redirect:/login";
        }

        Leave leave = leaveRepo.findById(id).orElseThrow();

        // Update leave status
        leave.setStatus("REJECTED");
        leaveRepo.save(leave);

        // Email to employee
        emailService.sendEmail(
                leave.getUser().getEmail(),
                "Leave Rejected",
                "Your leave request from " + leave.getFromDate()
                        + " to " + leave.getToDate()
                        + " has been rejected."
        );

        return "redirect:/manager";
    }
}