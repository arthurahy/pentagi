# J ROCK Fitness Center — Android Membership App

A standalone Android application for managing gym memberships at **J ROCK FITNESS CENTER**.

## Features

| Feature | Description |
|---|---|
| **Multi-user login** | Admin and Staff roles with hashed passwords |
| **Member Management** | Add, edit, deactivate members with full profile |
| **Check-in / Check-out** | Manual search or face recognition |
| **Face Recognition** | ML Kit face detection + cosine-similarity matching |
| **Expiration Alerts** | Daily notifications for expiring/expired memberships |
| **Google Sheets Sync** | Auto-sync at 20:15 every day except Sunday |
| **Offline-first** | All data in local Room (SQLite) database |

## Gym Pricing (from J ROCK)

| Type | Price |
|---|---|
| Pendaftaran (Registration) | Rp 50,000 |
| Bulanan (Monthly) | Rp 200,000 |
| Insidentil / Per Datang | Rp 30,000 |
| Personal Training 8 Sesi | Rp 1,000,000 |
| Personal Training 1 Sesi | Rp 150,000 |
| 3 Bulan | Rp 500,000 |
| 1 Tahun | Rp 1,600,000 |

**Hours:** Buka 07:30–20:00 | Minggu: Tutup | Instagram: @jrock_gym

## Setup

### Requirements
- Android Studio Hedgehog (2023.1.1) or later
- Android SDK 34, min SDK 26
- JDK 17

### Build Steps
1. Open project in Android Studio
2. Sync Gradle
3. Replace `app/src/main/assets/service_account.json` with your Google Service Account JSON (see instructions in that file)
4. Build and run on device/emulator

### Google Sheets Setup
1. Create a Google Cloud project
2. Enable the **Google Sheets API**
3. Create a **Service Account** → download JSON key
4. Place the JSON as `app/src/main/assets/service_account.json`
5. Create a Google Spreadsheet
6. Share it with the service account email (Editor role)
7. In the app, go to **Pengaturan** → enter the Spreadsheet ID

### Default Login
- **Username:** `admin`
- **Password:** `Admin@JRock123`
  
> Change the password after first login.

## Architecture

- **MVVM** — ViewModel + LiveData + Room
- **Navigation Component** — single-activity, fragment-based
- **WorkManager** — background sync and expiration alerts
- **CameraX + ML Kit** — face detection for check-in
- **Google Sheets API v4** — cloud sync via service account

## Project Structure

```
app/src/main/java/com/jrockgym/app/
├── data/
│   ├── database/        # Room DB, entities, DAOs
│   └── repository/      # Data access abstractions
├── ui/
│   ├── home/            # Dashboard
│   ├── members/         # Member CRUD
│   ├── checkin/         # Check-in/out
│   ├── facerecog/       # Face recognition
│   ├── login/           # Authentication
│   └── settings/        # Config & sync
├── service/             # Boot receiver
├── worker/              # WorkManager tasks
└── util/                # Helpers (DateUtils, CurrencyUtils, etc.)
```
