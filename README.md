# StudyMate — Smart Daily Study & Task Companion

A native Android app built for the Mobile Application Development course.  
It helps students plan tasks, track study sessions, and stay focused.

---

## Team Members

| Name | SAP ID |
|---|---|
| Name 1 | SAP ID 1 |
| Name 2 | SAP ID 2 |

---

## Features

- **Splash screen** with animated logo
- **Email / Password authentication** (Firebase Auth)
- **Task management** — create, edit, delete, filter, search (Firestore)
- **Focus timer** — countdown with pause/resume, 1-min test mode (CountDownTimer)
- **Study log history** — sessions saved to Realtime Database, per-subject summary
- **Home dashboard** — greeting, study progress, stats, quote, next-up tasks
- **Profile & settings** — edit name, daily goal, focus length, dark mode toggle
- **Dark mode** — full DayNight theme support

---

## Tools & Technologies

| Tool | Purpose |
|---|---|
| Android Studio | IDE |
| Java | Programming language |
| Firebase Authentication | Login / Sign-up |
| Cloud Firestore | Tasks + user profile storage |
| Firebase Realtime Database | Study session logs |
| Glide | Online banner image loading |
| Material Components | UI components & theming |
| GitHub | Version control |

---

## Lab Mapping

| Lab | Topic | Where used in this project |
|---|---|---|
| Lab 1–2 | OOP, ArrayList, HashMap, try-catch | `Task.java`, `StudyLog.java`, `UserProfile.java` (models with constructors/getters/setters); `StudyLogActivity.java` uses `HashMap<String,Integer>` for per-subject summary; every Firebase call wrapped in try-catch |
| Lab 3 | XML layouts, `findViewById`, Toast | All XML layouts (`activity_login.xml`, `fragment_tasks.xml`, etc.); every activity uses `findViewById`; Toast shown after every create/update/delete/login/logout |
| Lab 4 | ImageView, Glide, Intents, lifecycle | `HomeFragment.java` loads banner via `Glide.with().load(url).into(ivBanner)`; `ic_error_placeholder.xml` as placeholder; `onStart`/`onStop` attach/remove listeners; `Intent` used throughout |
| Lab 5 | Splash animation, launcher icon, SignUp/SignIn, putExtra/getStringExtra | `SplashActivity.java` runs `R.anim.fade_scale_in`; adaptive icon in `mipmap-anydpi/`; `SignUpActivity.java` + `LoginActivity.java`; `intent.putExtra("userName", name)` → `getIntent().getStringExtra("userName")` in `MainActivity` |
| Lab 6 | BottomNavigationView, Fragments | `activity_main.xml` has `BottomNavigationView`; `MainActivity.java` swaps `HomeFragment`, `TasksFragment`, `FocusFragment`, `ProfileFragment` via `FragmentManager.beginTransaction().replace()` |
| Lab 7 | RecyclerView, CardView, ScrollView | `TaskAdapter.java` + `StudyLogAdapter.java` with ViewHolder pattern; `item_task.xml` and `item_study_log.xml` are CardView layouts; all detail/form screens wrapped in `ScrollView` |
| Lab 8 | Intent data passing, SharedPreferences | `TaskDetailActivity` receives `task` via `intent.putExtra("task", task)` (Serializable); `PrefsManager.java` wraps SharedPreferences for session, dark mode, daily goal, focus minutes |
| Lab 9 | Firebase Realtime Database | `FocusFragment.java` saves sessions to `studyLogs/{uid}/{pushId}` via `dbRef.push().setValue()`; `StudyLogActivity.java` reads with `addValueEventListener`; `HomeFragment.java` reads today's minutes |
| Lab 10 | Firestore + `addSnapshotListener` | `TasksFragment.java` attaches `addSnapshotListener` on `users/{uid}/tasks` ordered by `dueMillis`; listener removed in `onStop`; real-time list updates on add/edit/delete |
| Lab 11 | Firebase Auth, auth check, logout, profile in Firestore | `LoginActivity.java` calls `signInWithEmailAndPassword`; `SplashActivity.java` checks `FirebaseAuth.getCurrentUser()`; `ProfileFragment.java` calls `FirebaseAuth.signOut()` + clears prefs; user profile stored in `users/{uid}` |
| Lab 12 | Firestore CRUD, AlertDialog before delete, search/sort/filter | `AddEditTaskActivity.java` does `collection.add()` (create) and `document.update()` (edit); `TaskDetailActivity.java` does `document.delete()` after `AlertDialog` confirmation; `TasksFragment.java` filters by chip (All/Pending/Done) and searches by title/subject client-side |

---

## Firestore Data Structure

```
users/
  {uid}/
    name: "Ali Khan"
    email: "ali@example.com"
    createdAt: 1700000000000
    tasks/
      {taskId}/
        id: "abc123"
        title: "Review Calculus notes"
        description: ""
        subject: "Maths"
        dueDate: "2024-12-20"
        dueMillis: 1734652800000
        priority: "High"
        completed: false
        createdAt: 1700000000000
```

## Realtime Database Structure

```
studyLogs/
  {uid}/
    {pushId}/
      id: "-NxABC123"
      subject: "Physics"
      minutes: 25
      timestamp: 1734652800000
```

---

## Steps to Run

1. Clone the repository
   ```
   git clone https://github.com/your-username/StudyMate.git
   ```
2. Open in **Android Studio**
3. Add your own `google-services.json` to the `app/` folder
   - Create a Firebase project at [console.firebase.google.com](https://console.firebase.google.com)
   - Enable **Email/Password** Authentication
   - Create a **Firestore** database (test mode)
   - Create a **Realtime Database** (test mode)
   - Download `google-services.json` and place in `app/`
4. `File → Sync Project with Gradle Files`
5. Run on emulator or device (minSdk 26)

---

## Screenshots

| Splash | Login | Sign Up |
|---|---|---|
| _screenshot_ | _screenshot_ | _screenshot_ |

| Home | Tasks | Focus |
|---|---|---|
| _screenshot_ | _screenshot_ | _screenshot_ |

| Task Detail | Add Task | Profile |
|---|---|---|
| _screenshot_ | _screenshot_ | _screenshot_ |
