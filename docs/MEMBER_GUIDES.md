# Group 10 Member Guides — Video Demo, Big-O Cheat Sheet & Reflection Prompts

*SKJ2023 Data Structures Group Mini-Project (CLO3) — Topic `T15`: Faculty Car Park Guard Post*

> **Video Presentation Rules (Rubric `IV1–IV3` — 5% Individual Mark):**
> - Total video length: **10 to 15 minutes** (MP4, **≥720p**, clear audio, unlisted YouTube or shared Google Drive link).
> - Each member presents **at least 2 minutes** (target **2:15 – 2:30** each → ~12 minutes total).
> - **Face MUST be visible on camera** while explaining, with a **Name + Matric Number caption** the first time you speak.
> - **Live screen recording** running the real Java program (`java -cp out ParkingGuardGUI`) — NOT slides only, NOT sped up, NO AI voices or avatars!
> - Every member must show **1 normal case + 1 edge case** on their own owned module.

---

## Slot 1 — Stack (Twist `T15`: Multi-Step Gate Undo)
- **Owner:** Nur Insyirah binti Jalalluddin (`1250799`) — *Syira*
- **Files Owned:** `src/GateAction.java`, `src/GateUndoStack.java`
- **What to Explain (`IV1`):**
  - *Job:* Stores every gate transaction (`ENTRY_PARKED`, `EXIT_OR_DELETE`, `EDIT`) in LIFO order so a guard can undo wrong entries step by step (`T15` twist).
  - *Inside:* Custom singly-linked list (`Node top`, `int size`). `push()` creates a new node pointing to old `top`. `pop()` moves `top = top.next`. `GateAction` stores **defensive deep copies** (`VehicleRecord.copy()`) so later edits never corrupt older undo history.
  - *Why Stack vs Alternative:* Stack matches real undo order (Last-In, First-Out) naturally in $O(1)$. An `ArrayList` with front insertion would require $O(n)$ shifting on every operation.
  - *Big-O:* `push`, `pop`, `peek`, `isEmpty`, `size` = **$O(1)$** time & space (`toList` = $O(k)$ for GUI display).
- **Live Video Demo (`IV2` — 2:15 min):**
  1. Show `Gate Undo Stack` bottom-center panel (`[TOP] ENTRY_PARKED(WXY1234)`).
  2. Click **Undo Last Action (Stack)** → show `WXY1234` popped from top of stack.
  3. **Edge case:** Click **Reset** (Yes), then click **Undo Last Action (Stack)** on an **empty stack** → show warning `"Nothing to undo: Gate Undo Stack is empty."` with zero crash!
- **Individual Reflection Prompt (Part E — write 150–200 words in your own words):**
  - Mention `GateAction.java` or `GateUndoStack.java` and `push()`/`pop()`/`copy()`.
  - Idea: Why you chose a linked-node stack instead of `ArrayList` (or why defensive copying in `GateAction` prevented a bug where editing a parked car corrupted its undo snapshot).

---

## Slot 2 — Circular Queue (Constraint `T15`: Waiting Bay FIFO)
- **Owner:** Muhammad Afif Izzul bin Aziz (`1252336`) — *Tan*
- **Files Owned:** `src/WaitingGateQueue.java`
- **What to Explain (`IV1`):**
  - *Job:* Holds vehicles outside the guard post barrier in fair FIFO order whenever the car park hits its **`N = 10` capacity limit** (`T15` constraint).
  - *Inside:* Custom fixed-size circular array (`VehicleRecord[] buffer`, `front`, `rear`, `size`, `capacity = 15`). Wrap-around uses modulo arithmetic: `rear = (rear + 1) % capacity` and `front = (front + 1) % capacity`. Also has `requeueFront()` ($O(1)$) using `(front - 1 + capacity) % capacity` to return an auto-admitted car back to the front during Undo Exit.
  - *Why Circular Queue vs Alternative:* `ArrayList.remove(0)` shifts every remaining car left in $O(n)$ time. Our benchmark on PC proved Circular Queue is **383.28× faster** at `N = 100,000` (`0.47 ms` vs `180.17 ms`)!
  - *Big-O:* `enqueue`, `dequeue`, `requeueFront`, `peek`, `isEmpty`, `isFull`, `size` = **$O(1)$** (`containsPlate` = $O(m)$).
- **Live Video Demo (`IV2` — 2:15 min):**
  1. Show `Waiting Gate Queue` bottom-left panel (`[FRONT] ABC5678`, `[REAR] DEF9012`) when park is `10/10`.
  2. Enter a new car (e.g. `WAA777`, `Ali`, `012-3456789`, `FST`) → show it joins the REAR (`#3`).
  3. **Edge case:** Click **Load Full (35)** → show summary dialog: `10 parked, 15 queued, 10 rejected (Full)` — `isFull()` protects the barrier cleanly!
- **Individual Reflection Prompt (Part E — write 150–200 words in your own words):**
  - Mention `WaitingGateQueue.java` and `enqueue()`/`dequeue()`/`requeueFront()`.
  - Idea: How modulo wrap-around avoided shifting elements (unlike `ArrayList.remove(0)`), or how `requeueFront()` preserved FIFO fairness when undoing an exit.

---

## Slot 3 — Custom BST & Vehicle Model (Fast Lookup & Sorting)
- **Owner:** Muhammad Farid Naufal bin Fadhlullah (`1250493`)
- **Files Owned:** `src/VehicleRecord.java`, `src/ParkedVehicleBST.java`
- **What to Explain (`IV1`):**
  - *Job:* Stores currently parked vehicles (max `N = 10`) keyed by unique normalized plate number (`VehicleRecord.normalizePlate()`). Powers fast lookup, sorted table display (`inOrderTraversal()`), and `> 1 hr` overstay scan (`findOverstays()`).
  - *Inside:* Custom node-based Binary Search Tree. `insert()` and `search()` are **iterative** (no `StackOverflowError` on 100k benchmarks!). `delete()` handles **all 3 cases**: Case 1 (leaf / 0 children), Case 2 (1 child promoted), Case 3 (2 children replaced by in-order successor = leftmost node of right subtree).
  - *Why BST vs Alternative:* Linear search in an `ArrayList` checks every car ($O(n)$). Our PC benchmark proved BST is **329.96× faster** at `N = 100,000` (`0.96 ms` vs `316.43 ms`, height `40`).
  - *Big-O:* `insert`, `search`, `delete` = **$O(\log n)$ avg / $O(n)$ worst**; `inOrderTraversal` & `findOverstays` = **$O(n)$**.
- **Live Video Demo (`IV2` — 2:15 min):**
  1. Point to the main table showing all 10 vehicles sorted alphabetically (`BKM2041` → `WXY1234`) from `inOrderTraversal()`.
  2. Click **Search Plate** → enter `VBT8812` → show found dialog with `OVERSTAY +15 min | Fine: RM50`.
  3. **Edge case:** Click **Search Plate** → enter `ZZZ999` → show `"not found"` message cleanly (and briefly mention `TC06` / `TC13` passed all 3 BST deletion cases across 500 nodes).
- **Individual Reflection Prompt (Part E — write 150–200 words in your own words):**
  - Mention `ParkedVehicleBST.java` (or `VehicleRecord.java`) and `delete()`/`search()`/`isValidPhone()`.
  - Idea: Making `insert()`/`search()` iterative for 100k benchmarks, or adding `isValidPhone()` after `TC12` caught invalid phone inputs.

---

## Slot 4 — Signature Feature & Core Manager
- **Owner:** Muhammad 'Azim bin Mohd Isham (`1250407`)
- **Files Owned:** `src/ParkingLotManager.java`, `src/SystemSelfTest.java`
- **What to Explain (`IV1`):**
  - *Job:* Coordinates all 3 data structures (`BST`, `Queue`, `Stack`), enforces `N = 10` capacity and the `> 1 hr = RM50` overstay rule, and runs our **Signature Feature: *Gate Mistake Rollback & Auto-Admit Cascade***.
  - *How the 3 Structures Work Together (`undoLastAction()`):*
    1. `GateUndoStack.pop()` gets mistaken `ENTRY_PARKED(WXY1234)` ($O(1)$).
    2. `ParkedVehicleBST.delete("WXY1234")` frees 1 slot ($9/10$, $O(\log n)$).
    3. `WaitingGateQueue.dequeue()` pulls `ABC5678` from the front ($O(1)$).
    4. `ParkedVehicleBST.insert("ABC5678")` admits it back to `10/10` ($O(\log n)$).
  - *Safety:* Atomic precondition checks before mutating BST/Queue guarantee invariants never break (verified by 14 automated tests including a **2,000-op randomized fuzzer** `TC14`).
- **Live Video Demo (`IV2` — 2:30 min):**
  1. Start from `Load Demo (12)`: `10/10` parked, `WXY1234` at Stack `[TOP]`, `ABC5678` at Queue `[FRONT]`.
  2. Click **Undo Last Action (Stack)** → explain the 4-step cascade live as `WXY1234` disappears and `ABC5678` jumps into the top row of the BST table!
  3. Click **+30 Min (Clock)** twice → show new rows turn **RED + RM50** live.
  4. **Edge case:** Try entering duplicate plate `VBT8812` or exiting a missing plate → show rejected warning without violating `N = 10`.
- **Individual Reflection Prompt (Part E — write 150–200 words in your own words):**
  - Mention `ParkingLotManager.java`, `undoLastAction()`, and `SystemSelfTest.java`.
  - Idea: Making `EXIT_OR_DELETE` undo atomic (checking preconditions before mutating BST/Queue and saving `admittedSnapshot`) so rollback never violates `N = 10` or loses original arrival time.

---

## Slot 5 — Swing GUI, File I/O & Benchmark Experiment
- **Owner:** Muhammad Nabil bin Mohd Asri (`1250550`)
- **Files Owned:** `src/ParkingGuardGUI.java`, `src/DatasetLoader.java`, `src/HandTraceVerifier.java`, `src/BenchmarkExperiment.java`
- **What to Explain (`IV1`):**
  - *Job:* Provides the guard-post Swing desktop interface (topic `T15` banner, live panels, red `RM50` rows, Edit/Delete confirmation dialogs), CSV/report File I/O, Part A hand-trace verifier, and Part B performance benchmark.
  - *Key Design Decisions:* Uses composition (`private final JFrame frame`) instead of `extends JFrame` for **0 compiler warnings** under `-Xlint:all -Werror`. Simulated Guard Clock (`+30 Min`) lets demos trigger overstay live.
  - *Dataset & Benchmark:* 35 synthetic USIM Faculty Car Park records (`data/faculty_parking_dataset.csv`). Benchmark on Windows 11 / JDK 26.0.1 with pre-loop JIT warmup proved **329.96× BST speedup** & **383.28× Circular Queue speedup** at `N = 100,000`.
- **Live Video Demo (`IV2` — 2:30 min):**
  1. Show the `T15` GUI window, select a parked car → click **Edit Selected** (show confirmation dialog & live update), then **Exit / Delete Selected** (confirm Yes/No & auto-admit next car).
  2. Click **Save Report** → show `data/parking_status_report.txt` saved cleanly.
  3. **Edge case:** Submit blank/invalid input (e.g., bad phone `"abc"`) → show rejected status bar & dialog cleanly without crashing.
  4. Briefly show the 2 benchmark charts (`docs/diagrams/05_*.png` and `06_*.png`) & summarize the lessons learnt.
- **Individual Reflection Prompt (Part E — write 150–200 words in your own words):**
  - Mention `ParkingGuardGUI.java` or `BenchmarkExperiment.java` (or `DatasetLoader.java`).
  - Idea: Fixing clipped table rows/banner after inspecting the rendered screenshot, adding pre-loop JIT warmup to fix the cold `N=1,000` Queue timing (`0.79× → 3.89×`), or classifying malformed CSV rows under `skippedInvalid`.

---

## Video Segment Sheet Template (Copy to Appendix H & Submit with Video Link)

**Video Link (YouTube Unlisted / Google Drive):** `[PASTE LINK HERE — check lecturer can view!]`

| Member Name | Matric No. | Start (`mm:ss`) | End (`mm:ss`) | Part Presented |
|---|---|---:|---:|---|
| Nur Insyirah binti Jalalluddin | `1250799` | `00:00` | `02:20` | Problem intro, Topic `T15` & Stack (`GateUndoStack`) |
| Muhammad Afif Izzul bin Aziz | `1252336` | `02:20` | `04:40` | Circular Queue (`WaitingGateQueue`) & `N=10` full demo |
| Muhammad Farid Naufal bin Fadhlullah | `1250493` | `04:40` | `07:00` | Custom BST (`ParkedVehicleBST`) & search/overstay demo |
| Muhammad 'Azim bin Mohd Isham | `1250407` | `07:00` | `09:30` | Signature Feature Cascade (`ParkingLotManager`) & `+30 Min` |
| Muhammad Nabil bin Mohd Asri | `1250550` | `09:30` | `12:15` | Swing GUI, File I/O, Benchmark results & lessons learnt |
