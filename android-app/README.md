# ASCII Converter - Android App

This is the Android version of the ASCII Converter web app.

## Features
- Convert images to ASCII art
- Custom ASCII character palettes
- Adjustable width and contrast
- Multiple character sets (Standard, Detailed, Simple, Blocks, Unicode, Custom)
- Copy to clipboard
- Download as text file

## Requirements
- Android Studio Arctic Fox or newer
- Android SDK 24+ (Android 7.0+)
- Gradle 7.0+

## Setup Instructions

1. **Open in Android Studio:**
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to the `android-app` folder
   - Click OK

2. **Sync Gradle:**
   - Android Studio will automatically sync Gradle
   - Wait for the sync to complete

3. **Build the App:**
   - Click on "Build" > "Make Project"
   - Or press Ctrl+F9 (Windows/Linux) or Cmd+F9 (Mac)

4. **Run on Device/Emulator:**
   - Connect an Android device or start an emulator
   - Click the "Run" button or press Shift+F10
   - Select your device and click OK

## Project Structure
```
android-app/
├── AndroidManifest.xml       # App manifest with permissions
├── build.gradle              # Gradle build configuration
├── MainActivity.java         # Main activity with ASCII conversion logic
├── activity_main.xml         # UI layout file
├── strings.xml               # String resources
├── themes.xml                # App theme and colors
└── README.md                 # This file
```

## Permissions
The app requires the following permissions:
- `READ_EXTERNAL_STORAGE` - To read images from device storage
- `WRITE_EXTERNAL_STORAGE` - To save ASCII art files
- `CAMERA` - (Optional) For future camera support
- `INTERNET` - (Optional) For future online features

## Building APK
To build a release APK:
1. Click "Build" > "Generate Signed Bundle / APK"
2. Select "APK" and click Next
3. Create or select a keystore
4. Fill in the keystore details
5. Select "release" build variant
6. Click Finish

The APK will be generated in `app/release/app-release.apk`

## Notes
- Minimum SDK: Android 7.0 (API 24)
- Target SDK: Android 14 (API 34)
- The app uses Material Design components for a modern UI
- ASCII output uses monospace font for proper alignment

## Future Enhancements
- Video to ASCII conversion
- Camera integration for real-time ASCII preview
- Pride flag color modes
- Share ASCII art to social media
- Save/load custom palettes

Made with love by iris 💜
