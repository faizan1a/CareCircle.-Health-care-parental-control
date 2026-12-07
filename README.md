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

## 🎬 Project Demonstration

Watch the video demonstration of **CareCircle** showcasing the dual-device Parent and Child interface, remote controls, and implemented functionalities:

- 🔒 Remote lock and unlock of the child device from the parent app
- 🚫 App restrictions and blocking (such as Zapya and Facebook)
- 👁️ Blink reminders ("Remember To Blink") and usage/alerts tracking
- 🖥️ Real-time screen viewing and supervision flow

[![Watch CareCircle Project Demo on YouTube](https://img.shields.io/badge/YouTube-Watch%20Project%20Demo-FF0000?style=for-the-badge&logo=youtube&logoColor=white)](https://youtube.com/shorts/d5TSO31RU8M)

> 🔗 **Direct Link:** [CareCircle Project Demo on YouTube Shorts](https://youtube.com/shorts/d5TSO31RU8M)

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
```

- **Child Application:** Camera-based monitoring, application usage tracking, and screen-sharing functionality.
- **Parent Application:** Supervision dashboard, remote controls, notifications, and live screen viewing.

---

## 🚀 7. Setup & Installation

### 📋 Prerequisites

- Android Studio
- Android SDK
- Compatible JDK and Gradle configuration
- Android 10 (API 29) or newer recommended
- A Firebase project

### 1️⃣ Step 1: Clone the Repository

```bash
git clone https://github.com/faizan1a/CareCircle.-Health-care-parental-control.git
```

### 2️⃣ Step 2: Firebase Configuration

> ⚠️ **Security Note:** Firebase configuration files are excluded from this public repository for security.

1. Create a Firebase project.
2. Register the two Android applications using their actual package names.
3. Enable **Firebase Authentication**.
4. Configure **Cloud Firestore**.
5. Enable **Firebase Cloud Messaging**.
6. Add the required `google-services.json` files to the appropriate Android application modules.

### 3️⃣ Step 3: Build & Run

1. Open the project in Android Studio.
2. Allow Gradle synchronization to complete.
3. Verify Firebase configuration.
4. Connect compatible Android devices.
5. Build and run the applications.

---

## ⚠️ 8. Known Technical Limitations

The development and testing process identified several limitations that provide opportunities for further investigation:

1. **🔋 Continuous Camera Operation:** The current monitoring implementation uses continuous camera processing without adaptive frame-rate or duty-cycle control. Its energy consumption has not yet been systematically measured.
2. **📏 Approximate Viewing-Proximity Estimation:** Face bounding-box width is used as a proxy for viewing proximity. The current implementation does not provide calibrated real-world distance measurements and may vary across devices and camera configurations.
3. **👁️ Basic Blink Detection:** Eye-state probabilities are used for blink-related reminders. A dedicated blink-event detection approach, such as EAR-based temporal analysis, has not yet been implemented.
4. **💡 Environmental Sensitivity:** Face and eye detection performance may be affected by poor lighting, facial occlusion, glasses, and camera positioning.
5. **🔒 Privacy & Connectivity:** Cloud synchronization and remote screen supervision require network connectivity. Continuous camera access and screen sharing also require careful consideration of user consent, data protection, and privacy.

---

## 🔬 9. Proposed Future Research Direction

### Fatigue-Aware Adaptive Camera Sampling for Energy-Efficient and Privacy-Preserving Visual Monitoring

Building upon the CareCircle project, a proposed research direction is to investigate adaptive camera sampling techniques for visual-fatigue monitoring on resource-constrained mobile devices.

The current implementation highlights a trade-off between continuous visual monitoring, computational overhead, battery consumption, and privacy. The proposed research will investigate the following areas:

- **⚡ 1. Baseline Energy Profiling:** Measure camera and processing energy consumption under different monitoring conditions to establish a baseline.
- **👁️ 2. Improved Blink-Event Detection:** Investigate Eye Aspect Ratio (EAR) and temporal eye-state analysis to improve blink-event identification compared with simple frame-level probability thresholds.
- **🎛️ 3. Adaptive Camera Sampling:** Explore an adaptive sampling mechanism that adjusts camera processing frequency according to detected visual-behaviour patterns rather than continuously processing every frame.
- **🛡️ 4. On-Device Processing & Privacy:** Investigate lightweight computer vision techniques that can operate locally, minimizing unnecessary data transmission and improving privacy.
- **📊 5. Performance Evaluation:** Evaluate the proposed approach using measurable indicators, including:
  - Blink-event detection performance
  - Camera processing frequency
  - CPU and memory utilization
  - Battery and energy consumption
  - Monitoring responsiveness
  - Privacy and data-minimization considerations

> ℹ️ *Note:The above research directions represent potential extensions of the current CareCircle system and are intended to guide future investigation and development.*

---

## 🎓 10. Academic Background

- **Project Type:** Final Year Project (FYP)  
- **Degree:** Bachelor of Science in Computer Science  
- **Institution:** COMSATS University Islamabad, Attock Campus  
- **Academic Period:** 2022–2026  
- **Final Project Grade:** A

### 👥 Authors & Contributions

**👨‍💻 Muhammad Faizan — Project Initiator & Developer**
- Original project idea and proposal.
- Project initiation and system concept.
- Development and implementation.
- Continued research direction and project documentation.
- 🔗 GitHub: [@faizan1a](https://github.com/faizan1a)

**👨‍💻 Haroon Shoaib — Co-Developer**
- Collaborative system development.
- Implementation and development contributions.

**👩‍🏫 Project Supervisor**
- **Ms. Faiza Khan** — Lecturer, Department of Computer Science, COMSATS University Islamabad, Attock Campus.

---

## 💡 11. Research Interests

This project has strengthened my interest in:

- 🤖 Artificial Intelligence and Computer Vision
- 📱 Edge AI and On-Device Machine Learning
- 🔋 Energy-Efficient Computing
- 🤝 Human-Computer Interaction (HCI)
- 👁️ Digital Visual Wellbeing
- 🔐 Privacy-Preserving Intelligent Systems

---

## 📜 12. License & Academic Use

This repository is shared for academic, educational, and research reference purposes. No formal open-source license has been specified.
