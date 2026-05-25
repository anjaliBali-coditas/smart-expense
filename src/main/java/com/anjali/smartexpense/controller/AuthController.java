package com.anjali.smartexpense.controller;

import com.anjali.smartexpense.dto.LoginRequest;
import com.anjali.smartexpense.model.User;
import com.anjali.smartexpense.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

        @Autowired
        private AuthService authService;

        @PostMapping("/register")
        public String register(@RequestBody User user){
            return authService.register(user);
        }

        @PostMapping("/login")
        public String login(@RequestBody LoginRequest request){
            return authService.login(request.getEmail(), request.getPassword());
        }
    }
