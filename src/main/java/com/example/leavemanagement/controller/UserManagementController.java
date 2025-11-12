package com.example.leavemanagement.controller;

import com.example.leavemanagement.model.*;
import com.example.leavemanagement.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class UserManagementController {

    @Autowired
    private com.example.leavemanagement.repository.UserRepository userRepository;

    @Autowired
    private com.example.leavemanagement.repository.RoleRepository roleRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private LeaveBalanceRepository leaveBalanceRepository;

    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/users")
    public String listUsers(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        return "admin-users";
    }

    @GetMapping("/users/add")
    public String showAddUserForm(Model model) {
        List<Department> departments = departmentRepository.findAll();
        model.addAttribute("departments", departments);
        return "admin-add-user";
    }

    @PostMapping("/users/add")
    public String addUser(@RequestParam String username,
                         @RequestParam String password,
                         @RequestParam String email,
                         @RequestParam String fullName,
                         @RequestParam Long departmentId,
                         @RequestParam String roleName,
                         RedirectAttributes redirectAttributes) {
        try {
            // Check if username already exists
            if (userRepository.findByUsername(username).isPresent()) {
                redirectAttributes.addFlashAttribute("error", "Username already exists!");
                return "redirect:/admin/users/add";
            }

            User user = new User();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));
            user.setEmail(email);
            user.setFullName(fullName);

            Department department = departmentRepository.findById(departmentId)
                    .orElseThrow(() -> new RuntimeException("Department not found"));
            user.setDepartment(department);

            // Initialize roles set if null
            if (user.getRoles() == null) {
                user.setRoles(new java.util.HashSet<>());
            }

            Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new RuntimeException("Role not found"));
            user.getRoles().add(role);

            userRepository.save(user);

            // Create default leave balances for new user
            createDefaultLeaveBalances(user);

            redirectAttributes.addFlashAttribute("success", 
                "User " + username + " created successfully with role " + roleName);
            return "redirect:/admin/users";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error creating user: " + e.getMessage());
            return "redirect:/admin/users/add";
        }
    }

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Don't allow deleting the current logged-in user
            if (user.getUsername().equals(org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication().getName())) {
                redirectAttributes.addFlashAttribute("error", "Cannot delete currently logged-in user!");
                return "redirect:/admin/users";
            }
            
            String username = user.getUsername();
            
            // Delete associated leave requests first (foreign key constraint)
            leaveRequestRepository.deleteAll(leaveRequestRepository.findByEmployee(user));
            
            // Delete associated leave balances (foreign key constraint)
            leaveBalanceRepository.deleteAll(leaveBalanceRepository.findByUser(user));
            
            // Now delete the user
            userRepository.delete(user);
            redirectAttributes.addFlashAttribute("success", "User " + username + " deleted successfully!");
            return "redirect:/admin/users";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting user: " + e.getMessage());
            return "redirect:/admin/users";
        }
    }

    private void createDefaultLeaveBalances(User user) {
        LeaveBalance casual = new LeaveBalance();
        casual.setUser(user);
        casual.setLeaveType(LeaveType.CASUAL);
        casual.setRemainingDays(12);
        leaveBalanceRepository.save(casual);

        LeaveBalance sick = new LeaveBalance();
        sick.setUser(user);
        sick.setLeaveType(LeaveType.SICK);
        sick.setRemainingDays(10);
        leaveBalanceRepository.save(sick);

        LeaveBalance earned = new LeaveBalance();
        earned.setUser(user);
        earned.setLeaveType(LeaveType.EARNED);
        earned.setRemainingDays(15);
        leaveBalanceRepository.save(earned);
    }
}
