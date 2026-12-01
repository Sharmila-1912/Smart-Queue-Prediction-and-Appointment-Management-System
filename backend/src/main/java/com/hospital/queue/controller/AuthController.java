package com.hospital.queue.controller;
import com.hospital.queue.dto.Dtos.*; import com.hospital.queue.model.User; import com.hospital.queue.repository.UserRepository; import com.hospital.queue.security.JwtUtil;
import jakarta.validation.Valid; import java.util.Map;
import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
  private final UserRepository users; private final PasswordEncoder enc; private final JwtUtil jwt;
  public AuthController(UserRepository u, PasswordEncoder e, JwtUtil j){ users=u; enc=e; jwt=j; }
  @PostMapping("/register") public Map<String,Object> register(@Valid @RequestBody Register r){
    if (users.findByEmail(r.email()).isPresent()) throw new IllegalArgumentException("Email already registered");
    User u = new User(); u.name=r.name(); u.email=r.email(); u.password=enc.encode(r.password()); u.role=User.Role.PATIENT; // public signup = patient only
    users.save(u); return token(u); }
  @PostMapping("/login") public Map<String,Object> login(@Valid @RequestBody Login l){
    User u = users.findByEmail(l.email()).filter(x -> enc.matches(l.password(), x.password)).orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
    return token(u); }
  private Map<String,Object> token(User u){ return Map.of("token", jwt.create(u.email, u.role.name()), "name", u.name, "role", u.role); }
}
