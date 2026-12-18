# Building Woodstone

GitHub Actions builds a debug APK automatically whenever changes are pushed to `main`.

To build locally, use JDK 17 and run:

```bash
gradle :app:assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
