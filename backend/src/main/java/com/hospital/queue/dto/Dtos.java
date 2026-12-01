package com.hospital.queue.dto;
import jakarta.validation.constraints.*;
import java.time.*;
public class Dtos {
  public record Register(@NotBlank String name, @Email String email, @Size(min=6) String password, String role, String department) {}
  public record Login(@Email String email, @NotBlank String password) {}
  public record Book(@NotBlank String doctorId, @NotNull LocalDate date, @NotNull LocalTime time) {}
  public record Emergency(@NotBlank String patientName) {}
}
