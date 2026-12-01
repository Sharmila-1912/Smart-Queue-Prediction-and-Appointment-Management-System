package com.hospital.queue.repository;
import com.hospital.queue.model.Appointment;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface AppointmentRepository extends MongoRepository<Appointment,String> {
  List<Appointment> findByDoctorIdAndDate(String d, LocalDate date);
  List<Appointment> findByDoctorIdAndStatus(String d, Appointment.Status s);
  List<Appointment> findByPatientIdOrderByDateDesc(String p);
  List<Appointment> findByDate(LocalDate d);
}
