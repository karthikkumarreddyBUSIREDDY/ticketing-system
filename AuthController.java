package com.example.ticketing.controller;

import com.example.ticketing.model.User;
import com.example.ticketing.repository.UserRepository;
import com.example.ticketing.security.JwtUtil;
import com.example.ticketing.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final UserRepository userRepo;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder;

    public AuthController(UserService userService, UserRepository userRepo, JwtUtil jwtUtil, BCryptPasswordEncoder encoder) {
        this.userService = userService;
        this.userRepo = userRepo;
        this.jwtUtil = jwtUtil;
        this.encoder = encoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody Map<String,String> body) {
        String name = body.get("name");
        String email = body.get("email");
        String password = body.get("password");
        String role = body.getOrDefault("role","USER").toUpperCase();
        var user = userService.register(name,email,password, Set.of(role));
        return ResponseEntity.ok(Map.of("id", user.getId(), "email", user.getEmail()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String,String> body) {
        String email = body.get("email");
        String password = body.get("password");
        var optional = userRepo.findByEmail(email);
        if (optional.isEmpty()) return ResponseEntity.status(401).body(Map.of("error","Invalid credentials"));
        var user = optional.get();
        if (!encoder.matches(password, user.getPassword())) return ResponseEntity.status(401).body(Map.of("error","Invalid credentials"));
        var token = jwtUtil.generateToken(user.getEmail(), user.getRoles());
        return ResponseEntity.ok(Map.of("token", token, "roles", user.getRoles(), "email", user.getEmail()));
    }
}
