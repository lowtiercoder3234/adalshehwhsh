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

Two levels of batch add, both reachable from the "+" button:

**From the home screen (folder list):**
- *New Folder* — create one folder by name.
- *Batch Add Folders* — paste a list of names, one folder per line, and create them all at once.

**Inside a folder (deck list):**
- *New Deck* — create a single card deck or quiz deck.
- *Batch Add Decks* — paste text to create several new decks (with their cards/questions) in one
  go, using deck headers:
  ```
  [Deck: Spanish Basics | Type: card]
  Hello::Hola
  Goodbye::Adiós

  [Deck: Spanish Grammar Quiz | Type: quiz]
  Q: Which word means "the" (masculine, singular) in Spanish?
  A) la
  B) el
  C) los
  D) las
  ANSWER: B
  ```
- *Batch Add to Existing Deck* — pick a deck you already have, then paste content in the matching
  format (card or quiz) to append to it.

### Card format
One card per line: `Front text::Back text`

### Quiz format
One question per block, blocks separated by a blank line:
```
Q: Question text
A) First option
B) Second option
C) Third option
ANSWER: B
```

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
