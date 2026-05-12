# Health Scheduler

A macOS desktop app that guides you through a healthy workday — reminding you when to snack and when to move. Built with Kotlin, Compose Desktop, and Koin DI.

Source and issues: [github.com/CamiloDelReal/health-scheduler](https://github.com/CamiloDelReal/health-scheduler).

## Screenshots

Images live under [`screenshots/`](https://github.com/CamiloDelReal/health-scheduler/tree/main/screenshots) in this repository.

![Health Scheduler — snack and exercise panels with timers and daily stats](screenshots/screenshot-01.png)

## Requirements

- **JDK 17** (Amazon Corretto, Temurin, or any OpenJDK 17 distribution)

## Run

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
./gradlew run
```

## Build distributable

```bash
./gradlew packageDmg
```

The `.dmg` file will be in `build/compose/binaries/main/dmg/`.

## How it works

The app has two independent panels, each with its own timer, mode, and daily tracking. You can show or hide each panel from the menu (⋮) in the top-right corner.

### Snack Scheduler

Guides you through a healthy snack plan throughout the day.

#### Modes

| Mode | Behavior |
|------|----------|
| **Planned** | Fixed 4-step rotation: green tea + berries + chocolate → banana + almonds → green tea + berries + chocolate → apple + almonds → repeat |
| **Random** | Alternates drink/food turns with weighted randomness — berries are prioritized, chocolate is capped at 3/day |

#### Daily Tracking

- Green tea count
- Dark chocolate portions (warning at 3 = ~20g)
- Total snack count with progress bar (target: 8/day)

Stats reset automatically each day. Data is persisted to `~/.snacks-scheduler/daily_stats.json`.

---

### Exercise Scheduler

Prompts you to take short movement breaks throughout the day.

#### Exercises

| Exercise | Category |
|----------|----------|
| 🧍 Stand Up | Movement |
| 🚶 Walk | Movement |
| 🧘 Kegels | Stretch |
| 💆 Fingers & Legs Massage | Massage |

#### Modes

| Mode | Behavior |
|------|----------|
| **Planned** | Fixed 6-step rotation: Stand Up → Walk → Kegels → Fingers & Legs Massage → Stand Up + Kegels → Walk + Fingers & Legs Massage → repeat |
| **Random** | Picks from exercises not done recently; every 3rd step combines two exercises |

#### Daily Tracking

- Individual counts for each exercise type
- Total exercise count with progress bar
- Exercise history log

Stats reset automatically each day. Data is persisted to `~/.snacks-scheduler/exercise_daily_stats.json`.

---

### Timer

Each panel has its own independent timer. Choose 30, 45, or 60-minute intervals. When the timer finishes, the next instruction appears and a notification sound plays.

## Project structure

```
src/main/kotlin/com/snacks/
├── Main.kt                              # App entry point
├── di/AppModule.kt                      # Koin DI configuration
├── domain/
│   ├── model/                           # Snack, SnackInstruction, DailyStats,
│   │                                    # Exercise, ExerciseInstruction, ExerciseDailyStats,
│   │                                    # ScheduleMode
│   ├── repository/                      # SnackRepository, ExerciseRepository (interfaces)
│   └── usecase/                         # GetNextPlannedSnack, GetNextRandomSnack,
│                                        # GetNextPlannedExercise, GetNextRandomExercise,
│                                        # TrackConsumption, TrackExercise
├── data/
│   ├── local/LocalStorage               # File-based JSON persistence (snacks + exercises)
│   ├── repository/SnackRepositoryImpl
│   └── repository/ExerciseRepositoryImpl
├── presentation/
│   ├── viewmodel/SnackViewModel         # MVVM state management for snacks
│   ├── viewmodel/ExerciseViewModel      # MVVM state management for exercises
│   ├── theme/Theme                      # Light/dark Material 3 theming
│   └── ui/                             # MainScreen, TimerDisplay,
│                                        # SnackInstructionCard, DashboardPanel,
│                                        # ExerciseInstructionCard, ExerciseDashboardPanel,
│                                        # ControlButtons
└── util/                                # SystemNotifier, TrayManager
```

## Architecture

MVVM with clean architecture layers:

- **Domain** — pure Kotlin models, repository interfaces, and use cases (no framework dependencies)
- **Data** — local file persistence implementing the repository contracts
- **Presentation** — Compose UI driven by `StateFlow` from each ViewModel
- **DI** — Koin module wiring all layers together
