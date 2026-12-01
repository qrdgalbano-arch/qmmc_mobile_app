# PT-CARE for QMMC — Android Frontend (Kotlin + Jetpack Compose)

A lightweight, WCAG 2.2 Level AA compliant Android mobile frontend for **PT-CARE**, the QMMC Department of Physical Medicine and Rehabilitation home-exercise application for knee osteoarthritis patients (in partnership with T.I.P.).

## Scope
- **Frontend only:** All 13 screens from `PT-CARE-for-QMMC-1.pdf` are implemented using local reactive state (`PtCareViewModel`) backed by a clean `PtCareRepository` interface (`MockPtCareRepository`).
- **Backend ready:** When the backend is ready, replace `MockPtCareRepository` with a Retrofit/Room implementation without modifying any UI screen.

## Budget Android Phone Optimizations
- **Min SDK 24 (Android 7.0+):** Broad compatibility with budget hospital and patient Android handsets.
- **Low GPU/RAM footprint:** Flat bordered surfaces instead of expensive blurred shadows; `@Immutable` UI models to minimize Jetpack Compose recompositions; compact WebP drawables (~66 KB total).
- **Small release APK:** R8 code shrinking and resource shrinking enabled in `app/build.gradle.kts`.

## WCAG 2.2 Level AA Compliance & Mockup Fixes
| Criterion | Implementation |
|---|---|
| **1.4.3 Contrast (Minimum) & 1.4.11 Non-Text Contrast** | Mathematically verified contrast ratios across all screens: Green primary (`#36633D`, 6.98:1), Pain orange (`#B83B00`, 5.73:1 — replaces failing bright orange), Danger/Cancel red (`#B31B24`, 6.78:1 — replaces unreadable pink/maroon), Sync blue (`#0B5D96`, 6.95:1), Feedback banner (`#111827` on `#FDE68A`, 14.24:1), and crisp input borders (7.58:1). |
| **2.5.8 Target Size (Minimum)** | Standardized minimum `48dp × 48dp` interactive targets on every button, top-bar pill, chip, tab, switch, and icon button (`PtCareDimens.kt`). |
| **1.3.4 Orientation** | Orientation is never locked. Camera Alignment, Active Exercise Session, and Exercise Completed screens adapt cleanly to both Landscape (Pages 6–9) and Portrait (Pages 16–18). |
| **1.4.4 Resize Text & 1.4.10 Reflow** | Working in-app **Text Size** selector (`Standard`, `Large`, `Extra Large`) layered on top of system font scaling, with scrollable layouts so text never clips. |
| **High Contrast Mode (AAA)** | Working **High Contrast** switch in Settings switches the entire app to 7:1–21:1 contrast with 2dp outlines. |
| **1.4.1 Use of Color** | Locked states, selected body-area chips, tabs, and Wi-Fi status always combine icons/borders/labels with color. |
| **3.3.1 / 3.3.2 / 3.3.8 Forms & Auth** | Persistent visible labels above inputs, password visibility toggle, inline live-region error announcements, and confirmation dialogs for Logout / End Session. |
| **4.1.2 / 4.1.3 Semantics** | TalkBack headings, roles, state descriptions, and polite live regions for rep counts, posture cues, and validation errors. |

## Consistency Fixes Resolved from PDF Mockups
- Unified prescription and schedule across all screens: `3 Sets × 10 Reps`, `Monday, Wednesday, Friday` (`Mon, 11.23.2026`, `Wed, 11.25.2026`, `Fri, 11.27.2026`).
- Removed duplicated labels (e.g., repeated `Repetitions: 10` / `Back`).
- Unified session duration formatting (`MM:SS`) between Exercise Completed and Sync Status.

## How to Open & Run
1. Extract `PTCareAndroid.zip` and open the `PTCareAndroid` folder in **Android Studio** (Ladybug 2024.2+ or newer).
2. Let Gradle sync automatically (Android Gradle Plugin `8.7.3`, Kotlin `2.0.21`, JDK 17).
3. Run on any Android 7.0+ emulator or physical budget Android device.
4. On the Login screen, tap **Login** (demo credentials are pre-filled for quick frontend testing). On the Home screen, tap the **Wi-Fi icon** in the top bar to toggle simulated Online/Offline mode for testing offline Injury Reports and Sync queuing.
