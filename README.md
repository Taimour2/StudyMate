# StudyMate — Smart Daily Study & Task Companion

A native Android application developed for the **Mobile Application Development (CS02310)** semester project at The University of Lahore.

StudyMate helps university students organize academic tasks, manage deadlines, focus on studying, and track their study progress through a single mobile application.

**Plan. Focus. Achieve.**

---

## Project Information

| Detail | Information |
|---|---|
| Project Name | StudyMate |
| Course | Mobile Application Development |
| Course Code | CS02310 |
| Semester | 7th Semester |
| Section | 7T |
| Instructor | Arslan |
| University | The University of Lahore |
| Platform | Native Android |
| Language | Java |

## Team Members

| Name | SAP ID |
|---|---|
| Taimour Iftikhar | 70144847 |
| Atinan Sohail | 70149161 |

## GitHub Repository

[https://github.com/Taimour2/StudyMate](https://github.com/Taimour2/StudyMate)

---

## Features

- **Splash Screen:** Animated logo and automatic authentication-state checking.
- **Firebase Authentication:** Email/password registration, login and logout.
- **Task Management:** Create, view, edit, delete and complete academic tasks.
- **Task Search & Filters:** Search tasks and filter by All, Pending and Done.
- **Focus Timer:** Countdown timer with Start, Pause, Reset and 1-minute test mode.
- **Study History:** Track completed study sessions and view weekly subject summaries.
- **Home Dashboard:** Greeting, daily study progress, pending tasks, due-today statistics and motivational quotes.
- **Profile & Settings:** Manage profile, daily study goal, focus duration and preferences.
- **Dark Mode:** DayNight theme support throughout the application.

## Tools & Technologies

| Technology | Purpose |
|---|---|
| Android Studio | Development environment |
| Java | Programming language |
| XML | Android UI layouts |
| Firebase Authentication | User registration and login |
| Cloud Firestore | Task and user profile storage |
| Firebase Realtime Database | Study session history |
| SharedPreferences | Local settings and session preferences |
| RecyclerView | Displaying task and study history lists |
| CardView | UI cards |
| Glide | Online image loading |
| Material Components | UI components and theming |
| Git & GitHub | Version control and project hosting |

---

## Lab Coverage (Lab 1–12)

This project integrates the concepts and practical implementations covered in the Mobile Application Development laboratory sessions.

| Lab | Topic | Implementation in StudyMate |
|---|---|---|
| Lab 1–2 | Java OOP, ArrayList, HashMap, Exception Handling | Model classes (`Task.java`, `StudyLog.java`, `UserProfile.java`), constructors, getters, setters, HashMap for subject summaries and exception handling. |
| Lab 3 | XML Layouts, findViewById, Toast | XML layouts, UI components, event listeners, input validation and Toast messages. |
| Lab 4 | ImageView, Glide, Intents, Activity Lifecycle | Online banner loading using Glide, image placeholders, Intent navigation and lifecycle callbacks. |
| Lab 5 | Splash Screen, App Icon, SignUp & SignIn | Animated splash screen, custom launcher icon, authentication screens and Intent data passing using putExtra() and getStringExtra(). |
| Lab 6 | Bottom Navigation & Fragments | BottomNavigationView and FragmentManager managing Home, Tasks, Focus and Profile fragments. |
| Lab 7 | RecyclerView, CardView, ScrollView | TaskAdapter, StudyLogAdapter, ViewHolder pattern, CardView items and ScrollView layouts. |
| Lab 8 | Intent Data Passing & SharedPreferences | Passing task objects through Intents and storing login session, dark mode, daily goals and focus duration locally. |
| Lab 9 | Firebase Realtime Database | Saving completed focus sessions under studyLogs/{uid}/{pushId} and retrieving study history. |
| Lab 10 | Firebase Firestore Integration | Firestore data management and real-time task updates using addSnapshotListener(). |
| Lab 11 | Firebase Authentication | Email/password registration, login, authentication-state checking, logout and user profile storage. |
| Lab 12 | Firestore CRUD Operations | Creating, reading, updating and deleting tasks, delete confirmation dialogs, searching and filtering. |

---

## Database Design

### 1. Cloud Firestore

Firestore stores user profiles and academic tasks.

```text
users/
  {uid}/
    name: "User Name"
    email: "user@example.com"
    createdAt: timestamp

    tasks/
      {taskId}/
        id: "abc123"
        title: "Review Calculus Notes"
        description: "Prepare lecture notes"
        subject: "Mathematics"
        dueDate: "2026-12-20"
        dueMillis: timestamp
        priority: "High"
        completed: false
        createdAt: timestamp
```

### 2. Firebase Realtime Database

Realtime Database stores completed study sessions.

```text
studyLogs/
  {uid}/
    {pushId}/
      id: "session_id"
      subject: "Physics"
      minutes: 25
      timestamp: timestamp
```

### 3. SharedPreferences

SharedPreferences stores local application preferences, including:

- Login session preferences.
- Dark mode setting.
- Daily study goal.
- Focus session duration.

---

## Application Architecture

StudyMate follows a structured Android application architecture consisting of:

- **Activities:** SplashActivity, LoginActivity, SignUpActivity, MainActivity, AddEditTaskActivity, TaskDetailActivity and StudyLogActivity.
- **Fragments:** HomeFragment, TasksFragment, FocusFragment and ProfileFragment.
- **Adapters:** TaskAdapter and StudyLogAdapter.
- **Models:** Task, StudyLog and UserProfile.
- **Backend:** Firebase Authentication, Cloud Firestore and Firebase Realtime Database.
- **Local Storage:** SharedPreferences through PrefsManager.

The MainActivity manages the primary navigation between the four application fragments using BottomNavigationView and FragmentManager.

---

## How to Run the Project

### Prerequisites

- Android Studio
- Android SDK
- Java development environment
- Firebase account
- Android emulator or physical Android device (Android 8.0 or above)

### Installation Steps

**1. Clone the repository**

```bash
git clone https://github.com/Taimour2/StudyMate.git
```

**2. Open the project**

Open the cloned project folder in Android Studio.

**3. Configure Firebase**

- Create a Firebase project at https://console.firebase.google.com/
- Register your Android application using its actual application ID.
- Enable Email/Password Authentication.
- Create a Cloud Firestore database.
- Create a Firebase Realtime Database.
- Download your `google-services.json` configuration file.
- Place it inside the `app/` directory.

**4. Synchronize Gradle**

In Android Studio, select:

`File → Sync Project with Gradle Files`

**5. Run the application**

Connect an Android device or start an emulator and click the Run button.

**Minimum SDK:** 26 (Android 8.0).

**Note:** Firebase database security rules must be configured appropriately before production use. Do not commit private credentials or sensitive configuration files to a public repository.

---

## Application Screenshots

Add actual screenshots captured from the running application to a folder named `screenshots/` in the repository.

| Splash Screen | Login Screen | Sign Up Screen |
|---|---|---|
| ![Splash](screenshots/splash.png) | ![Login](screenshots/login.png) | ![Sign Up](screenshots/signup.png) |

| Home Dashboard | Tasks Screen | Focus Timer |
|---|---|---|
| ![Home](screenshots/home.png) | ![Tasks](screenshots/tasks.png) | ![Focus](screenshots/focus.png) |

| Task Details | Add/Edit Task | Profile & Settings |
|---|---|---|
| ![Task Details](screenshots/task_details.png) | ![Add Task](screenshots/add_edit_task.png) | ![Profile](screenshots/profile.png) |

---

## Future Improvements

Potential improvements for future versions include:

- Study reminders and push notifications.
- Calendar integration.
- Group study and collaboration.
- Offline data synchronization.
- Additional study analytics and progress reports.

---

## Academic Project

**Course:** Mobile Application Development (CS02310)  
**Semester:** Fall 2026  
**Section:** 7T  
**Instructor:** Arslan  
**Department:** Software Engineering  
**Faculty:** Information Technology  
**University:** The University of Lahore

**Developed by:**

- Taimour Iftikhar — 70144847
- Atinan Sohail — 70149161

**GitHub:** https://github.com/Taimour2/StudyMate

**StudyMate — Plan. Focus. Achieve.**
