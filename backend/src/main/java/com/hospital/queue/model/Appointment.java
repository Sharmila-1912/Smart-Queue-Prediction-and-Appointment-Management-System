package com.hospital.queue.model;
import java.time.*;
import org.springframework.data.annotation.Id;
public class Appointment {
  public enum Status { WAITING, IN_CONSULTATION, COMPLETED, CANCELLED }
  @Id public String id;
  public String patientId, patientName, doctorId, doctorName;
  public LocalDate date; public LocalTime slotTime;
  public int tokenNumber; public boolean emergency;
  public Status status = Status.WAITING;
  public Instant createdAt = Instant.now(), startedAt, endedAt;
}
