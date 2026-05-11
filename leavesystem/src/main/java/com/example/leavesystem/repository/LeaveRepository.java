package com.example.leavesystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.leavesystem.model.Leave;
import java.util.List;

public interface LeaveRepository extends JpaRepository<Leave, Long> {

    // 👉 For user history
    List<Leave> findByUserId(Long userId);

    // 👉 NEW: For manager dashboard (pending leaves)
    List<Leave> findByStatus(String status);

}