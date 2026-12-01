# Smart Queue Prediction & Appointment Management System (Java Spring Boot + React + MongoDB)

## Run locally
1. Start MongoDB (`mongod`, default port 27017). DB `smartqueue` is created automatically and seeded on first run.
2. Backend (Java 17+, Maven): `cd backend && mvn spring-boot:run`  → http://localhost:8080
3. Frontend (Node 18+): `cd frontend && npm install && npm run dev` → http://localhost:5173

Demo logins: admin@hospital.com/admin123 · doctor1@hospital.com/doctor123 · doctor2@hospital.com/doctor123 · patient@hospital.com/patient123

## Prediction algorithm (`backend/.../prediction/WaitTimePredictor.java`)
- Per-doctor consultation speed = EWMA (α=0.3) of last 20 real consultation durations (default 10 min until data exists).
- Wait = remaining time of current consultation (avg − elapsed, ≥1) + patients ahead × avg.
- Queue order: emergency or aged (waited ≥45 min) patients first, then by token → emergencies cannot starve others.
- Recomputed on every request, so booking, cancelling, starting or completing changes every prediction immediately.

## API
POST /api/auth/register, /login · GET /api/doctors · GET /api/doctors/{id}/slots?date=
Patient: POST|GET /api/patient/appointments · PUT …/{id}/cancel · PUT …/{id}/reschedule
Doctor: GET /api/doctor/queue · PUT /api/doctor/appointments/{id}/start|complete · POST /api/doctor/emergency
Admin: GET /api/admin/dashboard|queues|patients · POST /api/admin/doctors

## MongoDB collections
`user` {name,email(unique),password(BCrypt),role,department} · `appointment` {patientId,doctorId,date,slotTime,tokenNumber,emergency,status,createdAt,startedAt,endedAt} (history = completed appointments; feeds the predictor).
