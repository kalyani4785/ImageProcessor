package com.springboot.ImageProcessor.auth;

import com.springboot.ImageProcessor.security.JwtService;
import com.springboot.ImageProcessor.user.AppUser;
import com.springboot.ImageProcessor.user.UserRepository;
import jakarta.validation.Valid;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AuthenticationManager authManager;

    public AuthController(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authManager) {
        this.users = users;
        this.encoder = passwordEncoder;
        this.jwt = jwtService;
        this.authManager = authManager;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody AuthDtos.RegisterRequest req){
        if(users.findByUsername(req.username).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }
        AppUser u = new AppUser();
        u.setUsername(req.username);
        u.setPasswordHash(encoder.encode(req.password));
        users.save(u);
        String token = jwt.generateToken(u.getUsername(), u.getId());
        return ResponseEntity.ok(new AuthDtos.AuthResponse(u.getId(), u.getUsername(), token));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthDtos.LoginRequest req) {
      Authentication auth  =authManager.authenticate(new UsernamePasswordAuthenticationToken(req.username,req.password));
      AppUser u =users.findByUsername(req.username).orElseThrow();
      String token = jwt.generateToken(u.getUsername(),u.getId());
      return ResponseEntity.ok(new AuthDtos.AuthResponse(u.getId(), u.getUsername(), token));
    }


    @GetMapping("/health")
    public String health(){
        return "OK";
    }
}
