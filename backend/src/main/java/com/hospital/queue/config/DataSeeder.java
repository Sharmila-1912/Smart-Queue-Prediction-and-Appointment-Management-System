package com.hospital.queue.config;
import com.hospital.queue.model.User; import com.hospital.queue.repository.UserRepository;
import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class DataSeeder {
  @Bean CommandLineRunner seed(UserRepository r, PasswordEncoder e) { return x -> {
    if (r.count() > 0) return;
    mk(r,e,"Admin","admin@hospital.com","admin123",User.Role.ADMIN,null);
    mk(r,e,"Dr. Rao","doctor1@hospital.com","doctor123",User.Role.DOCTOR,"Cardiology");
    mk(r,e,"Dr. Meena","doctor2@hospital.com","doctor123",User.Role.DOCTOR,"General Medicine");
    mk(r,e,"Demo Patient","patient@hospital.com","patient123",User.Role.PATIENT,null); }; }
  private void mk(UserRepository r, PasswordEncoder e, String n, String m, String p, User.Role role, String d){
    User u = new User(); u.name=n; u.email=m; u.password=e.encode(p); u.role=role; u.department=d; r.save(u); }
}
