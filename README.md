# 🕵️ MysteryMind – Detective Puzzle Game

\<p align="center">   \<strong>Think Like a Detective. Follow the Evidence. Reveal the Truth.\</strong> \</p>

\<p align="center">   A Java Swing-based interactive detective game built using Core Java and Object-Oriented Programming. \</p>

---

## 📌 About the Project

**MysteryMind** is an interactive detective puzzle game where players take the role of an investigator and solve fictional mystery cases.

Players explore crime scenes, discover hidden clues, investigate evidence, interrogate suspects, identify contradictions and connect evidence to uncover the truth.

The game combines logical reasoning, interactive gameplay and Java programming concepts to create an engaging detective experience.

## ✨ Features

### 🔎 Interactive Crime Scene Investigation

- Explore specially designed crime scenes.
- Investigate six clickable objects in each case.
- Discover hidden clues.
- Track investigation progress.
- Prevent duplicate clue counting.

### 🗣️ Suspect Interrogation

- Interrogate different suspects.
- Ask multiple questions.
- Unlock special questions using discovered clues.
- Identify misleading statements.
- Detect contradictions between statements and evidence.

### 🧩 Evidence Connection Board

- Connect two discovered clues.
- Unlock deductions through correct evidence combinations.
- Receive contextual hints for incorrect combinations.
- Discover additional story information.

### 🎯 Detective Scoring System

- Earn points based on case difficulty.
- Receive additional points for investigating clues.
- Get bonus points for completing investigations.
- View the final investigation result.

### 📚 Multiple Mystery Cases

The game includes four fictional mystery cases:

1. **The Vanishing Diamond of Rosewood Manor**
2. **Midnight Signal at Horizon Tech**
3. **The Poisoned Symphony**
4. **Shadows on the Express Train**

Each case has its own crime scene, suspects, evidence and deductions.

## 🛠️ Technologies Used

| Technology | Purpose                               |
| ---------- | ------------------------------------- |
| Java       | Core programming language             |
| Java Swing | Graphical user interface              |
| Java AWT   | Graphics and interface components     |
| Graphics2D | Custom crime scene rendering          |
| ArrayList  | Managing game objects and collections |
| OOP        | Application architecture              |
| JDK 27     | Java development environment          |

## 🏗️ Project Architecture

The application follows a modular architecture.

```text
MysteryMind/
│
├── src/
│   └── mysterymind/
│       │
│       ├── Main.java
│       ├── Theme.java
│       │
│       ├── data/
│       │   └── CaseRepository.java
│       │
│       ├── logic/
│       │   └── InvestigationEngine.java
│       │
│       ├── model/
│       │   ├── GameItem.java
│       │   ├── Case.java
│       │   ├── Evidence.java
│       │   ├── Suspect.java
│       │   ├── CrimeSceneObject.java
│       │   ├── Deduction.java
│       │   ├── InterrogationQuestion.java
│       │   └── Contradiction.java
│       │
│       └── ui/
│           ├── WelcomeScreen.java
│           ├── CaseSelection.java
│           ├── CrimeSceneCanvas.java
│           ├── CrimeSceneScreen.java
│           ├── EvidenceScreen.java
│           ├── SuspectScreen.java
│           ├── EvidenceBoardScreen.java
│           ├── AccusationScreen.java
│           ├── ResultScreen.java
│           └── BaseScreen.java
│
└── README.md
```

## 🧠 Object-Oriented Programming Concepts

MysteryMind demonstrates the following Java OOP concepts:

- **Encapsulation:** Protecting object data using access modifiers and methods.
- **Inheritance:** Reusing common properties through the abstract `GameItem` class.
- **Abstraction:** Defining common behaviour using abstract classes and methods.
- **Polymorphism:** Implementing `getFormattedSummary()` differently in subclasses.
- **Collections:** Using `ArrayList` to manage evidence, suspects, questions and deductions.

## 🎮 How to Play

1. Launch the application.
2. Select one of the available mystery cases.
3. Explore the crime scene and inspect objects.
4. Collect and investigate evidence.
5. Interrogate suspects and compare their statements.
6. Connect clues using the Evidence Connection Board.
7. Make your final accusation.
8. View your detective score and investigation result.

## ⚙️ Installation and Execution

### Prerequisites

- Java Development Kit (JDK 17 or above).
- Git.
- Windows, Linux or macOS.

### Clone the Repository

```bash
git clone https://github.com/karanyathiraj0124/MysteryMind.git
```

### Navigate to the Project

```bash
cd MysteryMind
```

### Compile the Java Files

**Windows PowerShell:**

```powershell
New-Item -ItemType Directory -Force out

$files = Get-ChildItem -Path "src" -Filter "*.java" -Recurse |
    ForEach-Object { $_.FullName }

javac -encoding UTF-8 -d out $files
```

### Run the Application

```powershell
java -cp out mysterymind.Main
```

## 🧪 Testing and Verification

The Phase 1 implementation was tested using an automated verification suite.

**Reported verification result: 88/88 checks passed.**

Testing covered:

- All four mystery cases.
- Crime scene object inspection.
- Hidden clue discovery.
- Prevention of duplicate clue counting.
- Investigation scoring and reset.
- Inheritance and polymorphism.
- Interrogation and question unlocking.
- Contradiction detection.
- Evidence connection in either order.
- Duplicate deduction prevention.
- Screen transitions.
- Crime scene graphics rendering.

The project compiled successfully with zero Java compilation errors during Phase 1 verification.

## 🚀 Future Enhancements

Potential future improvements include:

- More mystery cases and crime scenarios.
- Branching stories and multiple endings.
- Countdown challenge mode.
- Background music and sound effects.
- Detective ranks and achievements.
- Advanced animations and gameplay effects.

## 🎓 Academic Project

**Project Name:** MysteryMind – Detective Puzzle Game
**Domain:** Java Application Development
**Programming Language:** Java
**Application Type:** Desktop Application
**Development Approach:** Object-Oriented Programming

---

\<p align="center">   \<strong>🔍 Every clue matters. Every decision counts. Every mystery has an answer.\</strong> \</p>

\<p align="center">   Made with ☕ Java and a passion for solving mysteries. \</p>
