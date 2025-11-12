package com.example.leavemanagement.repository;

import com.example.leavemanagement.model.Department;
import com.example.leavemanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = 'MANAGER'")
    List<User> findAllManagers();
    
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = 'MANAGER' AND u.department = :department")
    List<User> findManagersByDepartment(@Param("department") Department department);
}



