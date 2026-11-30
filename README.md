# NEXORA
One device. Infinite environments.

Android launcher built with Kotlin + Jetpack Compose + Room + DataStore. Backend: Supabase (`supabase/schema.sql`).

## Run
1. Open the folder in Android Studio (Koala or newer), let Gradle sync.
2. Run on a device or emulator (minSdk 26).
3. Press Home and choose NEXORA as the default home app.

## Done so far
- Design tokens sampled from the reference screenshots (`ui/theme/Color.kt`)
- Onboarding: role, name, welcome, phone use, Worlds, interests, typewriter finish
- Home: Reality Switch, active World card, Tasks and Focus widgets, app grid, dock
- Room database for Worlds, DataStore for profile, HOME launcher intent

## Next
My Worlds, World Editor, Automations, Focus Shield, Supabase sync, AI World Designer.

## Push to GitHub
git init && git add . && git commit -m "NEXORA: onboarding + home"
git branch -M main
git remote add origin https://github.com/<you>/nexora.git
git push -u origin main
