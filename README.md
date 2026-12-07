# 🛡️ CareCircle
### On-Device Visual Wellbeing Monitoring and Parental Supervision for Children

<p align="center">
  <strong>An Android-Based Digital Wellbeing System Using Computer Vision, Real-Time Communication, and Intelligent Parental Controls</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" />
  <img src="https://img.shields.io/badge/Computer%20Vision-Google%20ML%20Kit-FF6F00?style=for-the-badge&logo=google&logoColor=white" />
  <img src="https://img.shields.io/badge/Communication-WebRTC-333333?style=for-the-badge&logo=webrtc&logoColor=white" />
  <img src="https://img.shields.io/badge/Backend-Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black" />
</p>

---

## 📄 1. Abstract

CareCircle is an Android-based digital wellbeing and parental supervision system developed to address concerns associated with prolonged screen exposure and unhealthy digital habits among children.

The system consists of two interconnected applications: a **Child Application** and a **Parent Application**. It integrates computer vision techniques for face and eye-state monitoring, application usage tracking, remote parental controls, and WebRTC-based live screen supervision.

The Child Application uses **Android CameraX** and **Google ML Kit Face Detection** to analyze facial information and estimate viewing proximity through face bounding-box measurements. It also uses eye-open probability to generate blink-related reminders.

The Parent Application provides supervision capabilities, including application restrictions, remote device locking, notifications, and live screen viewing.

Beyond its practical implementation, CareCircle provides a foundation for further research into energy-efficient, privacy-preserving, and adaptive computer vision systems for digital visual wellbeing.

---

## 🎯 2. Research Motivation & Problem Statement

The increasing use of smartphones and tablets among children has raised concerns about prolonged screen exposure, unhealthy viewing habits, and digital eye strain.

Conventional parental-control applications primarily focus on application blocking and screen-time restrictions. However, these approaches do not directly address visual-behaviour indicators such as viewing proximity and eye-blink patterns.

CareCircle explores an integrated approach that combines parental supervision with camera-based visual-behaviour monitoring.

> 💡 **Key Technical Challenge:** Continuous camera-based monitoring can consume additional battery power and may introduce privacy concerns. These challenges provide motivation for further research into adaptive and energy-efficient visual monitoring.

---

## 🏗️ 3. System Architecture

CareCircle follows a dual-application architecture connected via a real-time cloud and peer-to-peer communication layer:

### 👶 Child Application
Responsible for:
- 📷 Front-camera monitoring.
- 📏 Face detection and viewing-proximity estimation.
- 👁️ Eye-state analysis and blink-related reminders.
- 📊 Application usage monitoring.
- 📲 Live screen sharing.
- 🔒 Receiving remote parental commands.

### 👨‍👩‍👧 Parent Application
Responsible for:
- 📋 Parental supervision dashboard.
- 🖥️ Live screen viewing.
- 🔔 Monitoring alerts and notifications.
- 🔐 Remote device locking.
- 🚫 Restricting selected applications.

### ☁️ Cloud & Communication Layer
- **Firebase Authentication** for user authentication.
- **Cloud Firestore** for data synchronization.
- **Firebase Cloud Messaging (FCM)** for notifications.
- **WebRTC** for peer-to-peer screen communication.
- **Firebase Signaling** for WebRTC connection establishment.

---

## ✨ 4. Core Implemented Features

### 4.1 📏 Face Detection & Viewing-Proximity Estimation

- Uses **Android CameraX** to capture front-camera frames.
- Uses **Google ML Kit Face Detection** for facial detection and tracking.
- Estimates viewing proximity using the detected face bounding-box width.
- Generates a warning when the face remains within a defined close-viewing range for consecutive frames.
- Applies basic stability filtering to reduce unreliable detections.

> 📝 **Technical Note:** The current implementation uses face bounding-box width as a proximity indicator. It does not provide calibrated physical distance measurements in centimetres.

### 4.2 👁️ Eye-State Monitoring & Blink Reminders

- Uses ML Kit left-eye and right-eye open probabilities.
- Identifies eye-closed states using probability thresholds.
- Generates blink-related reminders when the configured monitoring condition is met.
- Sends relevant alerts to the parent application.

> 📝 **Technical Note:** The current implementation uses eye-state probability thresholds rather than a dedicated blink-event detection model such as Eye Aspect Ratio (EAR).

### 4.3 🖥️ Live Screen Supervision

- Implements peer-to-peer **WebRTC** communication.
- Uses Firebase signaling to establish communication between devices.
- Supports dynamic ICE server configuration.
- Enables parents to view the child's screen remotely.

### 4.4 ⏱️ Screen-Time Monitoring & Parental Controls

- Tracks application usage.
- Detects application uninstall attempts.
- Supports remote device locking.
- Allows parents to restrict selected applications.

### 4.5 🔄 Cloud Synchronization & Notifications

- Firebase Authentication.
- Cloud Firestore.
- Firebase Cloud Messaging (FCM).
- Synchronization of relevant monitoring information and parental alerts.

---

## 🛠️ 5. Technology Stack

| Category | Technologies |
| :--- | :--- |
| 💻 **Programming Language** | Kotlin |
| 🎨 **UI Development** | XML, Material Design |
| 📱 **Mobile Platform** | Android |
| 📷 **Camera Framework** | Android CameraX |
| 🧠 **Computer Vision** | Google ML Kit Face Detection |
| 👁️ **Eye-State Analysis** | ML Kit Classification |
| 🌐 **Real-Time Communication** | WebRTC |
| 🔌 **Networking** | Retrofit |
| 🔐 **Authentication** | Firebase Authentication |
| 🗄️ **Cloud Database** | Cloud Firestore |
| 🔔 **Notifications** | Firebase Cloud Messaging (FCM) |
| ⚙️ **Build System** | Gradle, Kotlin DSL |
| 🛠️ **IDE** | Android Studio |

---

## 📁 6. Repository Structure

```text
CareCircle/
├── java/
│   └── com/example/
│       ├── carecirclechildapp/     # 👶 Child monitoring & WebRTC sender
│       └── carecircleparentapp/    # 👨‍👩‍👧 Parent dashboard & remote controls
├── res/
├── AndroidManifest.xml
├── .gitignore
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
