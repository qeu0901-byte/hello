# Dragon Offline — Android starter project

A small original 2D pixel-art offline RPG prototype inspired by classic side-scrolling MMORPGs.
It uses only Android SDK APIs and Kotlin; no network permission, server, or third-party game assets.

## Included in this prototype
- Landscape side-view map with original primitive pixel-art visuals
- Move left/right, attack nearby monsters
- Monster HP, EXP, coins, level progression
- Local save using Android SharedPreferences
- Offline by design

## Build an APK
### Android Studio (Windows/macOS/Linux)
1. Install Android Studio and Android SDK Platform 35.
2. Open this `DragonOffline` folder.
3. Let Gradle sync.
4. Choose Build > Build Bundle(s) / APK(s) > Build APK(s).
5. The debug APK is normally at `app/build/outputs/apk/debug/app-debug.apk`.

### Android phone
You can try importing the project into an Android IDE that supports Kotlin + Gradle Android projects (for example AndroidIDE). Install its required JDK/SDK/build tools, open this folder, sync Gradle, then run the `assembleDebug` task. Mobile IDE compatibility varies by Android version and available storage.

## Controls
- Left / right: hold the arrow buttons
- DANH: attack the closest monster within range
- CHOI: show a simple quest hint

## Save data
Progress is stored locally in app preferences. Android Settings > Apps > Dragon Offline > Storage > Clear data will erase the save.

## Notes
This is a playable starter prototype, not a full MMORPG clone. It currently has one test area and basic monster combat. The art, characters, names, and code are original and do not include assets from Ngọc Rồng Online or Dragon Ball.
