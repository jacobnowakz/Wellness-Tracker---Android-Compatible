# Wellness Tracker (Android)

A native Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Room (SQLite)** for tracking personal health metrics, productivity sessions, progress photos, and personalized weekly insights.

## Implemented Features

### Authentication & Onboarding
- **Local Multi-User Accounts**: Salted SHA-256 authentication persisted in Room with DataStore session persistence.
- **3-Step Registration Wizard**: Account creation followed by guided goal setup (steps, sleep schedule, screen time limit, daily calories, exercise targets) and a review summary.

### Health Dashboard
- **8 Trackers**:
  - **Sleep**: Bedtime & wake time pickers, auto-calculated hours slept, 0–10 Sleep Consistency score, and a 28-day color-coded Sleep Consistency heatmap (both on time, bedtime only, wake time only, or missed).
  - **Stress**: 1–10 daily stress rating scale with interactive trend chart and heatmap.
  - **Screen Time**: Total daily minutes plus optional per-app breakdown entries.
  - **Steps**: Daily step count with goal progress indicator.
  - **Calories**: Daily calorie intake with goal progress indicator.
  - **Exercise**: Separate tracking for Weight Training, Cardio, and Outdoor Activity minutes.
  - **Hydration**: 1–10 daily hydration scale.
  - **Weight & Body Fat %**: Switchable between Total Weight (lbs) and Body Fat (%), with start/target/weekly rate goals, zero-permission Android Photo Picker progress photos, and Saturday morning weekly check-in reminders.
- **Interactive Charts & Heatmaps**: Toggle between 14-day interactive charts and 28-day per-category heatmaps; tap any chart point or calendar cell to open and edit/delete that day's log.

### Productivity Tracking
- **Live Timers**: Start, stop, and discard ticking timers for **Work**, **Studying**, **Chores**, or custom categories (persisted across app restarts).
- **Manual Logging & Editing**: Log manual minutes or adjust/delete entries for any day.
- **Visualizations & Stats**: Category-filterable 14-day bar chart with clickable bars, 28-day intensity heatmap calendar, and productivity insights (7-day average, workday average, most/least productive day, and most productive time of day).

### Insights & Trends
- **30-Day Trend Explorer**: Select any health metric from the dropdown and tap chart points to jump straight to that day's log.
- **Weekly & Threshold Insights**: Week-over-week calorie/exercise comparisons, <6h sleep alerts, high stress + screen time correlation insights, and weekly weight/body-fat rate & ETA to target.

### Customization
- **6 Themes**: Light themes (**Sage**, **Amber**, **Ocean**) and dark themes (**Charcoal**, **Midnight**, **Ember**) with adaptive bottom `NavigationBar` on phones and `NavigationRail` on tablets.