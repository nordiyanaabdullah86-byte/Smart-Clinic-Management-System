# User Stories — Smart Clinic Management System

## 1. Admin User Stories

### US-A1: Admin Portal Authentication
- **As an** Admin,
- **I want to** log in securely to the admin portal using my credentials,
- **so that** I can access administrative controls and protect sensitive clinic data.
- **Acceptance Criteria:**
  - Valid admin credentials authenticate successfully and issue a session/JWT token.
  - Invalid login attempts display an appropriate error message without exposing system details.

### US-A2: Add a New Doctor
- **As an** Admin,
- **I want to** add a new doctor profile (including name, specialty, email, phone, and available times) to the system,
- **so that** patients can discover and book appointments with newly onboarded doctors.
- **Acceptance Criteria:**
  - Admin can submit the doctor registration form through the admin portal.
  - New doctor details are validated and persisted in the MySQL database.

### US-A3: Manage Doctor Directory
- **As an** Admin,
- **I want to** view, update, and remove doctor records from the clinic directory,
- **so that** staffing availability and specialist profiles remain accurate.
- **Acceptance Criteria:**
  - Changes to doctor details or active status reflect immediately in patient search results.

---

## 2. Doctor User Stories

### US-D1: Doctor Portal Login
- **As a** Doctor,
- **I want to** log in to the doctor portal using my email and password,
- **so that** I can view my daily schedule and manage patient care.
- **Acceptance Criteria:**
  - Doctor credentials are verified by the backend service and return an authorized JWT token.

### US-D2: View Patient Appointments
- **As a** Doctor,
- **I want to** view a list of all my scheduled patient appointments and filter them by date,
- **so that** I can prepare for consultations and manage my daily clinic workload.
- **Acceptance Criteria:**
  - Doctor portal displays patient names, appointment dates/times, and appointment statuses.

### US-D3: Manage Available Time Slots
- **As a** Doctor,
- **I want to** set and review my available consultation time slots,
- **so that** patients only book appointments during hours I am available.
- **Acceptance Criteria:**
  - Available time slots are stored per doctor and excluded once booked.

### US-D4: Create and Save Prescriptions
- **As a** Doctor,
- **I want to** issue and save digital prescriptions linked to a patient's appointment,
- **so that** medication instructions and dosage records are stored accurately.
- **Acceptance Criteria:**
  - Prescription endpoint validates the doctor's authorization token and request payload before saving.

---

## 3. Patient User Stories

### US-P1: Patient Registration and Login
- **As a** Patient,
- **I want to** register an account and log in to the patient portal,
- **so that** I can book and track my clinic appointments online.
- **Acceptance Criteria:**
  - Patient can register with unique email/phone details and log in to receive a valid JWT token.

### US-P2: Search and Filter Doctors
- **As a** Patient,
- **I want to** search for doctors by name and filter them by medical specialty and available time,
- **so that** I can find the right specialist at a convenient time.
- **Acceptance Criteria:**
  - Search bar returns matching doctors by name.
  - Filtering by specialty and time returns accurate availability from the backend API.

### US-P3: Book an Appointment
- **As a** Patient,
- **I want to** select an available time slot with a chosen doctor and book an appointment,
- **so that** my consultation is confirmed in the clinic schedule.
- **Acceptance Criteria:**
  - Booking saves the appointment with valid `Doctor`, `Patient`, and future `LocalDateTime` details.

### US-P4: View Booked Appointments
- **As a** Patient,
- **I want to** view all appointments I have booked in the patient portal,
- **so that** I can keep track of my upcoming and past clinic visits.
- **Acceptance Criteria:**
  - Authenticated patient retrieves only their own appointment records.
