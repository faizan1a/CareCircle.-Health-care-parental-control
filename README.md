# 📱 CareCircle — On-Device Digital Wellbeing & Visual-Health Monitoring for Children

An Android dual-application system (**Child App** + **Parent App**) built in **Kotlin**. It combines on-device face analysis, screen-time analytics, and WebRTC live screen viewing to encourage healthy screen habits and reduce visual strain in children.

> **Final Year Project (BS Computer Science), COMSATS University Islamabad, Attock Campus — graded A.**
> Project idea and proposal by **Muhammad Faizan** (project initiator). Developed together with co-developer Haroon Shoaib. This repository is maintained by Muhammad Faizan for his portfolio and continued research.
> Haroon Shoaib's repository: `https://github.com/<HAROON_USERNAME>/CareCircle` *(replace with the real link)*

---

## 📌 Project Overview

Prolonged phone and tablet use can lead to digital eye strain and poor viewing habits. CareCircle goes beyond simple app-blocking by watching a few viewing-behaviour signals on the child's device and giving parents a supervision dashboard.

1. **Viewing-distance and blink monitoring (`FaceDistanceService.kt`)**
   Runs as a foreground service. The front camera (CameraX) feeds frames to **Google ML Kit Face Detection** (fast mode, face tracking and classification enabled).
   * **Too-close warning:** the face bounding-box width (in pixels) is used as a proxy for distance. A warning fires after 3 consecutive frames in the "too close" range. This is an *uncalibrated approximation*, not a measurement in centimetres.
   * **Blink reminder:** ML Kit's left/right *eye-open probability* is used (both below 0.4 counts as eyes closed). If no blink is seen for 15 seconds, the child sees a reminder (`BlinkEyeWarning`) and the parent gets an alert.
   * **Stability filters:** tiny or untracked faces, "ghost" detections, and faces turned away from the screen (head Euler angles) are ignored.
2. **Live screen supervision (`WebRTCStreamingService.kt`)**
   Peer-to-peer **WebRTC** with Firebase signaling (`FirebaseSignalingClient.kt`) and dynamic ICE servers, so a parent can view the child's screen (`LiveScreenFragment.kt`).
3. **Screen-time analytics and remote controls**
   App-usage tracking (`AppUsageMonitorService.kt`), uninstall detection (`UninstallDetectService.kt`), remote lock (`ManualLockService.kt`) and app restriction (`RestrictedAppActivity.kt`).
4. **Cloud sync and alerts**
   Firebase Authentication, Cloud Firestore and Firebase Cloud Messaging (FCM).

---

## ⚠️ Known Limitations

These were identified while building and testing the system and motivate follow-up research:

* **Continuous camera use:** the camera and face detector run continuously with no frame-rate or duty-cycle control, and energy use has not been measured.
* **Approximate distance:** bounding-box width is not converted to real distance and varies by device and camera.
* **Simple blink logic:** blinks are inferred from per-frame eye-open probability, not from a blink-event state machine or Eye Aspect Ratio (EAR), so counts can be inflated.
* **Lighting and occlusion:** detection quality can drop in low light or with glasses or masks.
* **Privacy and connectivity:** Firestore telemetry and WebRTC streaming need a network connection and raise privacy considerations.

## 🔬 Planned Research Direction

Ongoing work (by Muhammad Faizan) explores **fatigue-aware adaptive camera sampling** for energy-efficient, privacy-preserving, fully on-device visual-fatigue monitoring: baseline energy profiling of this app, EAR-based blink events, and a closed-loop controller that adjusts camera sampling. *(Planned work, not part of this repository's current code.)*

---

## 📂 Repository Structure

```text
CareCircle/
├── java/com/example/
│   ├── carecirclechildapp/    # Face/blink monitoring, usage monitoring, WebRTC sender
│   └── carecircleparentapp/   # Dashboard, live screen viewer, remote control
├── res/                       # XML layouts, drawables, themes
├── AndroidManifest.xml        # Permissions and service declarations
├── build.gradle.kts
└── README.md
```

## 🛠 Tech Stack

* **Language:** Kotlin, XML (Material Design)
* **Vision and camera:** Google ML Kit (Face Detection), Android CameraX
* **Streaming:** WebRTC, Retrofit (dynamic ICE server API)
* **Backend:** Firebase Authentication, Cloud Firestore, Firebase Cloud Messaging

## 🚀 Setup

> `google-services.json` and `local.properties` are intentionally excluded for security.

1. Clone the repository:
   ```bash
   git clone https://github.com/<YOUR_USERNAME>/CareCircle.git
   ```
2. Create a Firebase project and register two Android apps: `com.example.carecirclechildapp` and `com.example.carecircleparentapp`.
3. Enable **Authentication**, **Cloud Firestore** and **Cloud Messaging**.
4. Download each app's `google-services.json` into its `app/` folder.
5. Open each app in Android Studio, sync Gradle, and run on Android 10 (API 29) or newer.

---

## 👥 Authors & Supervision

* **Muhammad Faizan** — Project Initiator & Developer (idea, proposal, development), BS Computer Science, COMSATS University Islamabad, Attock Campus (2022–2026) · [GitHub](https://github.com/<YOUR_USERNAME>) · [LinkedIn](https://linkedin.com/in/<YOUR_PROFILE>)
* **Haroon Shoaib** — Co-developer, BS Computer Science, COMSATS University Islamabad, Attock Campus (2022–2026) · [GitHub](https://github.com/<HAROON_USERNAME>)
* **Supervisor:** Ms. Faiza Khan, Lecturer, Department of Computer Science, COMSATS University Islamabad, Attock Campus
