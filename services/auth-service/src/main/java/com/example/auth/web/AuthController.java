package com.example.auth.web;

import com.example.auth.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
public class AuthController {

  private final UserRepository userRepository;

  public AuthController(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @GetMapping("/health")
  public Map<String, Object> health() {
    return Map.of("status", "ok", "service", "auth-service");
  }

  @PostMapping("/auth/login")
  public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
    String username = body.getOrDefault("username", "").trim();
    String password = body.getOrDefault("password", "").trim();
    if (username.isEmpty() || password.isEmpty()) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(Map.of("error", "username/password required"));
    }

    var userOpt = userRepository.findByUsername(username);
    if (userOpt.isEmpty() || !userOpt.get().getPassword().equals(password)) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(Map.of("error", "invalid credentials"));
    }

    // Demo token (NOT secure) - just to unblock your UI/tests
    String token = "demo-" + username + "-" + Instant.now().getEpochSecond();
    return ResponseEntity.ok(Map.of(
      "token", token,
      "token_type", "demo",
      "username", username
    ));
  }
}
