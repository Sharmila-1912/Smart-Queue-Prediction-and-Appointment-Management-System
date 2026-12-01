package com.hospital.queue.controller;
import com.hospital.queue.dto.Dtos.*; import com.hospital.queue.model.*; import com.hospital.queue.repository.*; import com.hospital.queue.service.QueueService;
import jakarta.validation.Valid; import java.time.*; import java.util.*;
import org.springframework.security.core.Authentication; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api")
public class QueueController {
  private final QueueService q; private final UserRepository users; private final AppointmentRepository apps; private final PasswordEncoder enc;
  public QueueController(QueueService q, UserRepository u, AppointmentRepository a, PasswordEncoder e){ this.q=q; users=u; apps=a; enc=e; }
  private User me(Authentication a){ return users.findByEmail(a.getName()).orElseThrow(); }

  @GetMapping("/doctors") public List<Map<String,Object>> doctors(){
    return users.findByRole(User.Role.DOCTOR).stream().map(d -> Map.<String,Object>of("id", d.id, "name", d.name, "department", String.valueOf(d.department),
      "waitingNow", ((List<?>) q.liveQueue(d.id).get("queue")).size(), "avgConsultMinutes", q.liveQueue(d.id).get("avgConsultMinutes"))).toList(); }
  @GetMapping("/doctors/{id}/slots") public List<String> taken(@PathVariable String id, @RequestParam LocalDate date){
    return apps.findByDoctorIdAndDate(id, date).stream().filter(a -> a.status != Appointment.Status.CANCELLED && !a.emergency).map(a -> a.slotTime.toString()).toList(); }

  // Patient
  @PostMapping("/patient/appointments") public Map<String,Object> book(@Valid @RequestBody Book b, Authentication a){
    Appointment x = q.book(me(a), b.doctorId(), b.date(), b.time(), false, null); return q.view(x, 0, 0, false); }
  @GetMapping("/patient/appointments") public List<Map<String,Object>> mine(Authentication a){ return q.forPatient(me(a)); }
  @PutMapping("/patient/appointments/{id}/cancel") public Appointment cancel(@PathVariable String id, Authentication a){ return q.cancel(id, me(a)); }
  @PutMapping("/patient/appointments/{id}/reschedule") public Map<String,Object> resched(@PathVariable String id, @Valid @RequestBody Book b, Authentication a){
    User u = me(a); Appointment old = q.cancel(id, u); // atomic enough for a demo: cancel then rebook
    return q.view(q.book(u, old.doctorId, b.date(), b.time(), false, null), 0, 0, false); }

  // Doctor
  @GetMapping("/doctor/queue") public Map<String,Object> queue(Authentication a){ return q.liveQueue(me(a).id); }
  @PutMapping("/doctor/appointments/{id}/start") public Appointment start(@PathVariable String id, Authentication a){ return q.start(id, me(a)); }
  @PutMapping("/doctor/appointments/{id}/complete") public Appointment complete(@PathVariable String id, Authentication a){ return q.complete(id, me(a)); }
  @PostMapping("/doctor/emergency") public Appointment emergency(@Valid @RequestBody Emergency e, Authentication a){
    return q.book(null, me(a).id, LocalDate.now(), LocalTime.now(), true, e.patientName()); }

  // Admin
  @GetMapping("/admin/dashboard") public Map<String,Object> dash(){ return q.dashboard(); }
  @GetMapping("/admin/queues") public List<Map<String,Object>> queues(){
    return users.findByRole(User.Role.DOCTOR).stream().map(d -> { Map<String,Object> m = new LinkedHashMap<>(q.liveQueue(d.id)); m.put("doctor", d.name); return m; }).toList(); }
  @PostMapping("/admin/doctors") public User addDoctor(@RequestBody Map<String,String> b){
    if (users.findByEmail(b.get("email")).isPresent()) throw new IllegalArgumentException("Email already exists");
    User u = new User(); u.name=b.get("name"); u.email=b.get("email"); u.password=enc.encode(b.get("password")); u.role=User.Role.DOCTOR; u.department=b.get("department"); u.password=u.password; return users.save(u); }
  @GetMapping("/admin/patients") public List<User> patients(){ return users.findByRole(User.Role.PATIENT); }
}
