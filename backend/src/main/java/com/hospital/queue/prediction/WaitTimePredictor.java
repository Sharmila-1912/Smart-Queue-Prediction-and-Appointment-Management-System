package com.hospital.queue.prediction;
import com.hospital.queue.model.Appointment;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Component;
/**
 * Dynamic waiting-time prediction.
 *  1. Doctor speed = exponentially weighted moving average (EWMA) of the doctor's last 20 real consultation durations.
 *  2. Wait = remaining time of the patient currently in consultation (avg - elapsed, min 1)
 *          + (number of patients ahead in priority order) x avg.
 *  3. Queue order: emergency OR "aged" (waited >= 45 min) patients first, ordered by token,
 *     so emergencies can never starve normal patients.
 * Recomputed on every request: any add / cancel / completion changes predictions instantly.
 */
@Component
public class WaitTimePredictor {
  public static final double DEFAULT_MINUTES = 10, ALPHA = 0.3; public static final long AGING_MINUTES = 45;
  public double averageDuration(List<Appointment> completed) {
    List<Appointment> h = completed.stream().filter(a -> a.startedAt != null && a.endedAt != null)
      .sorted(Comparator.comparing((Appointment a) -> a.endedAt)).toList();
    if (h.size() > 20) h = h.subList(h.size() - 20, h.size());
    double avg = -1;
    for (Appointment a : h) {
      double m = Math.max(1, Duration.between(a.startedAt, a.endedAt).toSeconds() / 60.0);
      avg = avg < 0 ? m : ALPHA * m + (1 - ALPHA) * avg;
    }
    return avg < 0 ? DEFAULT_MINUTES : avg;
  }
  public boolean priority(Appointment a) { return a.emergency || Duration.between(a.createdAt, Instant.now()).toMinutes() >= AGING_MINUTES; }
  public List<Appointment> order(List<Appointment> waiting) {
    List<Appointment> l = new ArrayList<>(waiting);
    l.sort(Comparator.comparingInt((Appointment a) -> priority(a) ? 0 : 1).thenComparingInt(a -> a.tokenNumber));
    return l;
  }
  public int estimate(int position, double avg, Appointment inConsult) {
    double rem = 0;
    if (inConsult != null && inConsult.startedAt != null)
      rem = Math.max(1, avg - Duration.between(inConsult.startedAt, Instant.now()).toSeconds() / 60.0);
    return (int) Math.round(rem + position * avg);
  }
}
