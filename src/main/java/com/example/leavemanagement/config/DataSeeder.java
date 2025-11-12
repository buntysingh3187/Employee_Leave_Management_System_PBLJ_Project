package com.example.leavemanagement.config;

import com.example.leavemanagement.model.*;
import com.example.leavemanagement.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.EnumSet;
import java.util.Set;

@Configuration
public class DataSeeder {

    @Value("${app.default.leave.casual:12}")
    private int defaultCasual;

    @Value("${app.default.leave.sick:10}")
    private int defaultSick;

    @Value("${app.default.leave.earned:15}")
    private int defaultEarned;

    @Bean
    CommandLineRunner seed(
            RoleRepository roleRepository,
            DepartmentRepository departmentRepository,
            UserRepository userRepository,
            LeaveBalanceRepository leaveBalanceRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            // Only seed if database is completely empty (no users exist)
            if (userRepository.count() > 0) {
                System.out.println("Database already contains users. Skipping seeding.");
                return;
            }
            
            System.out.println("Database is empty. Seeding initial data with plain text passwords...");
            
            // Roles (HR removed - ADMIN handles HR functions)
            String[] roles = {"EMPLOYEE", "MANAGER", "ADMIN"};
            for (String r : roles) {
                roleRepository.findByName(r).orElseGet(() -> {
                    Role role = new Role();
                    role.setName(r);
                    return roleRepository.save(role);
                });
            }

            // Departments
            Department eng = departmentRepository.findByName("Engineering").orElseGet(() -> {
                Department d = new Department();
                d.setName("Engineering");
                return departmentRepository.save(d);
            });
            Department hr = departmentRepository.findByName("HR").orElseGet(() -> {
                Department d = new Department();
                d.setName("HR");
                return departmentRepository.save(d);
            });
            Department finance = departmentRepository.findByName("Finance").orElseGet(() -> {
                Department d = new Department();
                d.setName("Finance");
                return departmentRepository.save(d);
            });
            Department sales = departmentRepository.findByName("Sales").orElseGet(() -> {
                Department d = new Department();
                d.setName("Sales");
                return departmentRepository.save(d);
            });
            Department marketing = departmentRepository.findByName("Marketing").orElseGet(() -> {
                Department d = new Department();
                d.setName("Marketing");
                return departmentRepository.save(d);
            });
            Department operations = departmentRepository.findByName("Operations").orElseGet(() -> {
                Department d = new Department();
                d.setName("Operations");
                return departmentRepository.save(d);
            });
            Department it = departmentRepository.findByName("IT").orElseGet(() -> {
                Department d = new Department();
                d.setName("IT");
                return departmentRepository.save(d);
            });

            // Admin user with all permissions
            User admin = new User();
            admin.setUsername("admin");
            admin.setFullName("System Admin");
            admin.setEmail("admin@gmail.com");
            admin.setDepartment(hr);
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRoles(Set.of(
                    roleRepository.findByName("ADMIN").get()
            ));
            admin = userRepository.save(admin);
            createDefaultBalances(leaveBalanceRepository, admin);
            
            System.out.println("Database seeding completed successfully!");
        };
    }

    private void createDefaultBalances(LeaveBalanceRepository repo, User user) {
        // Check if balances already exist for this user
        if (!repo.findByUser(user).isEmpty()) {
            return; // Skip if balances already exist
        }
        
        for (LeaveType t : EnumSet.allOf(LeaveType.class)) {
            LeaveBalance b = new LeaveBalance();
            b.setUser(user);
            b.setLeaveType(t);
            int days = switch (t) {
                case CASUAL -> defaultCasual;
                case SICK -> defaultSick;
                case EARNED -> defaultEarned;
            };
            b.setRemainingDays(days);
            repo.save(b);
        }
    }
}


