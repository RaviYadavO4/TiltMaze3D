# 🎮 TiltMaze3D — Hardware-Driven Neon Physics Puzzle

![Kotlin](https://shields.io)
![Jetpack Compose](https://shields.io)
![JBox2D](https://shields.io)
![Android](https://shields.io)

**TiltMaze3D** is a modern native Android neon arcade labyrinth game built with **Kotlin** and **Jetpack Compose**. Players physically tilt their device to roll a 3D-shaded neon sphere through cyber grids, dodging timed lasers and gravitational black holes—powered by real-time hardware sensor fusion, JBox2D rigid-body physics, dynamic haptic feedback, and a built-in JSON Custom Level Builder.

---

## ✨ Key Features & Engineering Highlights

* **📡 Hardware Sensor Fusion & Low-Pass Filtering (`SensorManager`):**
    * Utilizes Android's `TYPE_GRAVITY` hardware-fused sensor (combining Accelerometer + Gyroscope) with `TYPE_ACCELEROMETER` fallback at `SENSOR_DELAY_GAME` (~20ms latency).
    * Implements a custom **Low-Pass Filter** (`α = 0.18f`) to eliminate raw sensor jitter for buttery-smooth ball control.
* **⚙️ Real-Time Rigid-Body Physics (`JBox2D`):**
    * Maps device tilt vectors directly into 2D world gravity (`m/s²`) with realistic rolling friction (`linearDamping`), wall restitution (bounce), and `ContactListener` impulse detection.
* **📳 Velocity-Based Dynamic Haptics (`VibrationEffect`):**
    * Translates physical collision impulses into scaled vibration amplitudes and durations—light taps produce subtle ticks, while high-speed wall slams trigger heavy impacts.
* **⚡ Interactive Hazards & 2.5D Neon Canvas:**
    * Custom Jetpack Compose `Canvas` 60 FPS game loop rendering radial-gradient 3D spheres, drop shadows, glowing cyan walls, blinking timed lasers, and gravitational black holes.
* **🛠️ Custom Level Builder & JSON Serialization (`kotlinx.serialization`):**
    * Tap-to-place grid editor allowing players to design custom mazes (Horizontal/Vertical Walls, Traps, Spawn, Goal), play them immediately, or export/import shareable JSON schemas.

---

## 🏗️ System Architecture

```text
┌───────────────────────────┐      ┌──────────────────────────┐
│   Android SensorManager   │      │   Custom Level Builder   │
│ (Gravity / Accelerometer) │      │ (Compose Grid + JSON IO) │
└─────────────┬─────────────┘      └─────────────┬────────────┘
              │ Raw X, Y                         │ MazeLevel Data
              ▼                                  ▼
┌───────────────────────────┐      ┌──────────────────────────┐
│      Low-Pass Filter      │─────►│   MazePhysicsWorld       │
│  (Jitter Smoothing Flow)  │      │ (JBox2D Rigid Bodies &   │
└───────────────────────────┘      │   Contact Impulse Calc)  │
                                   └──────┬─────────────┬─────┘
                                          │             │
                      Ball Pos & State ◄──┘             └──► Collision Impulse
                              │                                     │
                              ▼                                     ▼
                ┌──────────────────────────┐          ┌──────────────────────────┐
                │   2.5D Neon Canvas UI    │          │      HapticManager       │
                │  (60 FPS Compose Loop)   │          │   (Dynamic Vibration)    │
                └──────────────────────────┘          └──────────────────────────┘
```

---

## 📂 Project Structure

```text
com.dev.tiltmaze3d/
├── hardware/
│   ├── TiltSensorManager.kt   # Hardware sensor listener + Low-Pass Filter StateFlow
│   └── HapticManager.kt       # Amplitude-scaled VibrationEffect controller
├── physics/
│   └── MazePhysicsWorld.kt    # JBox2D world, ContactListener, Black Hole pull & Laser math
├── model/
│   ├── LevelModels.kt         # @Serializable data models (MazeLevel, WallData, TrapData)
│   ├── DefaultLevels.kt       # Built-in campaign maze configuration
│   └── LevelSerializer.kt     # JSON encode/decode utility for custom sharing
├── ui/
│   ├── game/
│   │   └── MazeGameScreen.kt  # 60 FPS Compose Canvas renderer & game loop
│   └── builder/
│       └── LevelBuilderScreen.kt # Interactive level editor + Android Share Sheet
└── MainActivity.kt            # Lifecycle-aware sensor management & screen navigation
```

---

## 🚀 Getting Started

### Prerequisites
* **Android Studio** Hedgehog (2023.1.1) or newer
* **Physical Android Device** running Android 8.0 (API 26) or higher *(required to test physical tilt sensors and haptic motor)*

### Installation
1. Clone the repository:
   ```bash
   git clone https://github.com
   ```
2. Open the project in **Android Studio** and let Gradle sync dependencies (`JBox2D` and `kotlinx-serialization-json`).
3. Enable **USB Debugging** on your Android phone, connect via USB, and click **Run (`Shift + F10`)**.

---

## 📄 Sample Custom Level JSON

Players can share and import levels using this compact JSON schema:

```json
{
  "name": "Cyber Grid 01",
  "spawn": { "x": 1.5, "y": 1.5 },
  "goal": { "x": 8.5, "y": 16.5 },
  "walls": [
    { "x": 3.5, "y": 3.5, "width": 7.0, "height": 0.4 },
    { "x": 6.5, "y": 7.0, "width": 7.0, "height": 0.4 }
  ],
  "traps": [
    { "type": "black_hole", "x": 8.2, "y": 2.0, "radius": 0.55 },
    { "type": "laser", "x": 7.0, "y": 3.5, "x2": 10.0, "y2": 3.5 }
  ]
}
```

---

## 👨‍💻 Author
**Ravi Yadav** — [@RaviYadavO4](https://github.com)
