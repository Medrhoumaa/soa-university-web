package com.example.auth;

import com.example.auth.model.User;
import com.example.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class AuthServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(AuthServiceApplication.class, args);
  }

  @Bean
  CommandLineRunner seedUsers(UserRepository repo) {
    return args -> {
      repo.findByUsername("admin").orElseGet(() -> repo.save(new User(null, "admin", "admin")));
    };
  }
}
