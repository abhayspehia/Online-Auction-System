package com.auction.controller;

import com.auction.model.User;
import com.auction.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserRestController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        try {
            String roleStr = body.getOrDefault("role", "BUYER").toUpperCase();
            User.Role role = User.Role.valueOf(roleStr);
            User user = userService.register(
                body.get("username"),
                body.get("email"),
                body.get("password"),
                role
            );
            return ResponseEntity.ok(Map.of(
                "success", true,
                "username", user.getUsername(),
                "role", user.getRole()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", e.getMessage()));
        }
    }
}
