package com.example.leavemanagement.controller;

import com.example.leavemanagement.model.Role;
import com.example.leavemanagement.model.User;
import com.example.leavemanagement.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;

    public AuthController(UserRepository userRepository, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam(value = "expectedRole", required = false) String expectedRole,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        try {
            // Authenticate user
            UsernamePasswordAuthenticationToken authToken = 
                new UsernamePasswordAuthenticationToken(username, password);
            Authentication authentication = authenticationManager.authenticate(authToken);

            // Get user from database
            Optional<User> userOpt = userRepository.findByUsername(username);
            if (userOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "User not found");
                return "redirect:/login?error=true" + (expectedRole != null ? "&role=" + expectedRole : "");
            }

            User user = userOpt.get();
            Set<String> userRoles = user.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet());

            // Validate role if expectedRole is provided
            if (expectedRole != null && !expectedRole.isEmpty()) {
                boolean hasExpectedRole = userRoles.contains(expectedRole);
                
                if (!hasExpectedRole) {
                    String errorMsg = "Access denied! You selected '" + expectedRole + "' login but your account is: " + 
                                    String.join(", ", userRoles);
                    return "redirect:/login?error=true&role=" + expectedRole + "&msg=" + errorMsg;
                }
            }

            // Set authentication in security context
            SecurityContextHolder.getContext().setAuthentication(authentication);
            HttpSession session = request.getSession(true);
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, 
                                SecurityContextHolder.getContext());

            // Redirect based on role
            if (userRoles.contains("ADMIN") || userRoles.contains("HR")) {
                return "redirect:/hr/overview";
            } else if (userRoles.contains("MANAGER")) {
                return "redirect:/manager/dashboard";
            } else if (userRoles.contains("EMPLOYEE")) {
                return "redirect:/employee/dashboard";
            }

            return "redirect:/home";

        } catch (BadCredentialsException e) {
            return "redirect:/login?error=true" + (expectedRole != null ? "&role=" + expectedRole : "");
        } catch (Exception e) {
            return "redirect:/login?error=true" + (expectedRole != null ? "&role=" + expectedRole : "");
        }
    }
}



