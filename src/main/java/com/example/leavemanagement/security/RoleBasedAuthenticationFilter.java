package com.example.leavemanagement.security;

import com.example.leavemanagement.model.Role;
import com.example.leavemanagement.model.User;
import com.example.leavemanagement.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RoleBasedAuthenticationFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    public RoleBasedAuthenticationFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Only check on login processing
        if (request.getRequestURI().equals("/login") && "POST".equals(request.getMethod())) {
            String expectedRole = request.getParameter("expectedRole");
            String username = request.getParameter("username");

            // If expectedRole is provided, we'll validate after authentication
            if (expectedRole != null && !expectedRole.isEmpty() && username != null && !username.isEmpty()) {
                request.setAttribute("expectedRole", expectedRole);
            }
        }

        filterChain.doFilter(request, response);

        // After authentication, check if role matches
        if (request.getRequestURI().equals("/login") && "POST".equals(request.getMethod())) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String expectedRole = (String) request.getAttribute("expectedRole");

            if (auth != null && auth.isAuthenticated() && expectedRole != null) {
                String username = auth.getName();
                Optional<User> userOpt = userRepository.findByUsername(username);

                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    Set<String> userRoles = user.getRoles().stream()
                            .map(Role::getName)
                            .collect(Collectors.toSet());

                    // Check if user has the expected role
                    boolean hasExpectedRole = userRoles.contains(expectedRole);

                    if (!hasExpectedRole) {
                        // Clear authentication
                        SecurityContextHolder.clearContext();
                        // Redirect to login with error
                        response.sendRedirect("/login?error=true&role=" + expectedRole);
                        return;
                    }
                }
            }
        }
    }
}
