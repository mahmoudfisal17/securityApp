package com.example.SecuirtyService.controller;

import com.example.SecuirtyService.cofiguration.JwtUtil;
import com.example.SecuirtyService.dtoRequest.UserRequest;
import com.example.SecuirtyService.entity.User;
import com.example.SecuirtyService.services.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil){
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> body){
        String username = body.get("username");
        String password = body.get("password");

        var user = userService.validateUser(username, password)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        var roles = user.getRoles().stream().map(r -> r.getName()).collect(Collectors.toList());
        var token = jwtUtil.generateToken(username, roles);

        return Map.of("token", token);
    }

    @PostMapping("/register")
    public Map<String, String> register(@RequestBody UserRequest request) {
        User user = userService.createUser(
                request.username(),
                request.password(),
                request.roles()
        );

        var roles = user.getRoles().stream().map(r -> r.getName()).collect(Collectors.toList());
        var token = jwtUtil.generateToken(user.getUsername(), roles);

        return Map.of(
                "message", "User created successfully",
                "token", token
        );
    }
}
