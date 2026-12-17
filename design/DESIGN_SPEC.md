# StudyMate: Design-accurate screen spec

This file describes every screen exactly as designed in Figma. The design images are in `design/` (01 to 12). **Where this file and the older build guide disagree, this file wins.** Logic (Firebase, CRUD, timers) stays as in the build guide; this file defines how it must look and which labels, formats and behaviours to use.

All drawables, colors, fonts and text styles named below already exist in the asset pack (`res/`). **Use them. Do not create substitute icons, colors or fonts.**

## 0. Global rules

**Fonts.** Poppins everywhere (`@font/poppins`). Set it in the app theme: `<item name="android:fontFamily">@font/poppins</item>` and `<item name="fontFamily">@font/poppins</item>`.

**Colors.** Only `@color/sm_*` from `studymate_colors.xml` (light) and `values-night/studymate_colors.xml` (dark). Never hard code hex in layouts. Page background `@color/sm_background`.

**Text styles** (in `studymate_text.xml`): `TextAppearance.SM.Display` (40sp), `.Headline` (28sp), `.Title` (20sp), `.CardTitle` (16sp bold), `.Body` (14sp, grey), `.Caption` (12sp), `.Eyebrow` (12sp bold, uppercase, letter spacing 0.15, indigo), `.FieldLabel` (14sp bold), `.Button` (16sp bold).

**Shapes and sizes.** Screen side padding 16dp. Cards: `@drawable/bg_card` (white, 20dp radius, 1dp border, **no elevation, no shadow**). Controls (inputs and buttons): 52dp high, 16dp radius. Bottom nav 76dp high.

**Buttons** (MaterialButton, `textAllCaps=false`, 16sp bold, corner radius 16dp, height 52dp, no elevation):
- Primary: fill `sm_primary`, white text.
- Outlined: white fill, 1dp `sm_border` stroke, text `sm_primary_dark`.
- Tint: fill `sm_primary_tint`, text `sm_primary_dark`.
- Danger: fill `sm_error` (#B91C1C), white text.
- Danger tint: `@drawable/bg_btn_danger_tint`, text `sm_error`.

**Icons.** All `ic_*` vector drawables are line icons drawn in black; **tint them in the layout** (`app:tint` on ImageView or `app:iconTint` on buttons). Sizes: 24dp normal, 20dp inside small chips, 28dp on the FAB.

**System bars.** Edge to edge. On Splash, Login, Sign Up and the Profile header the status bar is transparent with **light icons** (the gradient shows behind it). On all other screens the status bar and navigation bar use `sm_background` with **dark icons**. Add small helper `SystemBars` in `utils` to set this per activity, and add top inset padding to the headers.

**Date and time formats** (add to `DateUtils`):
- `friendlyDue(millis)` returns `Today`, `Tomorrow`, otherwise `MMM d` (for example `Dec 15`).
- `dueLong(millis)` returns `Today, Dec 16` / `Tomorrow, Dec 17` / otherwise `EEE, MMM d`.
- `formField(millis)` returns `MMM d, yyyy` (for example `Dec 16, 2026`).
- `sessionTime(millis)` returns `EEE, MMM d · h:mm a` (for example `Wed, Dec 16 · 8:30 AM`).
- `eyebrowDate(millis)` returns uppercase `EEEE, MMM d` (for example `WEDNESDAY, DEC 16`).
- `weekRange()` returns `DEC 14–20` for the current Monday to Sunday week.
- `minutesLabel(min)` returns `2 h 25 min` when 60 or more, else `45 min`.

**Subjects list everywhere:** Calculus, Chemistry, Physics, History, English, Programming, Other.

**Priority styling** (same everywhere): badge = rounded 20dp background + 8dp dot + bold 14sp text.
- High: `bg_badge_high`, `ic_dot_high`, text `sm_high_text`.
- Medium: `bg_badge_medium`, `ic_dot_medium`, text `sm_medium_text`.
- Low: `bg_badge_low`, `ic_dot_low`, text `sm_low_text`.
- Padding 12dp x 6dp.

**Reusable task row** (`item_task.xml`, used on Tasks list; Home "Next up" uses the same with a plain subject text):
- Root: `bg_card`, padding 16dp, bottom margin 12dp.
- Start: CheckBox, 26dp, `android:button="@drawable/selector_checkbox"`, no text.
- Middle (14dp from checkbox): title 16sp bold (when done: strike-through and color `sm_text_secondary`); below it a row: subject pill (`bg_pill_indigo`, 12sp medium, text `sm_indigo_900`, padding 10dp x 4dp) then 8dp gap then due label from `friendlyDue` (14sp grey).
- End: priority badge.

## 1. Splash (`design/01_splash.jpg`)
- Full screen `@drawable/bg_gradient_primary`.
- `contour_lines` at top-right (200dp x 90dp, aligned top end).
- `wave_overlay` at the bottom, full width, 120dp high, `scaleType=fitXY`.
- Center column: `ic_logo_mark` 110dp; 28dp gap; "StudyMate" `TextAppearance.SM.Display` white; 8dp gap; "Plan. Focus. Achieve." 18sp, `sm_on_gradient_soft`.
- 3 loader dots, 72dp above the bottom: active dot is a 22dp x 10dp pill (`bg_dot_active`), the other two are 10dp circles (`bg_dot`). Move the active pill to the next dot every 400ms with a Handler.
- Bottom: "STUDY PLANNER", 12sp medium, letter spacing 0.25, `sm_on_gradient_soft`, 40dp above the bottom edge.
- Animation: logo + texts fade in and scale 0.9 to 1.0 over 700ms. Total splash time about 2 seconds, then route by auth state (as in the guide).

## 2. Login (`design/02_login.jpg`)
- Header: gradient, 250dp high (extends under the status bar), `contour_lines` top-right, `wave_overlay` along the bottom of the header (80dp high).
- In header: `ic_logo_mark` 64dp (start margin 16dp, 56dp from top); 24dp below it "Welcome back" (34sp bold white); 8dp below it "Log in to pick up where you left off." (16sp, `sm_on_gradient_soft`).
- Body: `sm_background`, scrollable, padding 16dp, starts right under the header.
- Field block (repeat for Email and Password):
  - Label above the field: "Email" / "Password", 16sp medium, color `sm_text_primary`.
  - Field: `EditText` 52dp high, `bg_input`, 16dp horizontal padding, no underline, hint grey. Email: `inputType=textEmailAddress`. Password: `textPassword` with an eye `ImageView` (`ic_eye`/`ic_eye_off`, 24dp, tint `sm_text_secondary`) at the end that toggles visibility.
  - Error state: label color and field background switch to `bg_input_error`/`sm_error`; an error line appears under the field in `sm_error`, 14sp medium. Hidden otherwise. Clear the error when the user types.
  - 20dp between blocks.
- "Login" Primary button, full width, 24dp above it from the password block.
- Footer (centered, 24dp under button): "New to StudyMate? " (grey 16sp) + "Create account" (16sp bold, `sm_primary_dark`), opens Sign Up.
- **There is no "Forgot password" link.**
- Validation messages: empty email "Enter your email."; bad format "Enter a valid email address."; empty password "Enter your password."; length < 8 "Password must be at least 8 characters.". Firebase failure: Toast with friendly text.
- While signing in: disable the button and show "Signing in…" on it.

## 3. Sign Up (`design/03_signup.jpg`)
- Same header as Login but 190dp high: "Create account" (34sp bold white), "Plan your study week in one place." (16sp soft white), logo mark 64dp above.
- Fields (same field block as Login): Name (hint "Ali Khan"), Email (hint "ali.khan@example.com"), Password (hint "At least 8 characters", eye), Confirm (label "Confirm", hint "Re-enter your password", eye). 16dp between blocks.
- "Sign Up" Primary button, 24dp below.
- Footer: "Already have an account? " + "Login" (bold, `sm_primary_dark`).
- Validation: name empty "Enter your name."; email as Login; password < 8 "Password must be at least 8 characters."; mismatch "Passwords do not match.".
- Wrap everything in a ScrollView.

## 4. Main shell + bottom navigation (visible on `04`, `05`, `06`, `10`, `12`)
- `BottomNavigationView` (Material 3): height 76dp, background `sm_surface`, 1dp top border `sm_border`, no elevation. Items in order: Home (`ic_home`), Tasks (`ic_tasks`), Focus (`ic_focus`), Profile (`ic_profile`). Menu titles: Home, Tasks, Focus, Profile.
- `labelVisibilityMode=labeled`, `itemIconTint=@color/bottom_nav_icon` (white when active, grey otherwise), `itemTextColor=@color/bottom_nav_item`, label 12sp medium.
- Active indicator: the pill, color `sm_primary`, 64dp x 32dp, fully rounded (`app:itemActiveIndicatorStyle` with `android:color` set). Inactive icons and labels `sm_text_secondary`.

## 5. Home (`design/04_home.jpg`)
Scrollable column, padding 16dp, bottom padding 24dp.
1. Top row: left column: eyebrow `eyebrowDate(now)` (`TextAppearance.SM.Eyebrow`), below it "Good morning, Ali" (`Headline`; greeting by hour: before 12 "Good morning", before 17 "Good afternoon", else "Good evening"; use the first name only). Right: 48dp circle button (`bg_tile_indigo` as a circle or rounded 24dp) with `ic_profile` tinted `sm_primary`; tap goes to the Profile tab.
2. Banner card (20dp below): `bg_card_banner`, height 150dp, padding 20dp. Left: eyebrow "YOUR STUDY SPACE" (12sp bold, letter spacing 0.2, color `sm_on_gradient_soft`); "Make time for deep work" (24sp bold white, max 2 lines); row "Open focus timer" (14sp medium, `sm_on_gradient_soft`) + `ic_chevron_right` 18dp. Right: `@drawable/img_banner_books` (ImageView, height 130dp, aligned end, `adjustViewBounds`). Tap anywhere on the card: switch to the Focus tab.
3. Study time card (16dp below): `bg_card`, padding 16dp. Row: "Study time today" (`CardTitle`) left, "45/120 min" (16sp bold, `sm_primary_dark`) right. Under it (12dp): `LinearProgressIndicator`, 8dp high, indicator `sm_teal`, track `sm_border`, rounded ends. Numbers: minutes from today's Realtime DB sessions / daily goal from prefs.
4. Stat row (12dp below): two equal cards with 12dp gap. Each: 44dp tile (left) + value (28sp bold) over label (14sp grey). Card 1: tile `bg_tile_indigo` with `ic_calendar` tinted `sm_primary`, value = tasks due today and not done, label "Due today". Card 2: tile `bg_tile_teal` with `ic_tasks` tinted `sm_teal_dark`, value = pending tasks, label "Pending".
5. Quote card (12dp below): background `sm_primary_tint`, 20dp radius, padding 16dp; `ic_sparkle` 24dp tint `sm_primary` + quote text in curly quotes (14sp medium, `sm_primary_dark`). Tap to show another quote.
6. Section row (24dp below): "Next up" (`Title`) left, "See all" (14sp bold, `sm_primary_dark`) right which switches to the Tasks tab.
7. Up to 3 reusable task rows (nearest not-done tasks, soonest first). In this list the subject is plain text: `Calculus · Today` under the title (14sp grey) instead of the pill. Tapping a row opens Task Details; the checkbox toggles done.
8. If there are no pending tasks, show a small card: "You're all caught up" with `ic_check`.

## 6. Tasks (`design/05_tasks.jpg`, empty state `06_tasks_empty.jpg`)
- Title "Tasks" (`Headline`) at the top, 16dp padding, 24dp below the status bar.
- Search field (20dp below the title): `bg_search`, 52dp high, `ic_search` 24dp tint `sm_text_secondary` at the start, hint "Search tasks".
- Chip row (16dp below), horizontally scrollable, 8dp gaps: **All**, **Pending**, **Done**, **Sort**. All/Pending/Done are single-select toggles with `@drawable/bg_chip` background and `@color/chip_text` text (selected = indigo pill with white text; unselected = white with border). Chip: height 40dp, 14sp medium, horizontal padding 20dp, radius 14dp. **Sort** is a plain (unselected style) chip with `ic_filter` at the start; tapping opens a PopupMenu: "Due date (soonest)", "Priority (high first)", "Title (A to Z)". Default Due date.
- Count line (20dp below chips): `5 TASKS` in `Eyebrow` style but color `sm_text_secondary` (singular `1 TASK`). Based on the filtered list.
- RecyclerView of reusable task rows. Bottom padding 100dp so the FAB never covers the last row.
- FAB: 64dp rounded square (radius 20dp), `sm_primary`, white `ic_add` 28dp, bottom end, margin 16dp above the bottom nav, soft shadow.
- Empty state when the user has no tasks at all (centered, vertically a bit above center): `@drawable/img_empty_tasks` 160dp; "No tasks yet" (`Headline` 26sp bold, centered); "Add your first task to start planning your study week." (16sp grey, centered, max width 280dp); then a Primary button "Add a task" with `ic_add` icon (wrap content width, 52dp high). FAB is still shown. If tasks exist but the search/filter matches none: same layout but title "No matching tasks", text "Try a different search or filter.", no button.
- Tap row opens Task Details. Checkbox toggles done directly. Long press = delete with the confirmation dialog (section 9).

## 7. Add / Edit Task (`design/07_add_edit.jpg`)
- Top bar (no card): `ic_arrow_back` 24dp (tint `sm_text_primary`) + title "Add task" or "Edit task" (`Headline` 26sp bold), 16dp gap. Back arrow finishes the screen.
- Whole form in a ScrollView, padding 16dp.
- Section line "Task information" (16sp medium, grey), 24dp below the bar.
- Field blocks (label above in 16sp medium `sm_text_primary`, 20dp between blocks):
  1. **Title**: hint "e.g. Review Calculus notes". Error "Enter a task title." (same error behaviour as Login: red label, red border, red message).
  2. **Description**: multi-line `bg_input`, min height 110dp, top aligned, hint "Add notes or break it into steps…".
  3. **Subject**: `bg_input` row (52dp) with the selected subject on the left and `ic_chevron_down` at the end. Tap opens a dropdown list (ListPopupWindow or a dialog list) of the Subjects. Default: Calculus.
  4. **Due date**: `bg_input` row with value `formField(date)` (default today) and `ic_calendar` 24dp at the end. Tap opens `DatePickerDialog`.
  5. **Priority**: a single-select group of 3 chips in this order **Low, Medium, High**, 8dp gap. Each chip: height 42dp, radius 14dp, padding 14dp, dot + bold 14sp text, in its priority colors (`bg_badge_*`, dot, text). The selected chip gets a 1.5dp outline in its text color (the High chip in the design is selected). Default Medium.
- **Save** Primary button full width, 28dp below the priority row (inside the scroll content). Label "Save".
- Edit mode (Intent extra "task"): fill all fields from the task, save with update. Toasts: "Task added" / "Task updated".

## 8. Task Details (`design/08_task_details.jpg`)
- Top bar: `ic_arrow_back` + "Task details" (`Headline` 26sp bold). At the end a 48dp rounded tile `bg_tile_red` with `ic_trash` tinted `sm_error`, which starts the delete confirmation.
- ScrollView, padding 16dp, cards 12dp apart.
- **Card 1** (`bg_card`, padding 20dp): eyebrow "STUDY TASK"; the task title (`Headline` 26sp bold, up to 3 lines); 16dp below it a row of two chips (8dp gap): status chip and priority badge. Status chip: pending = `bg_pill_indigo` with text "Pending" (14sp medium, `sm_primary_dark`); done = `bg_pill_teal` with "Done" (`sm_teal_dark`).
- **Card 2** (`bg_card`, padding 20dp): "Description" (`CardTitle`) then the text (16sp, grey, line spacing 1.4). If empty show "No description added." in grey.
- **Card 3** (`bg_card`, padding 20dp): three rows, 20dp apart, each: icon 22dp tint `sm_primary` + label (16sp grey) at the start and value (16sp bold, right aligned): `ic_book` Subject: the subject; `ic_calendar` Due: `dueLong`; `ic_timer_small` Created: `formField(createdAt)`.
- **Mark Done** Primary full width button with `ic_check` icon. When the task is done it reads "Mark Pending" (Outlined style).
- Row of two buttons with 12dp gap, equal width: **Edit** (Outlined, opens Add/Edit in edit mode) and **Delete** (Danger tint style: `bg_btn_danger_tint`, text and `ic_trash` icon in `sm_error`).
- Use `onResume`/snapshot to refresh after edit.

## 9. Delete confirmation dialog (`design/09_delete_dialog.jpg`)
Use `MaterialAlertDialogBuilder` (AlertDialog) with a custom view and a transparent window background, so the rounded card shows. Scrim `sm_overlay`.
- Card: `bg_dialog` (white, 28dp radius), 24dp padding, 20dp side margin (dialog width = screen minus 40dp), vertically centered.
- 56dp tile `bg_tile_red` (top-left) with `ic_trash` 28dp tinted `sm_error`.
- Title (20dp below): "Delete this task?" (`Headline` 24sp bold).
- Message (12dp below): `“<task title>” will be permanently removed from your task list.` (16sp grey).
- Buttons row (24dp below), equal widths, 12dp gap: **Cancel** (Outlined) and **Delete** (Danger filled).
- The same layout (view `dialog_confirm.xml` with title, message, positive button label and style as parameters) is reused for: delete task, delete study log ("Delete this session?"), and logout ("Log out?" / "You will need to sign in again." / buttons Cancel, Log out).

## 10. Focus (`design/10_focus.jpg`)
- Title "Focus" (`Headline`).
- "Subject" label (16sp medium) + dropdown row (same as Add Task subject dropdown), default Calculus.
- Timer ring (24dp below): a `CircularProgressIndicator` (Material), size `sm_ring_size` (240dp), indicator thickness 14dp, indicator color `sm_primary`, track color `sm_ring_track`, rounded cap, determinate, progress = remaining / total. Behind/inside it a filled circle in `sm_primary_tint`. Centered over the ring: eyebrow "FOCUS SESSION"; the time `25:00` (52sp bold); status text 16sp grey: "Ready to start" / "Focusing…" / "Paused" / "Session complete".
- Chip under the ring (centered, 16dp gap): "Test 1 min" with `ic_timer_small`, background `sm_teal_tint`, text `sm_teal_dark`, 14sp medium, radius 14dp, height 40dp. Toggle: when active, the timer uses 1 minute instead of the saved focus length (show it with a 1.5dp teal outline).
- Button row (20dp below), three buttons 8dp apart: **Reset** (Outlined, `ic_reset`), **Start** (Primary, `ic_play_filled` tinted white, weight 1.2), **Pause** (Tint style, `ic_pause`). Behaviour: Start disabled while running, Pause enabled only while running, Start reads "Resume" when paused, Reset stops and returns to the full time. Buttons are 52dp high.
- "Today" card (20dp below): `bg_card`, padding 16dp: 48dp tile `bg_tile_teal` with `ic_timer_small` tinted `sm_teal_dark`, "Today" (`CardTitle`), and at the end the total like `45 min` (24sp bold).
- "View history" (centered, 16dp below): 16sp bold `sm_primary_dark` + `ic_chevron_right`, opens Study History.
- When the timer finishes: save to Realtime Database, Toast "Session complete", reset the ring.

## 11. Study History (`design/11_study_history.jpg`)
- Top bar: `ic_arrow_back` + "Study history" (`Headline`).
- Summary card (`bg_card`, padding 20dp): eyebrow `THIS WEEK · DEC 14–20` (from `weekRange()`); big total from `minutesLabel(totalThisWeek)` (32sp bold) with a "TOTAL" pill on the right (`bg_pill_indigo`, 12sp bold letter spaced, `sm_primary_dark`). Below, up to 3 subjects with the most minutes this week: name (16sp grey) left, `70 min` (16sp bold) right, then a 8dp rounded progress bar (width relative to the top subject). Bar colors in order: `sm_bar_indigo`, `sm_bar_teal`, `sm_bar_light`; track `sm_border`. Build per-subject minutes with a `HashMap<String,Integer>`.
- "Recent sessions" (`Title`, 24dp below).
- Session card (`bg_card`, padding 16dp, 12dp apart): 48dp tile `bg_tile_indigo` with `ic_book` tinted `sm_primary`; subject (`CardTitle`) over `sessionTime` (14sp grey); at the end a pill `bg_pill_teal` with text `25 min` (14sp medium, `sm_teal_dark`, padding 14dp x 6dp). Newest first. Long press deletes with confirmation.
- Empty state: `ic_book`-style icon in a tile, "No sessions yet", "Start a focus session to see your history here."

## 12. Profile (`design/12_profile.jpg`)
- Header: gradient, about 235dp tall, extends under the status bar. `contour_lines` top-right; `wave_overlay` along the bottom (80dp). Centered: avatar 88dp circle with 3dp white ring (ShapeableImageView, circle), 12dp below it the name (24sp bold white), 4dp below the email (14sp `sm_on_gradient_soft`). Tap the avatar or name opens the "Edit name" dialog; show a small `ic_edit` 16dp (white at 70%) right after the name so users can discover it.
- **Avatar image (online + local, Lab 4):** load with Glide `https://ui-avatars.com/api/?name=<URL encoded name>&size=256&background=C7D2FE&color=3730A3&bold=true&rounded=true`, placeholder and error = circle with `ic_profile` on `sm_primary_tint`. Keep `@drawable/img_avatar_default` only as an optional demo image (do not use it as the default for every user).
- Body (`sm_background`) padding 16dp. Stats row (16dp below the header): two equal cards with 12dp gap, each a 48dp tile + value (24sp bold) over label (14sp grey): `bg_tile_indigo` + `ic_tasks` (tint `sm_primary`): total tasks, "Tasks"; `bg_tile_teal` + `ic_check` (tint `sm_teal_dark`): completed, "Done".
- "Settings" (`Title`, 24dp below).
- Card 1 `bg_card` (20dp padding): row "Daily study goal" (`CardTitle`) + value `120 min` (16sp bold `sm_primary_dark`); Slider (Material, 30 to 180, step 15, track active `sm_primary`, inactive `sm_border`) 8dp below; end labels `30 min` and `180 min` (12sp grey). Saves in prefs on change.
- Card 2 `bg_card` (20dp padding, 12dp below card 1): row 1: `ic_timer_small` (tint `sm_primary`), "Focus length" (`CardTitle`), value `25 min` (16sp grey) + `ic_chevron_down`; tap shows a popup 15, 25, 45, 50 min. Row 2 (20dp below): `ic_sparkle` (tint `sm_primary`), "Dark mode", a `SwitchMaterial` at the end. Toggling applies `AppCompatDelegate.setDefaultNightMode` immediately.
- **Logout** button: Danger (filled `sm_error`) full width, 52dp, text "Logout" (no icon), 24dp below card 2. Shows the confirm dialog; then sign out and go to Login (clear task stack).
- Edit name dialog: same dialog style as section 9 (title "Edit name", an input field in `bg_input`, buttons Cancel / Save).

## 13. Behaviour that differs from the older guide (apply these)
1. Password minimum is **8** characters (not 6) everywhere.
2. Settings slider range is **30 to 180** minutes.
3. Home has **no online banner**. The banner is the local illustration. The Glide online image is the **Profile avatar**.
4. Form validation messages are shown in custom red labels/borders (as designed), not the stock `TextInputLayout` error style. Still validate every field.
5. Login has no "Forgot password" link.
6. Priority order in the form is Low, Medium, High; default Medium.
7. Subjects list is the one in section 0.
8. Task rows show a **checkbox, subject pill and friendly due label** (Today, Tomorrow, Dec 15).
9. Tasks list shows an `N TASKS` count line and a Sort chip with 3 sort options.
10. Task Details: eyebrow text is "STUDY TASK" (there is no task type field).

## 14. Final self-check (Kiro: do this at the end and list any item you could not meet)
- [ ] Every screen visually matches its image in `design/` (spacing, radius, font weight, colors).
- [ ] No hard coded hex colors and no default Material icons in layouts. Only `ic_*` from the pack.
- [ ] No leftover placeholder or default launcher icon (`ic_launcher` is the book + check icon).
- [ ] Poppins is used on every text, including buttons, dialogs, chips and bottom nav labels.
- [ ] Light and dark mode both readable (dark uses `values-night`).
- [ ] Bottom nav pill, FAB, empty states and delete dialog match the design.
- [ ] All Toasts exist: Task added, Task updated, Task deleted, Logged out, Session complete.
