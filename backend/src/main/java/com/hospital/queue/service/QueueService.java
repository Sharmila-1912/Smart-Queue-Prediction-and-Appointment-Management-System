package com.hospital.queue.service;
import com.hospital.queue.model.*;
import com.hospital.queue.model.Appointment.Status;
import com.hospital.queue.prediction.WaitTimePredictor;
import com.hospital.queue.repository.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
@Service
public class QueueService {
  private final AppointmentRepository apps; private final UserRepository users; private final WaitTimePredictor predictor;
  public QueueService(AppointmentRepository a, UserRepository u, WaitTimePredictor p){ apps=a; users=u; predictor=p; }

  public synchronized Appointment book(User patient, String doctorId, LocalDate date, LocalTime time, boolean emergency, String walkInName) {
    User doc = users.findById(doctorId).filter(u -> u.role == User.Role.DOCTOR).orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
    if (date.isBefore(LocalDate.now())) throw new IllegalArgumentException("Cannot book a past date");
    List<Appointment> day = apps.findByDoctorIdAndDate(doctorId, date);
    if (!emergency && day.stream().anyMatch(a -> a.status != Status.CANCELLED && !a.emergency && time.equals(a.slotTime)))
      throw new IllegalArgumentException("That slot is already booked");
    Appointment a = new Appointment();
    a.doctorId = doc.id; a.doctorName = doc.name; a.date = date; a.slotTime = time; a.emergency = emergency;
    a.patientId = patient == null ? null : patient.id; a.patientName = patient == null ? walkInName : patient.name;
    a.tokenNumber = day.size() + 1;
    return apps.save(a);
  }
  public Appointment cancel(String id, User actor) {
    Appointment a = apps.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
    if (actor.role == User.Role.PATIENT && !actor.id.equals(a.patientId)) throw new IllegalArgumentException("Not your appointment");
    if (a.status != Status.WAITING) throw new IllegalArgumentException("Only waiting appointments can be cancelled");
    a.status = Status.CANCELLED; return apps.save(a);
  }
  public Appointment start(String id, User doc) {
    Appointment a = ownedBy(id, doc);
    if (a.status != Status.WAITING) throw new IllegalArgumentException("Not waiting");
    if (apps.findByDoctorIdAndStatus(doc.id, Status.IN_CONSULTATION).size() > 0) throw new IllegalArgumentException("Finish the current consultation first");
    a.status = Status.IN_CONSULTATION; a.startedAt = Instant.now(); return apps.save(a);
  }
  public Appointment complete(String id, User doc) {
    Appointment a = ownedBy(id, doc);
    if (a.status != Status.IN_CONSULTATION) throw new IllegalArgumentException("Not in consultation");
    a.status = Status.COMPLETED; a.endedAt = Instant.now(); return apps.save(a);
  }
  private Appointment ownedBy(String id, User doc) {
    Appointment a = apps.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
    if (!doc.id.equals(a.doctorId)) throw new IllegalArgumentException("Not your patient"); return a;
  }
  /** Today's live queue for a doctor with position + predicted wait for every waiting patient. */
  public Map<String,Object> liveQueue(String doctorId) {
    List<Appointment> today = apps.findByDoctorIdAndDate(doctorId, LocalDate.now());
    double avg = predictor.averageDuration(apps.findByDoctorIdAndStatus(doctorId, Status.COMPLETED));
    Appointment current = today.stream().filter(a -> a.status == Status.IN_CONSULTATION).findFirst().orElse(null);
    List<Appointment> ordered = predictor.order(today.stream().filter(a -> a.status == Status.WAITING).toList());
    List<Map<String,Object>> rows = new ArrayList<>();
    for (int i = 0; i < ordered.size(); i++) rows.add(view(ordered.get(i), i + 1, predictor.estimate(i, avg, current), predictor.priority(ordered.get(i))));
    Map<String,Object> m = new LinkedHashMap<>();
    m.put("current", current); m.put("queue", rows); m.put("avgConsultMinutes", Math.round(avg * 10) / 10.0); return m;
  }
  public Map<String,Object> view(Appointment a, int pos, int wait, boolean prio) {
    Map<String,Object> m = new LinkedHashMap<>();
    m.put("id", a.id); m.put("token", a.tokenNumber); m.put("patientName", a.patientName); m.put("doctorName", a.doctorName);
    m.put("date", a.date); m.put("time", a.slotTime); m.put("emergency", a.emergency); m.put("status", a.status);
    m.put("position", pos); m.put("estimatedWaitMinutes", wait); m.put("prioritised", prio); return m;
  }
  /** Patient's appointments; today's WAITING ones get live predictions. */
  public List<Map<String,Object>> forPatient(User p) {
    List<Map<String,Object>> out = new ArrayList<>(); Map<String,Map<String,Object>> cache = new HashMap<>();
    for (Appointment a : apps.findByPatientIdOrderByDateDesc(p.id)) {
      Map<String,Object> v = view(a, 0, 0, false);
      if (a.status == Status.WAITING && a.date.equals(LocalDate.now())) {
        @SuppressWarnings("unchecked") List<Map<String,Object>> q = (List<Map<String,Object>>) cache.computeIfAbsent(a.doctorId, this::liveQueue).get("queue");
        for (Map<String,Object> r : q) if (a.id.equals(r.get("id"))) v = r;
      }
      out.add(v);
    }
    return out;
  }
  public Map<String,Object> dashboard() {
    List<Appointment> t = apps.findByDate(LocalDate.now()); Map<String,Object> m = new LinkedHashMap<>();
    m.put("totalAppointments", t.stream().filter(a -> a.status != Status.CANCELLED).count());
    m.put("waiting", t.stream().filter(a -> a.status == Status.WAITING).count());
    m.put("completed", t.stream().filter(a -> a.status == Status.COMPLETED).count());
    m.put("emergencies", t.stream().filter(a -> a.emergency).count());
    m.put("avgWaitMinutes", Math.round(t.stream().filter(a -> a.startedAt != null).mapToDouble(a -> Duration.between(a.createdAt, a.startedAt).toSeconds() / 60.0).average().orElse(0) * 10) / 10.0);
    return m;
  }
}
