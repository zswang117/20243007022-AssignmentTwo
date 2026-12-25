# Whack-a-Mole (COMPX202/Y05853 – Assignment Two)

Android implementation of the classic "Whack-a-Mole" arcade game, built to the
specification in *Assignment Two: Android, UML, and Design Patterns*.

* **Package:** `com.compx202.whackamole`
* **Language:** Java, single module (`:app`)
* **minSdk 24 / targetSdk 35 / compileSdk 35** (Android Studio Ladybug or newer, AGP 8.13, Gradle 8.13, JDK 17+)

## How the game works

1. `MainActivity` shows the banner and the **Play Game** / **Leaderboard** buttons.
2. **Play Game** opens `GameActivity`: a 3×3 grid of holes, a 30 second timer and the score.
3. Every 700 ms a mole pops out of a randomly chosen hole (never the same hole twice in a row).
   Tapping the mole scores one point; the mole disappears immediately, a tap on an empty hole scores nothing.
4. When the countdown reaches zero the game screen hands its score to `PlayerActivity`,
   which asks for a name and one of six avatar colours.
5. **Submit** stores the result in `Leaderboard` and opens `LeaderboardActivity`,
   which lists the five best games of the session.

## UML: class diagram (Appendix D)

| Class | Responsibility | Notes |
| --- | --- | --- |
| `MainActivity` | Start screen, two `android:onClick` handlers | `onClickPlay()`, `onClickLeaderboard()` |
| `GameActivity` | Owns one `GameLogic`, builds the nine hole views | `gameLogic` field as in the diagram |
| `GameLogic` | Score, countdown, mole scheduling, tap handling | fields/methods follow the diagram: `MOLE_DISPLAY_TIME`, `GAME_DURATION`, `currentScore`, `timeRemaining`, `currentMoleIndex`, `moleHandler`, `moleRunnable`, `gameTimer`, `random`, `moles`, `scoreTextView`, `timerTextView`, `isGameRunning`, `context`; `startGame()`, `startTimer()`, `startMoleLoop()`, `stopMoleLoop()`, `showMole()`, `hideMole()`, `updateScoreText()` |
| `Mole` | One hole: index, `ImageView`, visibility flag | `getIndex()`, `getImageView()`, `isVisible()`, `setVisible()` |
| `PlayerActivity` | Score display, name + avatar input, submit | `tv_playerscore`, `et_playername`, `rg_avatar`, `finalScore`, `leaderboardInstance`, `onclickSubmit(View)` |
| `Leaderboard` | Singleton holding the top five `Player` objects | private constructor + `getInstance()`, `updateLeaderboard(Player)`, `getLeaderboard()` |
| `Player` | Immutable name / avatar / score triple | `Player(name, avatar, score)` and three getters |
| `LeaderboardActivity` | Fills the five rows of the leaderboard layout | `onCreate()` only, as in the diagram |

Two small additions were needed to keep the app correct without changing the
documented API:

* `PlayerActivity.EXTRA_FINAL_SCORE` – the intent key `GameLogic` uses to pass the
  finished score on.
* inside `GameLogic` the tap listener and the countdown's `onFinish()` check
  `isFinishing()` / `isDestroyed()` before starting the next activity, so pressing
  back during the last second cannot open a player screen for a dead game.

## UML: state diagram (Appendix C)

```
MainActivity ──Play Game──▶ GameActivity ──countdown finishes──▶ PlayerActivity
     ▲                            │                                    │
     │◀────────Back───────────────┘                          Submit    │
     │                                                                 ▼
     └────────────────Back────────────────────────────────── LeaderboardActivity
```

`GameActivity` and `PlayerActivity` are declared with `android:noHistory="true"`
(Appendix E.3), so the back button always returns to `MainActivity` instead of
replaying a finished game.

## Layouts (Appendix A)

| Activity | Structure |
| --- | --- |
| `activity_main` | vertical `LinearLayout` → banner `ImageView` (weight 8) + two `ConstraintLayout`s (weight 2, margin 20dp) holding the buttons |
| `activity_game` | vertical `LinearLayout` → header block (weight 1: logo weight 3, timer/score row) + three horizontal rows (weight 1) of three `ImageView`s, ids `iv_without_mole_01` … `iv_without_mole_09`, padding 2dp |
| `activity_player` | logo (weight 1), score `TextView` (weight 1), name/avatar block (weight 1, margin 20dp, `wrap_content` so the six colour options are never clipped), spacer (weight 6), `ConstraintLayout` with the **Submit** button (weight 2, padding 20dp) |
| `activity_leaderboard` | logo (weight 1), title (weight 1), five rows (weight 9, margin 20dp) with `iv_leaderboard_avatarN`, `tv_leaderboard_nameN`, `tv_leaderboard_scoreN` |

Text sizes come from the `Title`, `Headline`, `Large` and `Medium`
`textAppearance` styles in `res/values/styles.xml`, and the given purple
`#6750A4` is the theme colour (`res/values/colors.xml`).

## Project structure

```
app/src/main/
├── AndroidManifest.xml          four activities, noHistory on Game/Player
├── java/com/compx202/whackamole/
│   ├── MainActivity.java        start screen
│   ├── GameActivity.java        game screen
│   ├── PlayerActivity.java      name / avatar / submit
│   ├── LeaderboardActivity.java five-row leaderboard
│   ├── GameLogic.java           game rules, timer, mole loop
│   ├── Mole.java                one hole
│   ├── Player.java              one finished game
│   └── Leaderboard.java         singleton top-five list
└── res/
    ├── layout/                  the four layouts above
    ├── drawable/                supplied artwork + rounded purple button shape
    └── values/                  strings, colours, styles, theme
```

## Build and run

Open the project folder in Android Studio and run the `app` configuration on a
Pixel 6 (API 35) emulator, or from the command line:

```bash
./gradlew assembleDebug          # APK at app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # install on a running emulator/device
```

`local.properties` (which points at your own Android SDK) is not committed – Android
Studio creates it automatically, and from the command line you can create it with
`sdk.dir=/path/to/Android/Sdk`.

## Possible extension (Appendix E.5 bonus, not required)

`LeaderboardActivity` could be rewritten with a `ListView` and a custom adapter
instead of the five hard-coded rows. It carries no marks, so the fixed rows that
the layout diagram asks for are kept.
