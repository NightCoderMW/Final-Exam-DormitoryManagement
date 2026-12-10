# Dormitory Management

An Android app that moves dormitory room booking from paper and chat groups into one place. Students register, find a roommate, reserve a room, and book a Moving In slot. Admins manage students, rooms, and schedules, and record room inspections when students move in and out.

Built for the **Mobile Application Development** course, Semester 20261.

## Features

**Student**
- Register and log in with email and password
- Find a roommate: save your habits, browse candidates of the same gender, contact them on WhatsApp, and pair up
- Reserve a Single or Shared room (shared rooms follow a gender lock)
- Book a Moving In date and time slot
- See room, roommate, schedule, inspection result, and key status in *My Stay*
- Contact the admin by WhatsApp or email

**Admin**
- Dashboard with student, available-room, and occupied-room counters
- Add, edit, delete, and search students
- Add, edit, and delete rooms (type, capacity, gender lock)
- Add, edit, and delete Moving In schedules
- Record Moving In and Moving Out inspections: facility checklist, condition score, and key handover

## Screens (12 activities)

| Role | Screens |
|---|---|
| Auth | Login, Register |
| Student | Student Dashboard, Select Room, Find Roommate, Select Schedule, My Stay |
| Admin | Admin Dashboard, Manage Students, Manage Rooms, Manage Schedules, Room Inspection (Moving In / Out) |

<!-- Add your emulator screenshots to docs/screenshots/ and uncomment:
![Login](docs/screenshots/login.png)
![Student Dashboard](docs/screenshots/student_dashboard.png)
![Admin Dashboard](docs/screenshots/admin_dashboard.png)
-->

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java, XML layouts (Views) |
| Platform | Android, min SDK 26 |
| Authentication | Firebase Authentication (Email/Password) |
| Database | Cloud Firestore |
| UI | Material Components, custom card and badge styles, Plus Jakarta Sans font |
| Build | Gradle (Kotlin DSL), Firebase BoM 33.7.0 |

## Project Structure

```
app/src/main/
├── AndroidManifest.xml
├── java/com/example/dormitory/
│   ├── Constants.java          # collection names, business rules, spinner data
│   ├── Utils.java              # spinner, password toggle, validation, WhatsApp/email intents
│   ├── ProfileHelper.java      # avatar menu (profile, log out)
│   ├── models/                 # StudentModel, RoomModel, ScheduleModel, MovingInModel, MovingOutModel
│   ├── adapters/               # Student, Room, Roommate, Schedule list adapters
│   └── activities/
│       ├── auth/               # LoginActivity, RegisterActivity
│       ├── student/            # dashboard, select room, find roommate, select schedule, my stay
│       └── admin/              # dashboard, manage students/rooms/schedules, moving in/out
└── res/
    ├── layout/                 # activity_*, dialog_*, item_* layouts
    ├── drawable/               # card, input, badge, and icon shapes
    ├── font/                   # Plus Jakarta Sans
    └── values/                 # colors, strings, styles, themes
```

## Database (Cloud Firestore)

| Collection | Content |
|---|---|
| `Students` | Profile of every user (document ID = Firebase Auth UID): student ID, name, email, phone, major, batch, gender, role, stay duration, assigned room, roommate status, partner |
| `Rooms` | Room number, type (Single or Shared), capacity, current occupants, status, gender lock |
| `Schedules` | Moving In bookings: student, room, date, time slot, status |
| `MovingIn` | Inspection at move-in: checklist, condition score, damage note, key status |
| `MovingOut` | Inspection at move-out, same fields as `MovingIn` |

## Business Rules

- **Password:** at least 6 characters, with at least one letter and one number; the confirmation must match.
- **Student ID** must be unique. If it is already used, the new Auth account is rolled back.
- **Roommates** are matched only within the same gender.
- **Shared rooms** lock to the gender of the first student who books them.
- **Room reservation** runs in a Firestore transaction, so two students cannot take the last bed at once.
- **Time slots:** 09:00 - 11:00, 13:00 - 15:00, 15:00 - 17:00, with at most 3 bookings per slot per date.
- **Inspection:** a condition score below 70% marks the room as *Damaged* and requires a damage note.
- **Length of stay** is chosen with a SeekBar from 1 to 12 months.

## Getting Started

### Prerequisites
- Android Studio (recent version) with an emulator or a physical device (Android 8.0 / API 26 or higher)
- A Google account for the Firebase Console

### 1. Clone
```bash
git clone <your-repository-url>
cd DormitoryManagement
```

### 2. Connect Firebase
1. In the [Firebase Console](https://console.firebase.google.com), create a project.
2. Add an **Android app** with the package name `com.example.dormitory`.
3. Download `google-services.json` and place it in the `app/` folder. If the repository already contains one, it belongs to the original project; replace it with your own to use your own backend.
4. Go to **Authentication → Sign-in method** and enable **Email/Password**.
5. Go to **Firestore Database → Create database** and open the **Rules** tab. Paste the rules below and publish:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

> These rules are for the course demo only. Any signed-in user can read and write everything. Do not use them in production.

### 3. Create the admin account (one time)
1. **Authentication → Users → Add user**, for example `admin@dorm.ac.id` with a password of 6 or more characters. Copy the user's **UID**.
2. **Firestore → Start collection** `Students`. Set the **Document ID to that UID** (not auto-ID) and add these fields:

| Field | Type | Value |
|---|---|---|
| `uid` | string | the same UID |
| `studentId` | string | `ADMIN001` |
| `name` | string | `Dorm Admin` |
| `email` | string | `admin@dorm.ac.id` |
| `phone` | string | `6281234567890` |
| `major` | string | `-` |
| `batch` | string | `-` |
| `gender` | string | `Male` |
| `role` | string | `Admin` |
| `stayDuration` | number | `0` |
| `assignedRoomId` | string | *(empty)* |
| `roommateStatus` | string | `None` |
| `partnerId` | string | *(empty)* |
| `roommatePrefs` | string | *(empty)* |

The other collections (`Rooms`, `Schedules`, `MovingIn`, `MovingOut`) are created by the app.

### 4. Set the admin contact (optional)
Edit `ADMIN_WHATSAPP` and `ADMIN_EMAIL` in `Constants.java`. The *Contact Admin* buttons in My Stay use them.

### 5. Run
Open the project in Android Studio, wait for Gradle sync, and press **Run**.

## Quick Test Flow

1. Log in as the admin and add rooms in *Manage Rooms*: `101` Single, `201` Shared, `202` Shared.
2. Log out and register two male students (A, B) and one female student (C).
3. Student A opens *Find Roommate*, ticks *Open for Roommate*, and saves. Student B sees A (but not C) and taps *Pair Roommate*.
4. Student B opens *Select Room* and reserves a Shared room. A and B enter the room together because they are paired.
5. Student A opens *Select Schedule* and books a date and time slot.
6. The admin opens *Manage Schedules*, taps the booking, chooses *Inspect*, records a Moving In inspection, and saves. Dragging the score below 70% shows the damage note field.
7. Repeat the inspection as *Moving Out*. The room returns to *Available*.

## Notes

- Deleting a student in *Manage Students* removes the Firestore record only. Delete the login account in **Authentication → Users** by hand.
- The WhatsApp button opens `https://wa.me/...`. On an emulator without WhatsApp it opens in the browser.
- The font `almond.ttf` is a placeholder (a copy of Plus Jakarta Sans Bold). Replace the file, keeping the same name, to use the real font.

## Troubleshooting

| Problem | Fix |
|---|---|
| `PERMISSION_DENIED` | The Firestore rules are not published, or you are not signed in. |
| Login works but shows "Profile not found" | `Students/{UID}` does not exist. The document ID must equal the user's UID. |
| `google-services.json` error | The file must be in `app/`, not in the project root. |
| `@font/almond not found` | Make sure `app/src/main/res/font/almond.ttf` exists, all lowercase. |

## Team

| Name |
|---|
| Fatih Putra Rizki |
| Magfirah Ramadhani |
| Yesi Nurfitriyani |
