package com.hospital.queue.model;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
public class User {
  public enum Role { PATIENT, DOCTOR, ADMIN }
  @Id public String id; public String name;
  @Indexed(unique = true) public String email;
  @com.fasterxml.jackson.annotation.JsonIgnore public String password; public Role role; public String department;
}
