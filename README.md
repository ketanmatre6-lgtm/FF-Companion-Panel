# FF Companion Panel (independent Android overlay)

## Included
- Floating, draggable blue/black panel.
- Double-tap timing practice counter (records taps only; does not fire in the game).
- 4x4 manual marker grid for notes about locations already visible to the player.
- Minimize and close controls.
- Android overlay permission flow.
- GitHub Actions workflow to compile a debug APK in the cloud.

## Build APK from a phone using GitHub
1. Download and extract this ZIP on your phone.
2. Sign in at https://github.com/ and create a new **public or private** repository. Do not add a README, license, or .gitignore during repository creation.
3. Open the new repository and choose **Add file > Upload files**.
4. Upload all extracted project files and folders, including the hidden `.github/workflows/android-apk.yml` folder. If your phone's file picker hides dot-folders, use the GitHub web upload page in desktop mode or a Git client that preserves hidden folders.
5. Commit the files to the `main` branch.
6. Open the repository's **Actions** tab. Select **Build Android APK** and press **Run workflow** if it has not started automatically.
7. Wait for the workflow to finish with a green check mark.
8. Open the completed workflow run, scroll to **Artifacts**, and download `FF-Companion-Panel-debug`.
9. Extract the artifact ZIP. Install `app-debug.apk` on your Android phone. If Android asks, allow installation from that browser/file manager.
10. Open the app, grant **Display over other apps**, then tap **Start floating panel**.

## Build locally in Android Studio
- JDK 17
- Android SDK Platform 35
- Gradle 8.9 (the workflow downloads this automatically)
- Android Gradle Plugin 8.7.3

Open this folder in Android Studio and run the `assembleDebug` Gradle task.

## Limitations and safety
- Not affiliated with or endorsed by Garena.
- Does not read or modify Free Fire memory, files, network traffic, controls, or game state.
- Does not automate firing, force headshots, reveal hidden enemies, or evade anti-cheat.
- The double-tap feature only counts practice taps in this companion app. The grid stores manual notes, not actual game coordinates or enemy tracking.
- Third-party overlays may be restricted by game rules. No ban-free guarantee; check current Garena policies before using an overlay while playing.
- This is starter source code. The cloud workflow compiles a debug APK; it is not a Play Store release or a production-signed APK.
