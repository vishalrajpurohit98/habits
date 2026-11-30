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
