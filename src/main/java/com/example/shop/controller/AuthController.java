package com.example.shop.controller;

import com.example.shop.dto.JwtResponse;
import com.example.shop.dto.LoginRequest;
import com.example.shop.dto.RegisterRequest;
import com.example.shop.entity.User;
import com.example.shop.repository.UserRepository;
import com.example.shop.security.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest req) {
        if (userRepo.findByUsername(req.username()).isPresent()
                || userRepo.findByEmail(req.email()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username or email already exists");
        }
        // Le rôle n'est jamais choisi par le client : toute inscription crée un USER
        userRepo.save(new User(null, req.username(), req.email(), encoder.encode(req.password()), "USER"));
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
    }

    @PostMapping("/login")
    public JwtResponse login(@Valid @RequestBody LoginRequest req) {
        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password()));
        return tokenFor((UserDetails) auth.getPrincipal());
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestHeader("Authorization") String header) {
        // Le filtre JWT a déjà refusé (401) les tokens invalides ou expirés
        String token = header.substring(7);
        if (!jwtUtil.canRefresh(token)) {
            return ResponseEntity.badRequest().body("Token not close enough to expiration");
        }
        var user = userRepo.findByUsername(jwtUtil.extractUsername(token)).orElseThrow();
        return ResponseEntity.ok(new JwtResponse(jwtUtil.generateToken(user.getUsername(), user.getRole())));
    }

    private JwtResponse tokenFor(UserDetails user) {
        String role = user.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        return new JwtResponse(jwtUtil.generateToken(user.getUsername(), role));
    }
}
