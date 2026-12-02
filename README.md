# 📝 ToDo – Smart Reminder App

**ToDo** is an Android application developed using **Kotlin** and **Jetpack Compose**, designed to help users manage their daily tasks through digital sticky notes.

The app allows users to quickly create, edit, and organize reminders by writing notes and assigning a specific date and time. When the scheduled time arrives, the application sends a notification to remind users of their pending tasks.

## ✨ Features

- **Create sticky notes:** Easily create personalized notes to keep track of tasks, appointments, and important information.
- **Manage reminders:** View, edit, and delete existing notes.
- **Schedule reminders:** Assign a specific date and time to each reminder.
- **Automatic notifications:** Receive Android notifications when a scheduled reminder is due.
- **Modern UI:** Clean and intuitive user interface built with Jetpack Compose.
- **Easy organization:** Keep daily tasks and reminders organized in one place.

## 🛠️ Technologies

| Technology | Description |
|---|---|
| Kotlin | Main programming language |
| Jetpack Compose | Modern toolkit for building native Android UI |
| Android SDK | Android development platform |
| Android Notifications | Reminder notification management |
| Material Design 3 | UI components and design system |

## 📱 How It Works

1. Open the ToDo application.
2. Create a new sticky note.
3. Enter the reminder text.
4. Select the desired date and time.
5. Save the reminder.
6. The app schedules a notification.
7. When the scheduled time arrives, a notification is sent to remind the user of the task.

## 🚀 Installation

To run the project locally:

1. Clone the repository:

   ```bash
   git clone https://github.com/USERNAME/REPOSITORY.git
   ```

2. Open the project in **Android Studio**.
3. Wait for Gradle synchronization to complete.
4. Connect an Android device or start an emulator.
5. Click **Run** to build and launch the application.

## 📂 Project Structure

The project follows the standard structure of an Android application developed with Kotlin:

```text
ToDo/
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── ...
│           ├── res/
│           │   └── ...
│           └── AndroidManifest.xml
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## 🔔 Notification System

ToDo uses the Android notification system to remind users of their scheduled tasks.

Each sticky note can be associated with a specific date and time, allowing the application to schedule individual notifications.

The notification system takes into account Android permissions and background execution restrictions to ensure reminders work as expected.

## 🎯 Project Goal

The main goal of **ToDo** is to provide a simple and effective tool for managing everyday activities.

By combining the simplicity of traditional sticky notes with the convenience of smartphone notifications, ToDo helps users stay organized, manage their time, and avoid forgetting important tasks or appointments.

## 🔮 Future Improvements

- Customizable sticky note colors.
- Recurring reminders.
- Reminder categories.
- Search and filter functionality.
- Android home screen widgets.
- Data backup and synchronization.

## 👨‍💻 Author

Developed by **USERNAME**.

---

⭐ If you like this project, consider giving the repository a star!
