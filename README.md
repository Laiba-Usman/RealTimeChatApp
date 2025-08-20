# 💬 Chatify – Real-Time Firebase Chat App  
**"Stay connected, anytime, anywhere – powered by Firebase!"**

---

## 🚀 What is Chatify?

Chatify is a **real-time chat application** built with **Firebase Realtime Database** and **Firebase Cloud Messaging (FCM)** for seamless messaging and notifications.  
Developed with **Jetpack Compose** and **MVVM architecture**, Chatify delivers a clean, responsive, and secure chat experience similar to modern messaging apps.

---


## ✍️ Core Features

| 💡 Feature                 | 📝 Description                                                                 |
|-----------------------------|--------------------------------------------------------------------------------|
| 📜 Chat List Screen         | Displays all users or recent conversations from Firebase                       |
| 💬 Chat Detail Screen       | Real-time 1-to-1 messaging using Firebase Realtime Database                    |
| ⏰ Message Timestamps        | Clear timestamps for each message bubble                                       |
| 🔔 Push Notifications       | Firebase Cloud Messaging alerts users of new messages                          |
| 🟢 Online/Offline Status    | (Optional) Show if users are active                                            |
| 👤 Profile Integration      | (Optional) Add profile pictures & usernames                                    |
| ✅ Seen/Delivered           | (Optional) Indicators for better user experience                               |
| 🔒 Secure Chat              | (Optional) Basic encryption for safer communication                            |

---

## 🧱 Tech Stack Breakdown

| Layer              | Tools Used                                |
|--------------------|--------------------------------------------|
| 🎨 UI Design       | Jetpack Compose (or XML)                   |
| 🧠 Architecture    | MVVM + ViewModel + StateFlow               |
| 🔐 Auth System     | Firebase Authentication (optional)         |
| ☁️ Database        | Firebase Realtime Database                 |
| 🔔 Notifications   | Firebase Cloud Messaging (FCM)             |
| 🔄 Navigation      | Jetpack Navigation for Compose             |

---


## 📸 App Highlights

- 💬 **Live Chat** – Real-time sync with Firebase  
- 🔔 **Smart Notifications** – Instant FCM push updates  
- 🎨 **Modern UI** – Clean chat bubbles with Compose  
- 🚀 **Smooth Navigation** – From chat list → chat detail  
- 🌐 **Connection Handling** – Detect slow/fast internet (optional)  
- 📊 **Scalable** – Easily extend with more features  

---

## 📁 Project Structure

| 📂 File                  | 🧩 Responsibility                                 |
|---------------------------|--------------------------------------------------|
| `ChatListScreen.kt`       | UI + logic for recent chats                      |
| `ChatDetailScreen.kt`     | Real-time messaging screen                       |
| `Message.kt`              | Data class for messages                          |
| `ChatViewModel.kt`        | Handles chat logic with Firebase                 |
| `FirebaseRepository.kt`   | Reusable Firebase functions                      |
| `MainActivity.kt`         | App launch point                                 |
| `NavGraph.kt`             | Navigation setup between screens                 |
| `NotificationService.kt`  | Push notification handling with FCM              |

---

## 🌟 Why Try Chatify?

✨ Real-time, smooth, and responsive chat  
🧭 Seamless navigation with Compose  
📶 Reliable – powered by Firebase  
🔒 Secure – with optional chat encryption  
💼 Great learning project for Android dev portfolio  

---

🔗 Made with Kotlin, Jetpack Compose & Firebase magic by Laiba [https://github.com/Laiba-Usman]
