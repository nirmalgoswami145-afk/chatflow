package com.chatflow.controller;

import com.chatflow.model.User;
import com.chatflow.repository.UserRepository;
import com.chatflow.security.JwtUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            UserDetailsService userDetailsService, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        if (userRepository.existsByUsername(request.username))
            return ResponseEntity.badRequest().body(Map.of("error", "Username already taken"));
        if (userRepository.existsByEmail(request.email))
            return ResponseEntity.badRequest().body(Map.of("error", "Email already registered"));
        User user = User.builder()
                .username(request.username)
                .email(request.email)
                .password(passwordEncoder.encode(request.password))
                .build();
        userRepository.save(user);
        UserDetails ud = userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtUtil.generateToken(ud);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "token", token, "username", user.getUsername(), "email", user.getEmail()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username, request.password));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials"));
        }
        UserDetails ud = userDetailsService.loadUserByUsername(request.username);
        return ResponseEntity.ok(Map.of("token", jwtUtil.generateToken(ud),
                "username", request.username));
    }

    static class RegisterRequest {
        @NotBlank @Size(min=3, max=30) public String username;
        @NotBlank @Email public String email;
        @NotBlank @Size(min=6) public String password;
    }

    static class LoginRequest {
        @NotBlank public String username;
        @NotBlank public String password;
    }
}