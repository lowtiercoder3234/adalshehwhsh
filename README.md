# Cleary

A spaced-repetition flashcard & quiz app for Android — Kotlin + Jetpack Compose + Room — with a
quiet, Apple-style visual design: one accent color, near-black ink text instead of pure black, a
single flat elevation system (no shadows on chrome, ever), and full-pill buttons.

Not affiliated with Anki, Apple, or BitChord/Apple Music. The visual language follows an
Apple-style design spec (colors, type scale, spacing, shape and elevation rules supplied
separately) and takes general inspiration from BitChord's clean, Apple Music–like aesthetic —
no code or assets were copied from either; this is an original Compose implementation.

## Design system

- **Color** — a single interactive accent, Action Blue (`#0066CC`) on light surfaces, Sky Link
  Blue (`#2997FF`) on dark ones. Text uses near-black "ink" (`#1D1D1F`), never pure black.
  Background is a soft parchment off-white (`#F5F5F7`); cards sit on it in pure white (`#FFFFFF`)
  — the color *change* is what separates them, not a border or a shadow.
- **Shape** — a fixed radius scale (none → 0dp, xs → 5dp, sm → 8dp, md → 11dp, lg → 18dp, pill →
  fully rounded). Utility cards use the 18dp "lg" radius; every primary button is a full pill.
- **Elevation** — flat by design. Cards and the "+" button carry no shadow; the only depth cue is
  the surface-color change between a card and its background.
- **Type** — a 300/400/600 weight ladder (notably, no 500), with negative letter-spacing at
  display sizes. SF Pro isn't available on Android, so the system falls back to the default
  sans-serif rather than bundling font files — keeps the APK light, in the ladder's spirit.

See `app/src/main/java/com/cleary/app/ui/theme/` (`Color.kt`, `Shape.kt`, `Type.kt`, `Theme.kt`)
for the implementation, and `ui/components/` for the reusable pieces (`ClearyFab`).

## Structure

- **Folder** — top-level container. Has its own settings: rename, and a "score new decks by
  default" toggle that applies to decks you create inside it.
- **Deck** — lives inside a folder, and is one of two types:
  - **Card deck** — classic flashcards (front / back), reviewed with the Again/Hard/Good/Easy
    buttons, scheduled with the SM-2 algorithm (the same family Anki's scheduler is built on).
  - **Quiz deck** — multiple-choice questions. Answering correct/incorrect automatically grades
    the SM-2 schedule (correct → Good, incorrect → Again).
- Each deck has its own **scoring toggle** (deck settings): when on, a review/quiz session shows
  a score summary at the end (e.g. "8/10 correct (80%)").

## Batch add

Batch add is a form: every item is a set of fill-in boxes, and you can add as many items as you like
before saving. Boxes you leave completely empty are skipped; a half-filled item is highlighted and
blocks saving until it's fixed.

**From the home screen (folder list):**
- *New Folder* — create one folder by name.
- *Batch Add Folders* — one box per folder name; "Add another folder" for more.

**Inside a folder (deck list):**
- *New Deck* — create a single card deck or quiz deck.
- *Batch Add Decks* — each deck has a name box, a Cards/Quiz switch and its own entries.
- *Batch Add to Existing Deck* — pick a deck, then fill in entries that match its type.

### Card entries
Two boxes: **Front** and **Back**.

### Quiz entries
Two boxes: **Question** and **Choices**. Write the choices separated by commas, optionally inside
`<` `>`, and put `*` after the correct one:
```
<Madrid, Paris*, Rome, Lisbon>
```
No letters in the box — the quiz adds A, B, C... itself, and shuffles the order of the choices
every time a question is shown. The correct answer is tied to the choice, not its position.
To use a literal comma, `*`, `<` or `>` inside a choice, put a backslash before it (`\,`).


## Build

1. Open the project folder in **Android Studio** (Koala/2024.1+ recommended), let Gradle sync.
2. Run ▶, or from a terminal:
   ```
   ./gradlew assembleRelease
   ```
   The APK lands in `app/build/outputs/apk/release/`.
3. A GitHub Actions workflow (`.github/workflows/build.yml`) builds debug + release APKs on every
   push and uploads them as artifacts.

## Project layout

```
app/src/main/java/com/cleary/app/
├── data/        # Folder, Deck, Card, Question entities; DAOs; Room database
├── srs/         # Generic SM-2 scheduler (Sm2.kt), shared by cards and quiz questions
├── batch/       # BatchFormat.kt — parsers for the batch-add text formats
├── ui/
│   ├── theme/   # Color.kt, Shape.kt, Type.kt, Theme.kt — the design system
│   ├── components/ # Reusable pieces (ClearyFab)
│   └── *.kt     # Screens
├── MainActivity.kt   # Manual, state-based navigation between screens
└── MainViewModel.kt
```

## Ideas for further development

- `.apkg` import/export (Anki's own package format)
- Study statistics and progress charts
- Images/audio on cards or questions
- Cloze-deletion card type
- Cloud sync
