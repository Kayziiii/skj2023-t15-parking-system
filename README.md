# T15 — USIM Faculty Car Park Guard Post (Parking Entry & Exit System)

**Course:** SKJ2023 Data Structures (CLO3 Group Mini-Project)  
**Group:** Group 10  
**Lecturer:** Prof. Madya Dr. Farida Hazwani binti Mohd Ridzuan  
**Topic Code:** `T15` — Parking Entry and Exit (Faculty Car Park; Guard Post)  
**Language & JDK:** Java (Standard Library only, verified on **JDK 26.0.1**)  
**IDE Compatibility:** Works in VS Code, IntelliJ IDEA, NetBeans, or directly from terminal (`javac` / `java`). No Maven/Gradle or external dependencies required.

---

## Topic Twist, Constraint & Signature Feature
- **Twist:** Wrong entries at the gate can be undone multi-step via a custom **LIFO Stack** (`GateUndoStack`).
- **Constraint:** The faculty car park holds at most **`N = 10`** vehicles at a time. Vehicles arriving when full wait in a custom bounded **Circular FIFO Queue** (`WaitingGateQueue`, max 15).
- **Primary Lookup:** Parked vehicles are stored in a custom **Binary Search Tree** (`ParkedVehicleBST`) keyed by unique normalized plate number, supporting fast `insert`, `search`, all 3 `delete` cases (leaf, 1 child, 2 children), sorted in-order traversal, and overstay detection (`> 1 hour` = red row + `RM50` fine).
- **Signature Feature (*Gate Mistake Rollback & Auto-Admit Cascade*):** Clicking **Undo** on a mistaken entry pops it from `GateUndoStack`, deletes it from `ParkedVehicleBST`, dequeues the next waiting vehicle from `WaitingGateQueue`, and inserts that vehicle into the freed parking slot in `ParkedVehicleBST`.

---

## Quick Start (Compile & Run)

Open a terminal inside the project root folder:

### 1. Compile all Java classes
```bash
mkdir -p out
javac -encoding UTF-8 -d out src/*.java
```

*(Windows PowerShell alternative:)*
```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out src\*.java
```

### 2. Run the Java Swing GUI (Main Program)
```bash
java -cp out ParkingGuardGUI
```
*On launch, the GUI auto-loads the first 12 records from `data/faculty_parking_dataset.csv` (`10/10` parked including 3 red `RM50` overstay cars + `WXY1234` on top of the Undo Stack + `2` cars waiting with `ABC5678` at Queue Front).*

### 3. Run the Automated Self-Test Suite (10 Test Cases)
```bash
java -cp out SystemSelfTest
```

### 4. Run Part A Hand Trace Verifier (5 Records)
```bash
java -cp out HandTraceVerifier
```

### 5. Run Part B Performance Benchmark (`1,000` / `10,000` / `100,000` records)
```bash
java -cp out BenchmarkExperiment
```
*Outputs console tables and saves results to `data/benchmark_results.csv`.*

### 6. Optional GUI Smoke Test (Automated Check)
```bash
java -cp out ParkingGuardGUI --smoke-test
```

---

## Dataset Files (`data/`)
- `data/faculty_parking_dataset.csv` — **35 synthetic USIM Faculty Car Park records** (`plateNumber,driverName,phoneNumber,facultyBlock,entryTime`) created by Group 10 for realistic guard post testing.
- `data/hand_trace_5_records.csv` — **5 records** taken verbatim from the main dataset for the Part A manual paper trace (`JKL5510`, `BKM2041`, `WXY1234`, `ABC5678`, `DEF9012`).

---

## Code Ownership (Group 10 — Official Roster)

| Slot | Member | Module / Structure | Files Owned |
|---|---|---|---|
| **1** | Nur Insyirah binti Jalalluddin (`1250799`) | Stack (Twist T15) | `src/GateAction.java`, `src/GateUndoStack.java` |
| **2** | Muhammad Afif Izzul bin Aziz (`1252336`) | Circular Queue (Constraint T15) | `src/WaitingGateQueue.java` |
| **3** | Muhammad Nabil bin Mohd Asri (`1250550`) | BST & Vehicle Model | `src/VehicleRecord.java`, `src/ParkedVehicleBST.java` |
| **4** | Muhammad 'Azim bin Mohd Isham (`1250407`) | Signature Feature & Manager | `src/ParkingLotManager.java`, `src/SystemSelfTest.java` |
| **5** | Muhammad Farid Naufal bin Fadhlullah (`1250493`) | GUI, File I/O & Benchmark | `src/DatasetLoader.java`, `src/ParkingGuardGUI.java`, `src/HandTraceVerifier.java`, `src/BenchmarkExperiment.java` |
