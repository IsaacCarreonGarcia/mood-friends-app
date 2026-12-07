# Moodly

Moodly is a mood-tracker app for Android. The user saves how they feel each day, adds a note and a reason, and then sees their history, charts and insights. It also has a circle of friends and family, so you can see how your people feel.

Built with Kotlin and Jetpack Compose only, as part of the Mobile Development module at Griffith College Cork.

Features
- Save your mood: choose one of 5 moods, write an optional note, and pick a reason (Sleep, Work, Family, Friends, Exercise, Study).
- History: Week, Month and Year views with a bar chart coloured by mood.
- Insights card: current streak, most common mood and happiest day of the week.
- Mood calendar: the last 5 weeks, one coloured square per day.
- My Circle: friends and family with a coloured mood avatar, change mood, call (phone dialer) and remove.
- Share my mood: sends a text with any app (WhatsApp, Messages, email...).
- Automatic dark mode: uses the phone's light sensor.
- Haptic feedback and animations when you choose a mood.


Project structure
```
app/src/main/java/com/example/moodly/
├── MainActivity.kt      Home screen: choose mood, note, reason, save, share
├── HistoryActivity.kt   History: chart, insights card, calendar, delete
├── Circleactivity.kt    Circle of friends and family
├── Data.kt              Data classes, save/load, insights functions
├── Components.kt        MoodAvatar, InsightsCard, MoodCalendar
└── MoodlyTheme.kt       Purple theme and light-sensor dark mode
```

How to run
1. Open the project in Android Studio.
2. Create or choose an emulator (for example, Pixel 5 with API 34).
3. Press **Run**.

Test the light sensor
In the emulator, click the three dots (**Extended controls**) > **Virtual sensors** > **Additional sensors** > **Light**. Move the slider down (for example, 5 lux) and the app turns dark. Move it up (for example, 500 lux) and it turns light.

Technologies
- Kotlin
- Jetpack Compose (Material 3)
- Android SDK: Intents (explicit and implicit), SharedPreferences, SensorManager

No other libraries are used.

Future work
- Server (Firebase or Ktor) so friends' moods update in real time
- Chat or SMS between people in the circle
- Profile photo from the phone gallery
- 24-hour story
- Map of the circle
- Daily reminder notification

Author
Isaac Emanuel Carreon Garcia, Griffith College Cork
