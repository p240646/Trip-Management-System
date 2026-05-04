# ✈ Trip Management System
### SDA Task 2 — Section B | Talha Shahid (24P-0646) | Ibrahim Fakhir (24P-0600)

A fully-featured **Java Swing GUI** implementation of the Trip Management System, built strictly following the UML Class, Sequence, Activity, and State Machine diagrams from Task 2 of the Software Design & Analysis Assignment.

---

## 🏗 Architecture Overview

### Domain Model (models/)
All classes and their UML relationships are fully implemented:

| Class | Type | Key Relationships |
|---|---|---|
| `User` | Abstract class | Extended by Student, Teacher, HOD, Admin, Driver, FinanceStaff |
| `Student` | Extends User | Has List\<Registration\>, List\<Feedback\> |
| `Teacher` | Extends User | Has List\<TripProposal\> (proposedTrips), department |
| `HOD` | Extends User | Has department |
| `Admin` | Extends User | Processes final approvals |
| `Driver` | Extends User | Has List\<TripAssignment\> |
| `FinanceStaff` | Extends User | Views financial reports |
| `TripProposal` | Core Entity | Has ApprovalWorkflow, Budget, TripAssignment, List\<Registration\>, List\<Feedback\> |
| `Registration` | Core Entity | Has Student, TripProposal, List\<Document\>, paymentStatus, List\<Receipt\> |
| `ApprovalWorkflow` | Workflow | Links TripProposal → HOD → Admin (UC-13, UC-14) |
| `Budget` | Finance | Linked to TripProposal, tracks expected vs collected |
| `TripAssignment` | Logistics | Links TripProposal + Driver + vehicleDetails + timestamps |
| `Document` | UC-10 | Linked back to Registration, verified flag |
| `Feedback` | UC-12 | Linked to Student + TripProposal, rating + comments |
| `Notification` | UC-18 | Multi-channel (Email, SMS, In-App), linked to User |
| `Receipt` | FR-11 | Linked to Registration, amountPaid + date |
| `TripStatus` | Enum | 9 states: DRAFT → PENDING_HOD → PENDING_ADMIN → UPCOMING → ONGOING → COMPLETED → CANCELLED → ARCHIVED |
| `Role` | Enum | STUDENT, TEACHER, HOD, ADMIN, DRIVER, FINANCE |

### Services (services/)
| Service | Responsibility |
|---|---|
| `AuthService` | Login, logout, registration, role-based user management |
| `TripService` | Full trip lifecycle — propose, approve (HOD+Admin), register, assign driver, feedback, complete |
| `NotificationService` | Multi-channel notifications sent on every state transition |

### GUI (gui/)
| Dashboard | Role | Key Features |
|---|---|---|
| `LoginFrame` | All | Gradient header, styled inputs with focus glow, Enter key support |
| `TeacherDashboard` | Teacher | Propose trips (with validation), review registrations, mark completed |
| `HODDashboard` | HOD | Review pending proposals, approve/reject with comments, pending count badge |
| `AdminDashboard` | Admin | Final approval, assign drivers, view all trips, manage users, live stat cards |
| `StudentDashboard` | Student | Browse upcoming trips, register with document, view my registrations, submit feedback |
| `DriverDashboard` | Driver | View assignments, log departure/return times, view passenger manifest |
| `FinanceDashboard` | Finance | Financial overview, per-trip budget breakdown, system-wide summary report |

---

## 🎨 UI/UX Design
- **Theme**: Deep Space Neon — near-black backgrounds with neon cyan (`#00D4FF`), teal, gold, and magenta accents
- **Typography**: Segoe UI with consistent sizing hierarchy
- **Micro-interactions**: Hover glow on buttons, focus glow on input fields
- **Color-coded tables**: Status values auto-colored (teal=approved, gold=pending, red=rejected)
- **Stat cards**: Live metrics on Admin and Finance dashboards
- **Styled dialogs**: `showSuccess` (teal), `showError` (red), `showWarning` (gold)

---

## ⚡ How to Compile & Run (CMD)

**Step 1 — Navigate to the src folder:**
```cmd
cd "c:\Users\Talha Az\Desktop\New folder (2)\2\src"
```

**Step 2 — Compile all Java files:**
```cmd
javac gui\*.java models\*.java services\*.java Main.java
```

**Step 3 — Run the application:**
```cmd
java Main
```

---

## 🔑 Demo Credentials

| Role | Email | Password | Access |
|---|---|---|---|
| **Teacher** | `teacher@uni.edu` | `pass123` | Propose trips, review student registrations, mark completed |
| **HOD** | `hod@uni.edu` | `hod123` | First-level approval of trip proposals |
| **Admin** | `admin@uni.edu` | `admin123` | Final approval, assign drivers, manage users |
| **Student** | `student@uni.edu` | `pass123` | Browse & register for trips, submit feedback |
| **Driver** | `driver@uni.edu` | `driver123` | View assignments, log departure/return times |
| **Finance** | `finance@uni.edu` | `finance123` | View financial reports and budget summaries |

---

## 🔄 Full Test Workflow (End-to-End)
1. Login as **Teacher** → Propose a new trip
2. Login as **HOD** → Review & Approve the proposal
3. Login as **Admin** → Finalize approval (trip becomes UPCOMING) → Assign a Driver
4. Login as **Student** → Register for the trip (upload document path)
5. Login as **Teacher** → Review & Approve student registration → Mark trip Completed
6. Login as **Student** → Submit feedback
7. Login as **Finance** → View financial summary & budget report
8. Login as **Driver** → View passenger manifest, log departure & return
