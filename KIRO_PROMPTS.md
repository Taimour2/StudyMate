# StudyMate: Kiro prompts (design-accurate pass)

Do `INSTALL.md` first (2 minutes, by hand). Then paste these prompts into Kiro **one at a time, in order**, and wait for each to finish. After each one: Sync Now, Run, look at the screen next to the Figma image, then commit.

These prompts work whether Kiro already built the screens or not: existing screens are rewritten to match the design, and the Firebase logic that already works is kept.

---

## PROMPT 1: Install assets and theme

```text
Read design/DESIGN_SPEC.md completely (section 0 especially) and the images in design/.
I copied an asset pack into app/src/main/res: vector icons (ic_*), launcher icon (mipmap + adaptive), waves, illustrations (img_*), shapes (bg_*), Poppins fonts (res/font), colors (sm_* in studymate_colors.xml and values-night), dimens and text styles. These are final. Use them everywhere and never create substitute icons, colors or fonts.

Do this now:
1. Check the res folders: remove duplicate or conflicting resources (for example old ic_launcher.webp / ic_launcher_round.webp or old ic_launcher xml files in any mipmap folder, old ic_launcher_foreground/background that are not from the pack). The build must have exactly one ic_launcher and ic_launcher_round per density plus the adaptive ones. AndroidManifest must use @mipmap/ic_launcher and @mipmap/ic_launcher_round.
2. In the existing colors.xml and themes: remove my earlier placeholder colors and replace every usage with the matching sm_* color. Theme (light and night): Material 3 DayNight, colorPrimary = sm_primary, colorOnPrimary white, colorSurface = sm_surface, colorBackground / android:windowBackground = sm_background, colorError = sm_error, android:fontFamily and fontFamily = @font/poppins.
3. Create button styles in a new res/values/studymate_styles.xml, following DESIGN_SPEC section 0: Widget.SM.Button.Primary, Widget.SM.Button.Outlined, Widget.SM.Button.Tint, Widget.SM.Button.Danger, Widget.SM.Button.DangerTint (MaterialButton, height 52dp, cornerRadius 16dp, textAllCaps false, Poppins bold 16sp, no elevation, no inset).
4. Add utils/SystemBars.java (helper to set transparent status bar with light icons, or background-colored bars with dark icons, edge to edge, and apply insets) and extend utils/DateUtils.java with all the date helpers listed in DESIGN_SPEC section 0.
5. Add a reusable confirm dialog: res/layout/dialog_confirm.xml and a helper class utils/ConfirmDialog.java built on MaterialAlertDialogBuilder (custom view, transparent window background) exactly as in DESIGN_SPEC section 9, with parameters for title, message, positive label and positive style (danger).
6. Make sure the project compiles. List every file you created or changed.
```

---

## PROMPT 2: Splash, Login, Sign Up

```text
Read design/DESIGN_SPEC.md sections 0, 1, 2 and 3, and look at design/01_splash.jpg, design/02_login.jpg and design/03_signup.jpg.
Rebuild SplashActivity, LoginActivity and SignUpActivity (layouts and code) so they match the images and the spec exactly: gradient, contour lines, waves, logo mark, text sizes, loader dots animation, field blocks with label above, custom red error state, eye toggle, buttons, footers, status bar. Password minimum is 8. There is no "Forgot password" link. Keep the existing Firebase Authentication, Firestore profile creation, SharedPreferences session and Intent putExtra("userName") logic working. Rewrite the XML layouts from scratch instead of patching old ones. Use only resources from the asset pack. List what you changed and anything you could not match.
```

---

## PROMPT 3: Main shell, Home, Tasks list

```text
Read design/DESIGN_SPEC.md sections 0, 4, 5 and 6, and look at design/04_home.jpg, design/05_tasks.jpg and design/06_tasks_empty.jpg.
Rebuild MainActivity's bottom navigation (pill indicator, colors, 76dp height), HomeFragment, TasksFragment and the task row item_task.xml / TaskAdapter exactly as specified: banner card with img_banner_books, study time card, two stat cards, quote card, Next up rows, search field, chips All/Pending/Done, Sort chip with popup (3 sort options), "N TASKS" count line, task rows with custom checkbox, subject pill, friendly due label and priority badge, FAB, and both empty states (no tasks / no matches). Keep Firestore snapshot listeners and the existing CRUD logic working. Rewrite XML from scratch. Use only resources from the asset pack. List what you changed and anything you could not match.
```

---

## PROMPT 4: Add/Edit task, Task details, Delete dialog

```text
Read design/DESIGN_SPEC.md sections 0, 7, 8 and 9, and look at design/07_add_edit.jpg, design/08_task_details.jpg and design/09_delete_dialog.jpg.
Rebuild AddEditTaskActivity, TaskDetailActivity and the delete confirmation (use the ConfirmDialog helper) exactly as specified: top bar with title "Add task"/"Edit task", labelled fields, red error state "Enter a task title.", subject dropdown row, due date row with calendar picker, Low/Medium/High priority chips (default Medium), Save button; details cards (title + status + priority, description, subject/due/created rows), Mark Done / Mark Pending, Edit and Delete buttons, red trash tile in the top bar. Keep create, update and delete on Firestore working with the Intent "task" extra. Rewrite XML from scratch. Use only resources from the asset pack. List what you changed and anything you could not match.
```

---

## PROMPT 5: Focus, Study history, Profile

```text
Read design/DESIGN_SPEC.md sections 0, 10, 11 and 12, and look at design/10_focus.jpg, design/11_study_history.jpg and design/12_profile.jpg.
Rebuild FocusFragment, StudyLogActivity (+ adapter) and ProfileFragment exactly as specified: the circular progress ring with centered time and status text, Test 1 min chip, Reset/Start/Pause buttons with the described states, Today card, View history link; the weekly summary card with per-subject bars (HashMap) and session cards; the profile gradient header with the avatar loaded online by Glide from ui-avatars.com (with the ic_profile fallback), stats cards, daily goal slider (30 to 180, step 15), focus length popup, dark mode switch, filled red Logout button with the ConfirmDialog, and the edit-name dialog. Keep Realtime Database logging, SharedPreferences settings and Firebase sign out working. Rewrite XML from scratch. Use only resources from the asset pack. List what you changed and anything you could not match.
```

---

## PROMPT 6: Final audit

```text
Do a design audit of the whole app against design/DESIGN_SPEC.md and the 12 images in design/. For every screen, open its layout and compare it with the matching image: spacing, radius, font weights, colors, icons, labels and texts. Then go through the checklist in section 14 and section 13. Fix every difference you find (do not just report it). Search the whole project for hard coded colors (#xxxxxx), default Material or Android icons, missing Poppins, leftover placeholder text and old launcher icons, and fix them. Finally confirm the project still compiles and list anything that still differs and why.
```
