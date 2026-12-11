LT MEDIA PLAYER - ANDROID PROJECT

Project files:
- settings.gradle
- build.gradle
- gradle.properties
- app/build.gradle
- app/src/main/AndroidManifest.xml
- app/src/main/java/com/lt/mediaplayer/MainActivity.java
- app/src/main/res/values/styles.xml
- app/src/main/res/drawable/ic_launcher.xml
- .github/workflows/build-apk.yml

GITHUB UPLOAD:
1. Create/open repository: LT-Media-Player (or your chosen repository).
2. Upload all files and folders preserving the exact paths.
3. Commit to the main branch.
4. Open Actions and run "LT Media Player APK" using Run workflow.
5. When it finishes, open the run and download artifact "LT-Media-Player-APK".
6. Extract the artifact ZIP and install app-debug.apk.

APP:
- App label: LT Media Player
- Package: com.lt.mediaplayer
- Android minimum: API 23
- Uses AndroidX Media3 ExoPlayer.
- Supports selecting audio/video using Android document picker.
- Declares Android VIEW handlers for content:// and file:// audio/video MIME types.

IMPORTANT:
- This is a starter project source ZIP, not a tested APK.
- The GitHub Actions build and real-device "Open with" behavior have not yet been run or verified.
- Android may show a chooser or may use the user's default app depending on device and Android version.
- Playback depends on the media format and device codecs.
- The supplied HTML design is represented by the native player screen in this build. It is not embedded as a WebView page.
