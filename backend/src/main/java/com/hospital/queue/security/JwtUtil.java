package com.hospital.queue.security;
import io.jsonwebtoken.*; import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets; import java.util.Date; import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Component;
@Component
public class JwtUtil {
  private final SecretKey key;
  public JwtUtil(@Value("${app.jwt.secret}") String s){ key = Keys.hmacShaKeyFor(s.getBytes(StandardCharsets.UTF_8)); }
  public String create(String email, String role){
    return Jwts.builder().subject(email).claim("role", role).expiration(new Date(System.currentTimeMillis()+8*3600_000L)).signWith(key).compact(); }
  public Claims parse(String t){ return Jwts.parser().verifyWith(key).build().parseSignedClaims(t).getPayload(); }
}
