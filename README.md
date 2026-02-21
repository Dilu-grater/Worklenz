# Worklenz MVP (Android, Kotlin)

This commit provides an MVP Android app implementing the requested testing baseline:

- 3-screen onboarding flow
- Main dashboard with active goals, quick focus start, progress stats, and motivational quote
- Goals list with Active/Completed/All filtering and FAB
- Goal create screen with preview and save/cancel
- Focus mode timer with progress animation and confetti completion effect
- App selection screen with search + select/deselect all
- Settings screen with toggles and placeholders
- Room persistence for goals
- ViewModel unit test + instrumentation startup test

## Notes

- App blocking is scaffolded via app-selection UI only (real blocking moved to Phase 2).
- Quote system is local and lightweight in MVP (expandable to 500+ entries).

## Build

```bash
./gradlew test
./gradlew connectedAndroidTest
```


## Preview

See `PREVIEW.md` for a concise walkthrough of each MVP screen.
