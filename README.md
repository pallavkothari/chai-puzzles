# Chai Puzzles

A minimalist, warm newsprint-styled Android puzzle suite built for Google Pixel phones with Jetpack Compose. 100% offline, zero permissions, and one-tap spoiler-free WhatsApp result sharing.

## Direct Download (APK)

Download the signed release APK directly on your Pixel phone:

**[Download ChaiPuzzles-v1.0.apk](https://github.com/pallavkothari/chai-puzzles/releases/download/v1.0.0/ChaiPuzzles-v1.0.apk)**

### Sideload on a Google Pixel
1. Tap the download link above on your Pixel phone.
2. Open the downloaded `ChaiPuzzles-v1.0.apk` from your browser downloads or the **Files** app.
3. If prompted, allow **Install unknown apps** for that app and tap **Install**.

## Included Games

Each game offers **Today's Daily**, **30–120 Journey Levels**, and **Endless Procedural Random Mode**:

- **WordCraft** — 5-letter word deduction with flip animations, hints, and everyday + Indian-English words (120 Journey levels + 4,700+ word dictionary).
- **Connections** — Group 16 words into 4 linked categories with one-away hints and duplicate-guess protection (30 handcrafted puzzles + 125+ modular categories for endless remixes).
- **Queens** — Color-region crown logic (5×5 to 8×8) with drag-to-paint `×` marks, independent Auto-`×`, and mathematically verified unique solutions (50 Journey levels).
- **Sun & Moon** — Balanced binary grid (6×6 & 8×8) with `=` / `×` border clues and debounced error highlights (50 Journey levels).
- **Pathway** — Draw one continuous trail through numbered waypoints while respecting dark wall barriers (50 Journey levels).
- **Sudoku** — Mini 6×6 and Classic 9×9 with peer/matching highlights, auto-stripping pencil notes, and remaining-digit counters (60 Journey levels).

## WhatsApp Sharing

Finished a puzzle? Tap **Share on WhatsApp** to post a playful, spoiler-free emoji summary grid straight to WhatsApp (or copy to clipboard). You can also share your combined **Today's Mix** scorecard from the home screen.

## Building Locally

Requires Android SDK (API 35) and JDK 17+. Because the release signing keystore is intentionally excluded from Git, configure your own keystore in `app/keystore/chai-release.jks` (or build a debug APK with `gradle assembleDebug`).
