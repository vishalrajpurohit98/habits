# Momentum stark UI (restyle)

The look of the Momentum React app applied to this app. **Presentation only — no app logic changed.**

## What changed
- `index.html`
  - `<html id="mbs">` (scoping hook) and a light page background while loading.
  - `<style id="momentum-stark-ui">` before `</head>`: the whole restyle. Every rule is scoped under
    `html#mbs#mbs` so it wins over the older style layers without editing them.
  - `<script id="momentum-stark-ui-init">` before `</body>`: one-time switch of each profile to the new default
    look (light + mono), recorded as `state.set.starkUi`. Theme/Accent in Settings work as before afterwards.
- New font files: `oswald.woff2`, `plusjakarta.woff2`, `jetbrainsmono.woff2` (bundled, work offline).
- `sw.js`: new cache name (`momentum-stark-ui-v1`) so installed copies pick up the new look; fonts cached.
- `.github/workflows/build-apk.yml`: APK also rebuilds when `.woff2` files change.
- Tests: `s_core.py` NAV-02 reads label text instead of rendered (uppercase) text; `s_newfeat.py` UX-01 checks
  the new label-chip style instead of the old sentence-case titles.

## Design
Mono palette, 3px ink borders, hard offset shadows, square corners, Oswald uppercase headings,
JetBrains Mono labels in ink chips, Plus Jakarta Sans body. Light, dark and AMOLED supported; accent
palettes (ember, lagoon, frost, sakura, violet, mono) use the Momentum app's values.

## Also fixed (visual)
- Workouts: "Saving a session ticks Workout" text overflowing to the left.
- Money: stray empty label box at the top of the screen.

## To undo
Delete the `momentum-stark-ui` style and script blocks and the `id="mbs"` attribute.

## Verified
All 12 test suites pass (194/194), same as before the restyle.

## QA pass (end-to-end)
- Functional suites: 12/12 suites, 194/194 tests pass.
- Random-tap crash test (300 actions): 0 JS errors.
- Responsive layout at 360/390/430/768/1024/1280/1440 px: no overflow, every page renders.
- Button alignment at 390/768/1280 px: 0 misaligned rows.
- Accessibility audit (both themes, 27 screens): contrast problems 0 (the original had 4).
- Fixed in this pass: journal reader Edit button invisible in dark mode; low-contrast day numbers in the
  habit calendar; 10px Home captions; 8px lock icons; task checkboxes enlarged from 24px to 40px;
  expense category/account buttons restyled as outlined chips.

## Fixes (AI models, habit undo, settings)
- AI › Models: the "↻ Models" button and "Refresh" link now show the list they fetch (the picker used to
  redisplay the old cached list). Each provider keeps its own API key, so Groq no longer receives the
  Gemini key (and vice versa). Gemini lists the newest text models including previews; Pro models are
  labelled "paid / limited free". Groq lists its 20 newest models. A saved model is only replaced when
  it no longer exists.
- Habits: "Done today" is open by default with a clear header, so a ticked habit stays visible and one
  tap unticks it (it used to vanish into a collapsed group).
- Settings: switches render correctly (an invisible tap-area layer was painted solid), the Accessibility
  switches match, Font style works again, section header restyled, time fields no longer cut off,
  Journal reminder row no longer squeezed; the compact title bar on scroll is restyled.
- Tests updated: SET-01 ignores capitalisation; AI-16 checks the new model-list policy. 194/194 pass;
  crash test 0 errors.

## Follow-up
- Groq built-in model list updated to Groq's current lineup (GPT-OSS 120B/20B, Qwen 3.8 27B). Groq shut
  down Llama 4 Scout and Qwen3-32B (Jul 2026), Llama 3.1/3.3 (Aug 2026) and Compound (Sep 2026); retired IDs
  are removed from the cached list and a saved retired model moves to GPT-OSS 120B.
- AI chat bar: removed the fade-out gradient that made the Save/Remove/Models buttons look disabled.

## AI request layer rebuilt; habit week strip tappable
- Groq / Mistral / Cerebras / OpenRouter / xAI calls rebuilt. Groq's current models are reasoning models
  (GPT-OSS reasons at a high effort by default; Qwen 3.8 emits <think> text) and the old call sent no
  reasoning settings with a 300-2200 token limit, so replies came back empty (a blank chat bubble).
  Now: reasoning_effort low/medium (GPT-OSS) or none/default (Qwen) with hidden reasoning, extra token
  budget for thinking, max_completion_tokens on Groq, JSON mode for actions, <think> text stripped,
  retry without an option a provider rejects, retry with more room when a reply is cut off, automatic
  switch when a model is retired, and readable errors instead of a blank reply.
- Habits: tapping a day in a card's 7-day strip ticks/unticks that day again (build 84 had redrawn the
  strip without its tap action, so taps only opened the detail sheet).

## Money, Sleep and Vault removed; AI conversation fixed; backup with progress
- Removed from the app: Money (tab, Create menu, Home tiles, Insights tab, Settings, reminders), Sleep (morning
  prompt, tiles, sheet, suggestion) and Vault (Spaces tile, page). Existing data is kept and stays in backups.
  The AI declines money/sleep/vault requests and they are left out of its context.
- AI conversation: "Hello" answered "Done" (a build-69 patch replaced any reply ending in "?"); friendly
  replies labelled e.g. "greet" showed "Unsupported AI action."; empty answers showed "Done". All fixed;
  small-talk rule added to the prompt.
- Full backup: photos are read one at a time and the file is written in pieces (Android chunked save /
  browser Blob) with a progress panel and readable errors. Same file format (verified byte-identical).
  Excel export shows progress too; Share works in the browser.
- Tests: Money suite replaced by removal checks (RM-01..07); core/newfeat/secdata updated. 157/157 pass.

## Done today fixed; Tasks removed; Money and Sleep history deleted
- Habits › Done today: the organiser (build 94) re-appended the group and its cards on every run, which
  triggered itself again (~270 DOM moves a second). Real clicks (100-200 ms) landed on moving nodes, so the
  header would not collapse and ticked habits could not be unticked. It now only moves what is out of place
  (0 DOM changes when idle).
- Tasks removed like Money (tab, Create, Spaces, Today tile, Top 3, Modules, AI). Existing tasks are kept.
- Past Money (transactions, accounts/cards, bills, budgets) and Sleep records are deleted, on load and
  before every save, so a cloud sync cannot bring them back.
- Tests: Tasks suite replaced by removal checks (TRM-01..04); core/ai/newfeat/edge/money updated. 145/145.

## Clean-up, Appearance trim, Home habits, Weekly review, Backup reminder
- Excel "Everything": Habits, Log, Mood, Workouts, Journal, Summary only (no Tasks/Money/Accounts/Budgets/Sleep
  sheets or summary lines). Monthly PDF (already hidden since build 96): sleep and money removed from its content.
- Android: Tasks and Money widgets removed from the manifest (no longer offered); pinned-tasks notification and
  quick-add notification are turned off. The Log hub widget already hides Tasks and Sleep.
- AI chips: "Analyze my spending" -> "Reflect on my journal", "Overdue" -> "Mood trend"; Plan my day / Prepare
  tomorrow / Show my progress no longer mention tasks, sleep or money. "Weekly review" opens the review screen.
- Appearance: Theme, Text size, Palette, Font style, Greyscale (+ journal display options). Removed: Design
  (Modern/Classic, forced to the new look), Spaces layout, Motion, Bold text, Font weight, Accessibility.
  Bold text, font weight and accessibility were reset to their defaults once.
- Home: the Spaces grid is replaced by "Today's habits" (tick/untick from Home, tap a name for details) with
  links to the weekly review and all habits; Insights and Settings moved to header buttons.
- Weekly review: any week (arrows), habits completion and per-habit bars, needs-attention list, 7-day mood,
  journal highlights and tags, workouts; optional AI summary with one suggestion (cached per week).
  Opens from Home, Insights and the AI "Weekly review" chip; Android back closes it.
- Backup reminder: a Home card when the last backup is 30+ days old (or never, after a week of use);
  "Back up now" runs the backup, "Later" snoozes 7 days. Each successful backup resets it.
- Tests: HOME-05 (today's habits + header buttons), SET-12 (appearance), DATA-03 (6 sheets). 144/144.

## No centre +; new Android widgets
- Bottom bar: Home, Habits, AI, Journal (the centre + / desktop "Create" is gone). New habits: + on the Habits
  page; new journal entries: Write on the Journal page; workouts: "Workout" link under Today's habits on Home.
- Android: all earlier widgets (Log hub, Habits, Tasks, Money, Mood, Workout, Ask AI) are removed. Two new
  widgets in the Momentum stark style (light/dark follow the phone):
  * Habits · Check in (CheckInWidget): today's habits, box = check in / +1 / undo, name = open the habit,
    header = done / due, percentage and progress bar; tap the header to open Habits.
  * Journal (JournalWidget): one-tap mood for today (tap again to clear), Quick note (native popup, saves
    to today's journal without opening the app), Write entry (opens the editor), latest entry preview
    (opens that entry; new "openJournal" launch link on both sides).
  Verified by compiling a debug APK with the real Android toolchain (JDK 17, SDK 34, build-tools 35):
  the APK declares exactly these two widget providers. Not yet tried on a device.
- Tests: NAV-02/NAV-03 (no +), AI-12, RM-02, TRM-01 updated. 143/143; crash test 0 errors.

## Tab order, Home shortcuts, Journal clean-up
- Bottom bar / sidebar order: AI, Home, Habits, Journal (DOM order, so numbering and swipe follow).
- Home: habit check boxes removed; a Shortcuts card (Weekly review, Workout, Habits with today's count).
- Journal: Mood view no longer shows the "How are you feeling? / Write today's entry" card; AI view no longer
  shows "Talk or write about my day"; "Insights for a date range" moved from AI to Calendar (same card,
  buttons keep working). Memories (under Calendar) restyled: label chip, uppercase heading, black
  "1 YEAR AGO" tag, two-line preview instead of a one-line clip.
- Tests: NAV-02 (order), HOME-05 (shortcuts), NAV-03 (workout shortcut). 143/143; crash test 0 errors.

## AI tab refresh; Notifications trimmed
- AI tab: status chip under the title (provider · model, green when connected, red "AI not set up";
  tap to open AI configuration); greeting no longer mentions money; "What can I help with?" heading
  and starter tiles with a one-line description; conversation with black user bubbles and bordered
  "Momentum AI" reply cards (red edge on errors), header hidden while empty; chat bar chips scroll
  with a fade instead of being clipped, input and send joined. The page reserves the chat bar's height,
  so AI configuration and long chats scroll fully above it (was hidden behind it).
- Notifications: "Exact timing" and "Credit card reminders" rows removed.
- 143/143 tests; crash test 0 errors.

## AI preferences in Settings; app-wide consistency pass (final build)
- AI configuration moved off the AI tab into Settings › AI preferences (its own page, always expanded).
  Every route opens it: Settings card, AI status chip, "Set up" card, "…" › AI settings, chat error buttons.
- Automated consistency audit of 30 screens/sheets in light and dark (removed-feature wording, rounded
  corners, soft shadows, fonts, off-palette colours) plus visual review. Fixed:
  * Copy: sign-in subtitle, onboarding (welcome and sync steps; "More" no longer exists), search hint and
    placeholder, Home insight placeholder, Data › Recently deleted, Notifications card subtitle, AI setup card.
  * Style: onboarding restyled and covers the tab bar; soft shadows on journal rows, Insights cards,
    habit performance cards and workout cards; habit detail name/stats in ink; search shortcut buttons;
    Settings list rows as uppercase headings; Workouts title; Fitness chart in ink; workout personal-best
    value; Appearance presets note removed; date fields no longer clip (date-range card, new entry).
  * Hidden sheets of removed features (task, expense, budgets, sleep, bills, task/expense export) disabled.
  * Accessibility: 11px minimum for new text; 40px+ tap targets for the AI status chip and week-strip days.
- Results: 143/143 tests; crash test 0 errors; contrast issues 0; tap-target issues 0; clipped text 0;
  layout OK at 360/390/430/768/1024/1280/1440 px. Kept on purpose: red delete buttons, green/amber
  percentages in Insights, palette swatches, habit templates such as "Sleep by 11" (these are habits).

## Journal AI tab removed; request-size fix; journal links in answers
- Journal tabs: Timeline, Calendar, Photos, Mood (the AI tab only duplicated the main AI tab).
- "Request too large (413)": Groq counts prompt + reserved reply tokens against its 8,000 tokens/minute free
  limit, and the reply reservation was up to 5,200. Now: realistic reservation (+600 / +1,200 for thinking,
  max 4,096), shrunk to fit Groq's limit for long prompts; on a 413 the app reads "Limit X, Requested Y",
  retries with a smaller reservation and, if needed, trims the middle of the data context (instructions and
  question kept). Leftover money lines (MONEY this month, CATEGORIES, ACCOUNT) removed from the AI context.
  Plain-language message only if it still cannot fit.
- AI answers that mention journal entries (by date or quoted/multi-word title) get a "From your journal" row
  of buttons that open those entries; the AI is asked to cite entries as YYYY-MM-DD "Title".
- Fixed during testing: a class observer on the journal tabs re-triggered itself and froze the page.
- 143/143 tests; crash test 0 errors.
