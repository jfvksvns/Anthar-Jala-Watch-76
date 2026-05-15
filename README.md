# Anthar-Jala Watch - Android App

## Project Overview
Anthar-Jala Watch is a community groundwater monitoring application for tracking borewell depth and yield, visualizing water stress through maps and heatmaps, and providing AI-powered water condition analysis.

## Features
- ✅ **Borewell Logging** - Record depth, yield, and soil type data
- ✅ **Water Status Classification** - Automatic zone detection (Safe/Medium/Critical)
- ✅ **Real-time Alerts** - Monitor groundwater stress with severity-based notifications
- ✅ **Interactive Maps** - View borewell locations with heatmap visualization
- ✅ **AI Analysis** - Gemini-powered water condition insights and recommendations
- ✅ **Recharge Guide** - Soil-specific groundwater recharge techniques
- ✅ **Analytics Dashboard** - Statistics on water zones and trends
- ✅ **User Management** - Secure login and profile management

## Tech Stack
- **Language**: Kotlin
- **Architecture**: MVVM with Repository Pattern
- **Database**: Room Database
- **Networking**: Retrofit + OkHttp
- **Dependency Injection**: Hilt
- **UI Framework**: AndroidX + Material Design 3
- **Maps**: Google Maps API
- **AI**: Gemini API

## Project Structure
```
app/src/main/
├── java/com/antharjala/watch/
│   ├── data/
│   │   ├── api/          # Gemini API service
│   │   ├── db/           # Room database setup
│   │   ├── model/        # Data classes
│   │   ├── preferences/  # SharedPreferences wrapper
│   │   └── repository/   # Data layer
│   ├── di/               # Hilt dependency injection
│   ├── domain/
│   │   └── service/      # Business logic services
│   └── ui/
│       ├── activity/     # Activities
│       ├── adapter/      # RecyclerView adapters
│       ├── fragment/     # Fragments/Screens
│       └── viewmodel/    # MVVM ViewModels
└── res/
    ├── layout/          # XML layouts
    ├── menu/            # Menu resources
    ├── values/          # Colors, strings, themes
    ├── drawable/        # Icons and shapes
    ├── navigation/      # Navigation graph
    └── xml/             # Backup rules
```

## Setup Instructions

### 1. Prerequisites
- Android Studio Arctic Fox or newer
- Java 11+
- Android SDK 34+
- Google Maps API Key (free tier available)
- Gemini API Key (free tier available)

### 2. Get API Keys
**Google Maps:**
1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project
3. Enable Maps SDK for Android
4. Create an API key
5. Update `AndroidManifest.xml` with your key

**Gemini API:**
1. Go to [Google AI Studio](https://makersuite.google.com/app/apikey)
2. Create a new API key
3. Update `AiAnalysisService.kt` with your key

### 3. Build and Run
```bash
# Clone/Extract the project
cd AntarJalaWatch

# Build the project
./gradlew build

# Run on emulator/device
./gradlew installDebug
```

## Key Features Detail

### Water Status Zones
- **Safe Zone**: Yield > 200 L/h - Stable water availability
- **Medium Zone**: Yield 100-200 L/h - Monitor and recharge
- **Critical Zone**: Yield < 100 L/h - Urgent intervention needed

### AI Water Analysis
Sends borewell metrics to Gemini API for:
- Groundwater condition assessment
- Recharge recommendations
- Water-saving tips
- Seasonal warnings

### Alert System
- Automatic alerts based on water zones
- Severity levels: Low (Safe), Medium, High (Critical)
- Timestamp tracking for trend analysis

### Maps & Heatmap
- Google Maps integration
- Borewell location clustering
- Heat intensity based on yield values
- Color coding: Green (Safe), Yellow (Medium), Red (Critical)

## Database Schema
```sql
CREATE TABLE borewell_entries (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    depth REAL NOT NULL,
    yield REAL NOT NULL,
    soilType TEXT NOT NULL,
    latitude REAL NOT NULL,
    longitude REAL NOT NULL,
    status TEXT NOT NULL,
    alert TEXT NOT NULL,
    createdAt INTEGER NOT NULL,
    userName TEXT,
    userMobile TEXT
)
```

## Navigation Flow
```
Splash Screen
├── Login (if new user)
└── Home (Dashboard)
    ├── Home - Log new entries
    ├── Map - View heatmap
    ├── Recharge - Guide library
    ├── Alerts - Notifications
    └── Analytics - Statistics
```

## Permissions Required
- `INTERNET` - API calls
- `ACCESS_FINE_LOCATION` - GPS for borewell mapping
- `ACCESS_COARSE_LOCATION` - Backup location
- `ACCESS_NETWORK_STATE` - Network status

## Building Release APK
```bash
./gradlew bundleRelease
# APK will be in: app/build/outputs/bundle/release/
```

## Troubleshooting

### Maps not showing
- Verify API key in AndroidManifest.xml
- Check Maps SDK is enabled in Google Cloud Console
- Ensure device has Google Play Services installed

### AI Analysis not working
- Verify Gemini API key in AiAnalysisService.kt
- Check internet connectivity
- Ensure API quota not exceeded

### Database errors
- Clear app data: Settings → Apps → Anthar-Jala Watch → Storage → Clear Data
- Rebuild project: `./gradlew clean build`

## Contributing
For bug reports or feature requests, please document:
1. Steps to reproduce
2. Expected vs actual behavior
3. Device info (OS version, device model)
4. Logs from Logcat

## License
This project is part of GenAI learning initiative.

## Contact & Support
For issues or questions, refer to project documentation.

---

**Version**: 1.0.0  
**Last Updated**: May 2026  
**Status**: Production Ready ✅
