# ANTHAR-JALA WATCH - COMPLETE SETUP GUIDE

## 📦 What's Included
A fully functional Android Studio project ready to build and deploy.

## ⚡ Quick Start

### Step 1: Extract & Open
1. Extract `AntarJalaWatch.zip` 
2. Open Android Studio
3. Click "Open an existing Android Studio project"
4. Select the `AntarJalaWatch` folder
5. Wait for Gradle sync to complete (2-3 minutes)

### Step 2: Configure API Keys
You MUST configure these before running:

#### A. Google Maps API
```
1. Go to: https://console.cloud.google.com/
2. Create new project OR select existing
3. Enable "Maps SDK for Android"
4. Go to Credentials → Create API Key
5. Copy the key
6. Open: app/src/main/AndroidManifest.xml
7. Find: <meta-data android:name="com.google.android.geo.API_KEY"
8. Replace AIzaSyDJE7MBzEaEqCOPvzlOAJNKVKEqN6EfKQE with your key
9. Save
```

#### B. Gemini API (for AI features)
```
1. Go to: https://makersuite.google.com/app/apikey
2. Click "Create API Key"
3. Copy the key
4. Open: app/src/main/java/com/antharjala/watch/domain/service/AiAnalysisService.kt
5. Find: private val API_KEY = "AIzaSyDJE7MBzEaEqCOPvzlOAJNKVKEqN6EfKQE"
6. Replace with your key
7. Save
```

### Step 3: Build & Run

#### Option A: Android Studio UI
1. Click "Run" → "Run app"
2. Select emulator or connected device
3. Wait for build and deployment
4. App launches automatically

#### Option B: Command Line
```bash
cd AntarJalaWatch

# Build debug APK
./gradlew build

# Install on device/emulator
./gradlew installDebug

# Run directly
./gradlew installDebug

# View logs
adb logcat
```

## 📱 Features Walkthrough

### Home Screen
- **Log Entry**: Record borewell depth, yield, soil type
- **Status Card**: Immediate feedback on water status
- **Zones**: Safe (Green) → Medium (Yellow) → Critical (Red)

### Map Screen
- **Interactive Map**: Shows all logged borehells
- **Color-coded Markers**: Visual status at a glance
- **Heatmap**: Intensity shows water stress

### Recharge Guide
- **Soil-Specific Methods**: Recommendations based on soil type
- **Search**: Find techniques by name or description
- **Details**: Step-by-step implementation guides

### Alerts
- **Real-time Notifications**: Based on water zone
- **Severity Levels**: High (Critical) → Medium → Low (Safe)
- **Timestamp**: When each alert was generated

### Analytics Dashboard
- **Statistics**: Total entries, zone breakdown
- **Percentages**: % Safe vs Critical zones
- **Refresh**: Update analytics in real-time

## 🔧 Project Structure

```
AntarJalaWatch/
├── app/
│   ├── src/main/
│   │   ├── java/com/antharjala/watch/
│   │   │   ├── AntarJalaApp.kt             # Application class (Hilt)
│   │   │   ├── data/
│   │   │   │   ├── api/                    # Gemini API service
│   │   │   │   ├── db/                     # Room database
│   │   │   │   ├── model/                  # Data classes
│   │   │   │   ├── preferences/            # User preferences
│   │   │   │   └── repository/             # Data repository
│   │   │   ├── di/                         # Hilt modules
│   │   │   ├── domain/service/             # Business logic
│   │   │   └── ui/
│   │   │       ├── activity/               # MainActivity
│   │   │       ├── adapter/                # RecyclerView adapters
│   │   │       ├── fragment/               # UI screens (6 fragments)
│   │   │       └── viewmodel/              # MVVM ViewModels
│   │   ├── res/
│   │   │   ├── layout/                     # XML layouts (9 files)
│   │   │   ├── drawable/                   # Icons & shapes
│   │   │   ├── menu/                       # Bottom navigation
│   │   │   ├── values/                     # Colors, strings, themes
│   │   │   ├── navigation/                 # Navigation graph
│   │   │   ├── xml/                        # Backup rules
│   │   │   └── mipmap/                     # App icons
│   │   └── AndroidManifest.xml             # App configuration
│   ├── build.gradle.kts                    # Dependencies & build config
│   └── proguard-rules.pro                  # Release optimization
├── build.gradle.kts                        # Root build config
├── settings.gradle.kts                     # Project settings
├── gradle/wrapper/                         # Gradle wrapper
├── README.md                               # Full documentation
└── SETUP.md                                # This file
```

## 🧪 Testing the App

### Test Data (Pre-filled for Demo)
The app comes with sample data logic:
```
Safe Zone (Green):        Yield > 200 L/h
Medium Zone (Yellow):     Yield 100-200 L/h
Critical Zone (Red):      Yield < 100 L/h
```

### Test Flows:
1. **Login Flow**
   - Enter name, phone
   - Click "Start"
   - Redirects to Home

2. **Log Entry Flow**
   - Home screen → Enter depth (feet)
   - Enter yield (L/hr)
   - Select soil type
   - Click "Log Entry"
   - See status card

3. **Map Flow**
   - Click Map icon
   - See all logged entries as markers
   - Colors = zone status
   - Tap marker for details

4. **AI Analysis Flow**
   - (Note: Requires valid Gemini API key)
   - Borewell detail → "Analyze Water Condition"
   - Receives AI recommendations

## 🛠️ Troubleshooting

### Gradle Sync Fails
```bash
# Clear cache and retry
./gradlew clean
./gradlew build
```

### App Crashes on Launch
- Check Logcat for errors
- Verify API keys are configured
- Ensure minSdk 24 is available on device

### Maps Not Showing
- Verify Maps API key in AndroidManifest.xml
- Check Google Cloud Console permissions
- Device must have Google Play Services installed

### Database Issues
- Go to: Settings → Apps → Anthar-Jala Watch → Storage → Clear Data
- Reinstall app
- Database will recreate automatically

### Build Errors
Common issues:
```
Error: "Unresolved reference to R"
→ Solution: Build → Clean Build → Rebuild Project

Error: "API key is invalid"
→ Solution: Verify AndroidManifest.xml has correct key

Error: "Hilt annotation not found"
→ Solution: ./gradlew clean build
```

## 📲 Deployment

### Create Release APK
```bash
./gradlew bundleRelease
# Output: app/build/outputs/bundle/release/app-release.aab
```

### Key Signing (Required for Play Store)
1. Generate keystore:
```bash
keytool -genkey -v -keystore release.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias antharjalawatch
```

2. Update build.gradle.kts:
```kotlin
signingConfigs {
    release {
        storeFile = file("release.jks")
        storePassword = "your_password"
        keyAlias = "antharjalawatch"
        keyPassword = "your_password"
    }
}
```

## 📊 Architecture Overview

### MVVM + Repository Pattern
```
UI Layer (Fragments) 
  ↓ (observes)
ViewModel (Kotlin Flow/LiveData)
  ↓ (uses)
Repository (Data access)
  ↓ (reads/writes)
Data Layer (Room DB, API, SharedPrefs)
```

### Dependency Injection (Hilt)
- Automatic constructor injection
- Singleton services (@Singleton)
- Activity/Fragment scoped ViewModels (@HiltViewModel)
- Zero boilerplate

### Database (Room)
- 1 table: `borewell_entries`
- Async operations with Coroutines
- Type-safe queries

## 📝 Important Notes

⚠️ **API Key Security**
- Never commit real API keys to version control
- Use environment variables for production
- Create separate keys for dev/prod

⚠️ **Permissions**
- Location permission needed for GPS features
- Requested at runtime (Android 6.0+)
- User can deny - app handles gracefully

⚠️ **Data Privacy**
- User data stored locally only
- No personally identifiable info shared
- Borewell locations approximate (not exact)

## 🚀 Next Steps

1. **Configure API Keys** (REQUIRED)
2. **Build and Test** on emulator/device
3. **Customize** colors in `values/colors.xml`
4. **Add** your branding/logos
5. **Deploy** to Google Play Store

## 📚 Resources

- **Android Docs**: https://developer.android.com/docs
- **Jetpack Architecture**: https://developer.android.com/jetpack/guide
- **Google Maps**: https://developers.google.com/maps/documentation/android-sdk
- **Gemini API**: https://ai.google.dev/

## ✅ Checklist Before Launch

- [ ] API keys configured
- [ ] App builds without errors
- [ ] Tested on physical device
- [ ] Tested all 5 main screens
- [ ] Maps show correctly
- [ ] Alerts generate on data entry
- [ ] Database persists data across app restart
- [ ] Permissions working
- [ ] No crashes in logcat
- [ ] ProGuard rules configured (for release)
- [ ] Keystore created and configured
- [ ] Privacy policy reviewed

## 🤝 Support

For issues:
1. Check README.md for feature details
2. Check Logcat for error messages
3. Verify API keys and permissions
4. Try clean build: `./gradlew clean build`

---

**Version**: 1.0.0  
**Status**: Production Ready ✅  
**Last Updated**: May 2026

Happy building! 🚀
