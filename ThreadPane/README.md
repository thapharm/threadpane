# ThreadPane

ThreadPane is an offline-first UI prototype for a foldable-focused Reddit client. It recreates the approved mockup as a runnable Android app with:

- A compact, single-column cover-screen experience
- An unfolded navigation + feed + detail/comments layout
- A special tabletop layout when a horizontal half-open fold is detected
- State continuity when the window folds, unfolds, rotates, or resizes
- Interactive feed switching, post selection, voting, saving, and compact back navigation
- Local mock content so development is not blocked by Reddit API approval

## Open and run

1. Open this folder in Android Studio.
2. Allow Gradle sync to finish.
3. Run the `app` configuration on a Galaxy Z Fold device or foldable emulator.

The project uses Android API 36, AGP 8.12.0, Gradle 8.13, Kotlin 2.1.20, the June 2026 Compose BOM, and WindowManager 1.5.1.

## Foldable test setup

Use Android Studio's Device Manager to create a foldable virtual device. Resize, fold, unfold, rotate, and use the emulator posture controls while the app is running. The feed selection and currently selected post should remain intact.

## Next production milestones

1. Apply for Reddit Data API access and register the OAuth client.
2. Add an API-backed repository behind the same UI models.
3. Store tokens with encrypted Android storage and use browser-based OAuth.
4. Add Paging 3, Room caching, media playback, post creation, and account management.
5. Add screenshot, accessibility, adaptive-layout, and repository tests.

Do not scrape Reddit or ship credentials inside the APK. Review Reddit's current Developer Terms and Data API Terms before connecting live data.
