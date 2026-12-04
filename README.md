# FitnestX — Fitness Tracker App

> **Everybody Can Train**

FitnestX is a native Android fitness tracking app that helps users log workouts, track calories, set fitness goals, and follow their progress over time — all from a simple, touch-friendly interface designed to be usable mid-workout.

![FitnestX splash screen](images/08-splash-logo.png)

## ✨ Features

- **Account & profile**
  - Register and log in with email and password
  - Complete your profile with age, height, and weight
  - Edit profile and log out from the navigation drawer
  - Failed-login tracking and account lockout for security
- **Activity tracking**
  - **Running** — GPS map tracking with a Start button
  - **Cycling** — distance and duration tracking
  - **Weightlifting** — sets, reps, and weight lifted
  - **BMI** — tracked as an activity type
  - Calories burned are calculated for each activity
- **Home dashboard**
  - Calories goal vs. current calories, shown as progress rings
  - Daily activity calories chart, broken down by running, cycling, and weightlifting
  - Quick access to create a new goal
- **Goals & progress**
  - Create fitness goals by activity type, with a target value, unit, start date, and end date
  - Log progress against a goal and view it over time
- **Designed for workouts**
  - Large, touch-friendly buttons and clear icons
  - Minimal distractions while exercising
  - Real-time feedback while tracking

## 📱 Screenshots

| Login | Register | Complete profile |
| --- | --- | --- |
| ![Login screen](images/01-login.png) | ![Register screen](images/02-register.png) | ![Complete your profile screen](images/03-update-profile.png) |

| Home dashboard | Navigation drawer | Running (GPS map) |
| --- | --- | --- |
| ![Home dashboard](images/04-home.png) | ![Navigation drawer](images/05-navigation-drawer.png) | ![Running activity with map](images/06-run-activity.png) |

| Weightlifting | Splash / logo | App icon |
| --- | --- | --- |
| ![Weightlifting exercises](images/07-weightlifting-activity.png) | ![FitnestX splash screen](images/08-splash-logo.png) | ![App icon on home screen](images/09-app-icon.png) |

### Weightlifting exercises

The weightlifting screen includes a guided list of exercises, for example:

Warm Up · Jumping · Skipping · Squats · Arm Raises · Incline Push-ups · Push-Ups · Weightlifting — each with a time or rep count, plus **Start Workout** / **Stop Workout** controls.

## 🛠️ Tech Stack

| Area | Technology |
| --- | --- |
| Platform | Android (native) |
| Language | Kotlin |
| IDE | Android Studio |
| Database | MySQL 8.0 |
| Maps / location | GPS (Google Maps in the running view) |
| Version control | Git / GitHub |

### Native vs. cross-platform — why native was chosen

Native Android was chosen for this app because fitness tracking depends on real-time sensor data: GPS for location, the accelerometer for movement, and fast, responsive updates while running, cycling, or lifting. Native development gives direct access to those platform features and the best performance for real-time tracking, at the cost of maintaining a separate codebase per platform. Cross-platform frameworks (Flutter, React Native, Xamarin) can share one codebase across iOS and Android, but may not match native speed for real-time sensor work and can need native bridging code for platform-specific features such as health APIs and push notifications.

## 🏗️ Architecture

The app uses a layered design:

- **Presentation (UI)** — screens for login, registration, profile, home, and each activity type
- **Logic** — activity tracking, calorie calculation, and goal/progress handling
- **Data** — MySQL database storing users, activities, goals, and progress logs

### Object-oriented design (Kotlin)

- **`BaseActivity`** — shared setup for all activities: toolbar configuration, navigation, and permission handling. `RunningActivity`, `CyclingActivity`, and `WeightLiftingActivity` inherit from it, so common behaviour is written once.
- **`ExerciseTracker` interface** — defines `startTracking()`, `stopTracking()`, and `calculateCalories()`. `RunningTracker`, `CyclingTracker`, and `WeightLiftingTracker` each implement it with their own logic for that exercise type (polymorphism).
- **Custom views** — reusable UI controls such as `CustomGraphView` (charts) and `CustomInputField` (validated input), derived from Android's base `View` / `TextView` classes, used across screens.

### Development process

Built following the SDLC: requirements → UI/UX and database design → development → testing (unit, UI, and performance checks) → deployment to Google Play / the App Store, with updates after release.

## 🗄️ Database

The full schema is in [`schema.sql`](schema.sql). It contains four tables:

| Table | Purpose |
| --- | --- |
| `users` | Account details — username, email, hashed password, age, height (cm), weight (kg), failed-login count, lock status, created date |
| `activities` | One logged activity — type (`running`, `cycling`, `weightlifting`, `bmi`), duration, distance, sets, reps, weight lifted, calories burned, date/time |
| `fitness_goals` | A user's goal — activity type, target value and unit, start and end dates |
| `progress_logs` | Progress entries linked to a goal and a user — progress value and date |

Relationships: `activities.user_id → users.id`, `fitness_goals.user_id → users.id`, `progress_logs.goal_id → fitness_goals.id`, `progress_logs.user_id → users.id` (activities and progress logs are deleted with the user).

> ⚠️ **Do not upload a database dump containing real user data.** The schema file here contains table definitions only — no user rows, emails, or password hashes. Keep database credentials out of the repository (use environment variables or a local config file that is not committed).

## 🚀 Getting Started

### Prerequisites

- Android Studio (latest stable)
- JDK (as required by your Android Studio / Gradle version)
- An Android emulator or a physical Android device
- MySQL 8.0 (for the database)

### Setup

1. Clone the repository:

   ```bash
   git clone https://github.com/MyoKoKoAung159/Fitness-Tracker-App.git
   cd Fitness-Tracker-App
   ```

2. Create the database:

   ```bash
   mysql -u root -p < schema.sql
   ```

   Or import `schema.sql` using MySQL Workbench / phpMyAdmin.

3. Update the database connection settings in the app to point to your MySQL server (host, database name, username, and password). Do not commit real credentials.

4. Open the project in Android Studio, let Gradle sync, then run it on an emulator or a connected device.

## ▶️ How to Use

1. Open the app and tap **Get Started**.
2. **Register** an account, then complete your profile (age, weight, height).
3. From **Home**, check your calories goal and daily activity chart.
4. Tap **Create Goal** to set a new fitness goal.
5. Go to the **Activity** tab, pick **Run**, **Cycling**, or **Weightlifting**, and tap **Start**. Tap **Stop** when you finish — the activity, distance, duration, and calories burned are saved.

## ⚠️ Limitations

- Tracking accuracy depends on the device's sensors (GPS, accelerometer), which vary between devices — especially for biometrics and physical activity.
- The UI must adapt to different screen sizes (phones and tablets), which needs responsive design and testing on multiple devices.
- Features such as heart-rate monitoring, GPS tracking, and wearable integration depend on the device and its available APIs.

## 🔮 Future Improvements

- Heart-rate monitoring and wearable device integration
- More detailed trend analysis and personalised insights
- Push-notification reminders and motivational messages
- Offline tracking with sync when back online
- iOS version (native Swift, or a cross-platform build)

## 📚 References

- Okiche, E., 2024. *Kodeco — Introduction to Kotlin Object-Oriented Programming.* https://www.kodeco.com/android/programs/kotlin-essentials/object-oriented-programming/43817542-introduction-to-kotlin-object-oriented-programming
- Talevska, M., 2025. *TestDevLab — Mobile Application SDLC.* https://www.testdevlab.com/blog/mobile-application-sdlc
- Vahromovs, V., 2021. *Built In — Native vs. Cross-Platform App Development.* https://builtin.com/software-engineering-perspectives/native-vs-cross-platform-app-development

## 📄 License

This project is shared for portfolio and learning purposes. Add a `LICENSE` file if you want to release it under a specific open-source licence.
