```markdown
# Smooth-2048-Engine

[![Java 17](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
[![Gradle](https://img.shields.io/badge/Gradle-Build-blue.svg)](https://gradle.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

## 📖 Project Overview
**Smooth-2048-Engine** is a high-performance implementation of the classic 2048 logic, refactored into a modern, decoupled Java architecture. Unlike standard implementations, this project focuses on **algorithmic efficiency** and **clean code principles**, utilizing a dedicated rendering engine and a separate core logic controller.

## 🛠️ Technical Highlights
- **Decoupled Architecture**: Separated the GUI (Processing-based) from the core grid logic, allowing the engine to be ported to different frontends (Web/Android) with zero logic changes.
- **Optimized Grid Manipulation**: Implemented grid transformations using efficient 1D-array mapping and bit-masking concepts to minimize memory allocation during tile merges.
- **Event-Driven Input System**: Engineered a non-blocking input handler to ensure "smooth" tile animations and responsive UI even during high-frequency key presses.
- **Automated Build Pipeline**: Fully integrated with **Gradle**, supporting standardized dependency management, automated testing, and JAR packaging.

## 🚀 Quick Start
### Prerequisites
- **JDK 17**
- **Gradle**

### Run the Game
```bash
git clone [https://github.com/Bomai-101/Smooth-2048-Engine.git](https://github.com/Bomai-101/Smooth-2048-Engine.git)
cd Smooth-2048-Engine
./gradlew run

.
├── app/src/main/java/TwentyFortyEight
│   ├── App.java        # UI Rendering & Main Loop
│   └── Cell.java       # Core Grid Logic & Merge Algorithms
├── build.gradle        # Project Configuration
└── README.md