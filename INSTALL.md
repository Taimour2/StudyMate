# Install the asset pack (2 minutes)

The zip contains:
- `res/` the Android resources (icons, launcher icon, waves, illustrations, shapes, fonts, colors, text styles)
- `design/` your 12 Figma screens (`01_splash.jpg` ... `12_profile.jpg`) and `DESIGN_SPEC.md`
- `store/logo_512.png` the logo as a 512 px PNG (for GitHub README, slides and the document)
- `KIRO_PROMPTS.md` the prompts to paste into Kiro

## Steps
1. Unzip the pack somewhere.
2. Copy everything **inside** `res/` into your project's `app/src/main/res/` and choose **Merge / Replace** if asked.
   (Copy the contents of each folder: drawable, drawable-nodpi, font, color, values, values-night, mipmap-*.)
3. Copy the whole `design/` folder into the **project root** (next to `app/`).
4. In `app/src/main/res/`, delete these old files if they exist (Prompt 1 also checks this, but doing it now avoids a build error):
   - `mipmap-*/ic_launcher.webp` and `mipmap-*/ic_launcher_round.webp`
   - any `mipmap-anydpi/ic_launcher.xml` and `mipmap-anydpi/ic_launcher_round.xml`
5. Open the project in Android Studio, click **Sync Now**. A build error mentioning "Duplicate resources" means step 4 missed a file: delete the older copy and sync again.
6. Open Kiro in the same folder and paste the prompts from `KIRO_PROMPTS.md`, one by one.

## What is in `res/`
| Group | Files |
|---|---|
| Icons (tint in layouts) | ic_home, ic_tasks, ic_focus, ic_profile, ic_search, ic_calendar, ic_trash, ic_check, ic_chevron_right, ic_chevron_down, ic_arrow_back, ic_eye, ic_eye_off, ic_book, ic_reset, ic_play, ic_play_filled, ic_pause, ic_add, ic_filter, ic_lock, ic_mail, ic_logout, ic_edit, ic_timer_small, ic_sparkle |
| Brand | ic_launcher (adaptive + PNG for all densities, round, monochrome for themed icons), ic_logo_mark |
| Decoration | wave_overlay, contour_lines, bg_gradient_primary |
| Illustrations | img_empty_tasks (vector), img_banner_books (PNG), img_avatar_default (PNG, optional demo) |
| Task widgets | checkbox_checked / checkbox_unchecked / selector_checkbox, ic_dot_high / medium / low |
| Shapes | bg_card, bg_card_banner, bg_input, bg_input_error, bg_search, bg_badge_*, bg_pill_*, bg_tile_*, bg_chip, bg_dialog, bg_dot, bg_dot_active, bg_btn_danger_tint |
| Fonts | Poppins Regular, Medium, Bold + `poppins` family |
| Values | studymate_colors (light + night), studymate_dimens, studymate_text |

Icons are the open source Lucide set (ISC license). Poppins is under the SIL Open Font License. Both are fine to use in a university project.
