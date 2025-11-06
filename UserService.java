package com.example.ticketing.service;

import com.example.ticketing.model.User;
import com.example.ticketing.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Set;

@Service
public class UserService {
    private final UserRepository userRepo;
    private final BCryptPasswordEncoder encoder;

    public UserService(UserRepository userRepo, BCryptPasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    public User register(String name, String email, String password, Set<String> roles) {
        if (userRepo.existsByEmail(email)) throw new RuntimeException("Email exists");
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(encoder.encode(password));
        u.setRoles(roles);
        return userRepo.save(u);
    }
}
