package com.example.leavesystem.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.leavesystem.model.User;
import com.example.leavesystem.repository.UserRepository;

@Component
public class LeaveCreditScheduler {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    // Automatically runs on the 1st day of every month at 9:00 AM
    @Scheduled(cron = "0 0 9 1 * ?")
    public void creditMonthlyLeave() {

        // Get all users
        List<User> users = userRepository.findAll();

        // Credit 2 leave days to each user
        for (User user : users) {

            // Add 2 leave days
            user.setLeaveBalance(user.getLeaveBalance() + 2);

            // Save updated balance
            userRepository.save(user);

            // Send email notification
            emailService.sendEmail(
                    user.getEmail(),
                    "Monthly Leave Credit",
                    "Dear " + user.getName()
                            + ",\n\n2 leave days have been credited to your account."
                            + "\nCurrent Leave Balance: " + user.getLeaveBalance()
                            + "\n\nRegards,\nLeave Management System"
            );
        }
    }
}