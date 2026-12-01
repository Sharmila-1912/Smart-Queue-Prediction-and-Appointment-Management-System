package com.hospital.queue.repository;
import com.hospital.queue.model.User;
import java.util.*;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface UserRepository extends MongoRepository<User,String> {
  Optional<User> findByEmail(String email); List<User> findByRole(User.Role role);
}
