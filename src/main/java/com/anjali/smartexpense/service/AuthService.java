package com.anjali.smartexpense.service;

import com.anjali.smartexpense.config.JwtUtil;
import com.anjali.smartexpense.model.User;
import com.anjali.smartexpense.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
   @Autowired
   private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public String register(User user){
        User existingUser = userRepository.findByEmail(user.getEmail());

        if(existingUser != null){
            return "User Already exists";
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        return "User registered successfully";
    }
    public String login(String email, String password) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            return "User not found";
        }

        boolean isPasswordMatch = passwordEncoder.matches(password, user.getPassword());

        if (!isPasswordMatch) {
            return "Invalid password";
        }

        return jwtUtil.generateToken(user.getEmail());
    }
}
