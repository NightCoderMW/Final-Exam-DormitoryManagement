[README.md](https://github.com/user-attachments/files/36094610/README.md)
# Dormitory Management System — SBH Dormitory (PHP + MySQL / XAMPP)

**Final Project Software Engineering — Management of Dormitory**  
M-IT 2 Batch 2025 · President University · Academic Year 2026/2027  
Lecturer: **Prof. Dr. Ir. Wiranto Herry Utomo, M.Kom.**

**Group Members:**
1. Fatih Putra Rizki (`001202500148`)
2. Magfirah Ramadhani (`001202500136`)
3. Yesi Nurfitriyani (`001202500144`)

---

## Architecture (3-Tier Boundary–Control–Entity)

Matches the Class, Package, Component, and Deployment diagrams from the project report:

```
dormitory_management/
├── index.php                        # Main entry point (Boundary Layer)
├── api.php                          # JSON API front controller
├── .htaccess                        # Blocks direct HTTP access to internal PHP/SQL files
├── config/
│   ├── constants.php                # SBH room types/capacities, conditions, session & CSRF helpers
│   └── database.php                 # PDO MySQL connection & transactional demo reset
├── database/
│   └── dormitory_management.sql     # Complete MySQL schema & SBH demo seed data
├── models/                          # Entity / DB Layer (dms.*.db)
│   ├── IdGenerator.php
│   ├── AdminModel.php
│   ├── StudentModel.php             # table: student
│   ├── RoomModel.php                # table: room
│   ├── ScheduleModel.php            # table: schedule
│   ├── MovingInModel.php            # table: movingin
│   └── MovingOutModel.php           # table: movingout
├── controllers/                     # Control Layer (dms.*.con)
│   ├── AuthController.php
│   ├── StudentController.php        # Add/Register, Edit (+ optional password reset), Delete Student
│   ├── RoomController.php           # Select, Add, Edit, Delete SBH Room
│   ├── ScheduleController.php       # Select, Add, Edit, Delete Schedule
│   ├── MovingInController.php       # Record Room Condition, Hand Over Room Key
│   ├── MovingOutController.php      # Inspect Room Condition, Collect Room Key
│   └── SystemController.php         # Role-scoped state payload & demo reset
├── views/                           # UI Partials (dms.*.ui)
│   ├── login.php
│   └── shell.php
└── assets/
    ├── css/style.css                # SBH key-tag design system & responsive layout
    └── js/script.js                 # Interactive UI connected to api.php via fetch()
```

---

## Room Scope (SBH Dormitory Only)

| Room Type | Capacity |
|---|---|
| `SBH Tower` | 2 students / room |
| `SBH Pavilion` | 2 students / room |
| `SBH Cluster` | 4 students / room |
| `SBH Faculty` | 4 students / room |

---

## Database Design (`dormitory_management`)

| Table | Columns | Notes |
|---|---|---|
| `room` | `ID_Room` (PK), `Type`, `Room_Number` (UNIQUE) | Exact Data Design table (`<<Table>> room`), SBH types only |
| `student` | `ID_Student` (PK), `Name`, `Major`, `Batch`, `Email` (UNIQUE), `Password` (bcrypt), `ID_Room` (FK), `Moved_Out` | Core Data Design columns + private auth & active stay state |
| `schedule` | `ID_Schedule` (PK), `ID_Student` (FK), `ID_Room` (FK), `Date`, `Type` (`in`/`out`) | Core Data Design columns + schedule type |
| `movingin` | `ID_MovingIn` (PK), `ID_Schedule` (FK), `Date`, `KeyStatus`, `RoomCondition` | Exact Data Design table (`<<Table>> MovingIn`) |
| `movingout` | `ID_MovingOut` (PK), `ID_MovingIn` (FK), `Date`, `KeyStatus`, `RoomCondition` | Exact Data Design table (`<<Table>> MovingOut`) |
| `admin` | `ID_Admin` (PK), `Username` (UNIQUE), `Password` (bcrypt), `Full_Name` | Supporting auth table for Admin sign-in |

---

## Implemented Use Cases & Security

- **Student** (private sign-in using Email + Password — no public student directory)
  - Register / Add Student (with password confirmation & bcrypt hashing)
  - Check available SBH rooms (filter by Room type) & Select Room
  - Select Schedule (Moving in & Moving out)
  - Moving In: view progress & Record Room Condition / room damage (while pending)
  - Moving Out: view progress & Inspect Room Condition / room damage (while pending)
- **Admin**
  - Overview dashboard & Reset demo data
  - Manage of Student (Add with password, Edit with optional password reset, Delete)
  - Manage of Room (Add, Edit, Delete SBH rooms)
  - Manage of Schedule (Add, Edit, Delete; dynamically picks valid next schedule type)
  - Moving In (Record Room Condition / room damage, Hand Over Room Key)
  - Moving Out (Inspect Room Condition / room damage, Collect Room Key & release room)
- **Security**
  - Zero student data returned before authentication; student sessions only see their own profile and SBH room occupancy counts.
  - Generic authentication error messages with timing-equalized `password_verify()` to prevent account enumeration.
  - PHP `$_SESSION` (`HttpOnly`, `SameSite=Lax`, session ID regeneration on login), `X-CSRF-Token` validation, PDO prepared statements, InnoDB `FOR UPDATE` occupancy reads inside transactions, and `.htaccess` protection blocking internal PHP/SQL files.

---

## Setup Instructions (XAMPP)

1. Copy the `dormitory_management` folder into `C:\xampp\htdocs\`.
2. Open **XAMPP Control Panel** and start **Apache** and **MySQL**.
3. Open **phpMyAdmin** at `http://localhost/phpmyadmin`.
4. Click **Import**, choose `database/dormitory_management.sql`, and click **Import / Go** (creates the `dormitory_management` database, tables, foreign keys, and 10 SBH demo rooms).
5. Open the app in your browser: `http://localhost/dormitory_management/`

### Demo Accounts
- **Admin:** `admin` / `admin123`
- **Students** (all use password `student123`):
  - `aisyah.rahma@student.president.ac.id` (no room yet)
  - `raka.pratama@student.president.ac.id` (`T-101`, moving in scheduled)
  - `dewi.lestari@student.president.ac.id` (`C-301`, living in the dorm)
  - `bima.santoso@student.president.ac.id` (`T-101`, living in the dorm)

> **Note:** Default MySQL credentials in `config/database.php` are `host=127.0.0.1`, `port=3306`, `user=root`, `password=""`.
