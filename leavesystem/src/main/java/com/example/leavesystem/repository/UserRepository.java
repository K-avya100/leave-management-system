package com.example.leavesystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.leavesystem.model.User;

import java.util.Optional;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    // 👉 For login
    Optional<User> findByEmail(String email);

    // 👉 Check if email already exists (for registration validation)
    boolean existsByEmail(String email);

    // 👉 For role-based features (manager/admin)
    List<User> findByRole(String role);
}