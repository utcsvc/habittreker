# Трекер привычек

Android-приложение на Kotlin + Jetpack Compose для отслеживания привычек, серий и прогресса.

## Возможности

- 4 вкладки: «Сегодня», «Привычки», «Статистика», «Настройки».
- Гибкое расписание: ежедневно, по дням недели, N раз в неделю.
- Напоминания с действиями «Выполнено» и «Отложить на 10 минут».
- Точные будильники и восстановление напоминаний после перезагрузки.
- Онбординг из 3 экранов и экран запроса разрешений.
- Статистика: неделя, месяц, серии, идеальные дни, тепловая карта за 180 дней.
- Три виджета Glance: прогресс дня 2×2, список привычек 4×2, неделя и серия 4×4.
- Экран настройки виджетов.
- Светлая, тёмная и системная тема, динамические цвета Material You (Android 12+).

## Стек

- Kotlin 1.9.24, Coroutines / Flow
- Jetpack Compose (BOM 2024.09.00), Material 3
- MVVM + Clean Architecture
- Hilt 2.51
- Room
- DataStore Preferences
- AlarmManager + BroadcastReceiver
- Glance 1.0.0

## Сборка

Требования: JDK 17, Android SDK 35, Gradle 8.10.2.

```bash
gradle :app:assembleDebug
```

Готовый APK: `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions

Workflow `.github/workflows/build.yml` запускается при push в `main`/`master` или вручную
(GitHub → Actions → **Build Debug APK** → **Run workflow**).
Готовый APK скачивается из артефакта `habit-tracker-debug-apk`.
