package com.projectmanager.controller;

import com.projectmanager.exception.ApiException.*;
import com.projectmanager.model.User;
import com.projectmanager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired private UserRepository userRepository;

    // GET /api/users — ADMIN sees all users (for assigning tasks)
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new NotFoundException("User not found"));
        if (user.getRole() != User.Role.ADMIN)
            throw new ForbiddenException("Only ADMIN can list all users");
        return ResponseEntity.ok(userRepository.findAll());
    }

    // GET /api/users/me — get own profile
    @GetMapping("/me")
    public ResponseEntity<User> getMe(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new NotFoundException("User not found"));
        return ResponseEntity.ok(user);
    }
}
