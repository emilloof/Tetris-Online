# Tetris Online 🧱

This repository contains **Tetris Online**, a Java-based implementation of the classic block-stacking game developed as part of the **TDDE35** course. The project focuses on object-oriented design and event-driven programming.

## 🛠️ Technologies & Tools
* **Language:** Java
* **Environment/IDE:** IntelliJ IDEA (`.idea`, `tdde35-tetris-teams.iml`) and Eclipse (`.classpath`, `.project`)
* **Concepts:** Object-Oriented Programming (OOP), Model-View-Controller (MVC) Architecture, Event Handling.

---

## 📂 Project Architecture

The codebase is modularized into distinct components to separate game logic, user input, and rendering:

* **Core Game Logic (`Game.class` & `Poly.class`):** 
  * Manages the main game loop, board state, and score tracking. 
  * The `Poly` class is responsible for representing and manipulating the individual Tetromino shapes (polyominoes).
* **Input Handling (`Controls.class`):** 
  * Maps user inputs to specific game events using encapsulated action classes.
  * Includes specific handlers like `MoveAction` (for shifting pieces left/right) and `RotateAction` (for spinning pieces).
  * Utilizes `SystemAction` for broader game state controls (e.g., pausing or restarting).
* **Rendering (`View.class`):** 
  * Handles the graphical user interface, drawing the game board, the active piece, and the UI overlays.
* **Audio (`tetris.wav`):** 
  * Integrates multimedia playback for background music or sound effects during gameplay.

---

## 🚀 Getting Started

### Prerequisites
* Java Development Kit (JDK) installed on your system.
* An IDE such as IntelliJ IDEA or Eclipse (project files are already included for both).

### Running the Game
1. Clone this repository to your local machine.
2. Open the project folder `tdde35 tetris` in your preferred Java IDE.
3. Compile and run the main application class (typically the class initializing the `Game` and `View`).

---
*Note: This repository is a showcase of academic coursework for TDDE35.*
