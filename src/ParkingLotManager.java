/*
 * SKJ2023 Data Structures Group Mini-Project (CLO3)
 * Topic T15: Faculty Car Park Guard Post (Parking Entry & Exit System)
 * Group 10 - Author (Slot 4 - Core Manager & Signature Feature):
 * Muhammad 'Azim bin Mohd Isham (1250407)
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Coordinates ParkedVehicleBST, WaitingGateQueue, and GateUndoStack for the
 * T15 Faculty Car Park Guard Post. Implements the Signature Feature:
 * "Gate Mistake Rollback & Auto-Admit Cascade" (all 3 structures working together).
 */
public class ParkingLotManager {

    public static final int DEFAULT_MAX_PARKED = 10;
    public static final int DEFAULT_WAITING_CAPACITY = 15;
    public static final int DEFAULT_START_MINUTE = 10 * 60 + 30; // 10:30

    /** Value object returned by every operation so GUI and tests share one clean interface. */
    public static class ActionResult {
        public final boolean success;
        public final String message;
        public final VehicleRecord record;

        public ActionResult(boolean success, String message, VehicleRecord record) {
            this.success = success;
            this.message = message;
            this.record = record;
        }

        public ActionResult(boolean success, String message) {
            this(success, message, null);
        }
    }

    private final ParkedVehicleBST parkedTree;
    private final WaitingGateQueue waitingQueue;
    private final GateUndoStack undoStack;
    private final int maxParkedCapacity;
    private int currentMinute;
    private final List<String> activityLog;

    public ParkingLotManager() {
        this(DEFAULT_MAX_PARKED, DEFAULT_WAITING_CAPACITY, DEFAULT_START_MINUTE);
    }

    public ParkingLotManager(int maxParkedCapacity, int waitingCapacity, int startMinute) {
        if (maxParkedCapacity <= 0) {
            throw new IllegalArgumentException("Max parked capacity must be positive.");
        }
        this.maxParkedCapacity = maxParkedCapacity;
        this.parkedTree = new ParkedVehicleBST();
        this.waitingQueue = new WaitingGateQueue(waitingCapacity);
        this.undoStack = new GateUndoStack();
        this.currentMinute = startMinute;
        this.activityLog = new ArrayList<>();
        log("System initialized (Topic T15 | Max slots N=" + maxParkedCapacity
                + " | Waiting bay=" + waitingCapacity + " | Clock=" + VehicleRecord.formatTime(currentMinute) + ").");
    }

    /**
     * Registers a vehicle entering the guard post.
     * Routes to ParkedVehicleBST if space is available, otherwise enqueues into WaitingGateQueue.
     */
    public ActionResult enterVehicle(String plate, String name, String phone,
                                     String block, Integer explicitEntryMinute) {
        String normalized = VehicleRecord.normalizePlate(plate);
        if (!VehicleRecord.isValidPlate(normalized)) {
            return fail("Invalid plate number '" + plate + "'. Use 2-12 alphanumeric characters.");
        }
        if (isBlank(name) || isBlank(block)) {
            return fail("Driver name and faculty block / purpose are required.");
        }
        if (!VehicleRecord.isValidPhone(phone)) {
            return fail("Invalid phone number '" + phone + "'. Use 7-18 chars with at least 7 digits.");
        }
        if (parkedTree.search(normalized) != null) {
            return fail("Duplicate plate rejected: " + normalized + " is already parked.");
        }
        if (waitingQueue.containsPlate(normalized)) {
            return fail("Duplicate plate rejected: " + normalized + " is already waiting in the queue.");
        }

        int entryTime = (explicitEntryMinute != null) ? explicitEntryMinute : currentMinute;
        VehicleRecord record;
        try {
            record = new VehicleRecord(normalized, name, phone, block, entryTime);
        } catch (IllegalArgumentException ex) {
            return fail(ex.getMessage());
        }

        // Enforce T15 capacity constraint: at most N vehicles parked
        if (parkedTree.size() < maxParkedCapacity) {
            parkedTree.insert(record);
            GateAction action = new GateAction(
                    GateAction.Type.ENTRY_PARKED, record, null, null, currentMinute,
                    "Entered car park (" + parkedTree.size() + "/" + maxParkedCapacity + ")"
            );
            undoStack.push(action);
            String msg = "PARKED " + normalized + " (" + parkedTree.size() + "/" + maxParkedCapacity
                    + ") -> inserted into BST & pushed onto Undo Stack.";
            log(msg);
            return new ActionResult(true, msg, record.copy());
        }

        // Car park full -> place outside in FIFO WaitingGateQueue
        if (!waitingQueue.isFull()) {
            waitingQueue.enqueue(record);
            String msg = "FULL (" + maxParkedCapacity + "/" + maxParkedCapacity + ") -> "
                    + normalized + " added to Waiting Queue (position #" + waitingQueue.size() + ").";
            log(msg);
            return new ActionResult(true, msg, record.copy());
        }

        String msg = "Car park (" + maxParkedCapacity + "/" + maxParkedCapacity
                + ") and Waiting Bay (" + waitingQueue.size() + "/" + waitingQueue.getCapacity()
                + ") are both FULL. " + normalized + " turned away.";
        log("REJECTED " + normalized + " — lot and waiting queue both FULL.");
        return fail(msg);
    }

    /**
     * Records a vehicle exiting or being deleted from the car park.
     * Calculates any overstay fine (>60 min = RM50) and auto-admits the next queued vehicle.
     */
    public ActionResult exitOrDeleteVehicle(String plate) {
        String normalized = VehicleRecord.normalizePlate(plate);
        if (normalized.isEmpty()) {
            return fail("Please enter or select a plate number to exit/delete.");
        }

        VehicleRecord removed = parkedTree.delete(normalized);
        if (removed == null) {
            return fail("Vehicle not found in car park: " + normalized);
        }

        int fine = removed.getFineRM(currentMinute);
        String fineNote = (fine > 0) ? " [OVERSTAY FINE: RM" + fine + "]" : " [Fine: RM0]";

        VehicleRecord admittedSnapshot = null;
        String admitNote = "";
        if (!waitingQueue.isEmpty() && parkedTree.size() < maxParkedCapacity) {
            VehicleRecord admitted = waitingQueue.dequeue();
            admittedSnapshot = admitted.copy(); // Preserve original queued arrival time for rollback
            admitted.setEntryMinute(currentMinute);
            parkedTree.insert(admitted);
            admitNote = " | Auto-admitted " + admitted.getPlateNumber() + " from Queue.";
        }

        GateAction action = new GateAction(
                GateAction.Type.EXIT_OR_DELETE, removed, null, admittedSnapshot, currentMinute,
                "Exited/deleted " + normalized + fineNote + admitNote
        );
        undoStack.push(action);

        String msg = "EXITED " + normalized + fineNote
                + " (" + parkedTree.size() + "/" + maxParkedCapacity + ")" + admitNote;
        log(msg);
        return new ActionResult(true, msg, removed.copy());
    }

    /**
     * Updates an existing parked vehicle's details and records the previous snapshot on the Undo Stack.
     */
    public ActionResult editVehicle(String plate, String newName, String newPhone, String newBlock) {
        String normalized = VehicleRecord.normalizePlate(plate);
        if (isBlank(newName) || isBlank(newBlock)) {
            return fail("Driver name and faculty block / purpose cannot be blank.");
        }
        if (!VehicleRecord.isValidPhone(newPhone)) {
            return fail("Invalid phone number '" + newPhone + "'. Use 7-18 chars with at least 7 digits.");
        }

        VehicleRecord existing = parkedTree.search(normalized);
        if (existing == null) {
            return fail("Cannot edit: " + normalized + " is not currently parked.");
        }

        VehicleRecord previousSnapshot = existing.copy();
        existing.setDriverName(newName);
        existing.setPhoneNumber(newPhone);
        existing.setFacultyBlock(newBlock);

        GateAction action = new GateAction(
                GateAction.Type.EDIT, existing.copy(), previousSnapshot, null, currentMinute,
                "Edited details for " + normalized
        );
        undoStack.push(action);

        String msg = "UPDATED " + normalized + " (previous details saved on Undo Stack).";
        log(msg);
        return new ActionResult(true, msg, existing.copy());
    }

    /**
     * Looks up a vehicle in O(log n) avg using ParkedVehicleBST, and checks WaitingGateQueue if absent.
     */
    public ActionResult searchVehicle(String plate) {
        String normalized = VehicleRecord.normalizePlate(plate);
        if (normalized.isEmpty()) {
            return fail("Please enter a plate number to search.");
        }

        VehicleRecord found = parkedTree.search(normalized);
        if (found != null) {
            int fine = found.getFineRM(currentMinute);
            String msg = "FOUND (PARKED): " + found.getPlateNumber() + " | " + found.getDriverName()
                    + " | " + found.getPhoneNumber() + " | " + found.getFacultyBlock()
                    + " | In: " + found.getEntryTimeFormatted() + " | " + found.getStatusText(currentMinute)
                    + " | Fine: RM" + fine;
            log("SEARCH " + normalized + " -> FOUND in BST.");
            return new ActionResult(true, msg, found.copy());
        }

        if (waitingQueue.containsPlate(normalized)) {
            String msg = "FOUND (WAITING QUEUE): " + normalized + " is waiting outside the gate.";
            log("SEARCH " + normalized + " -> found in Waiting Queue.");
            return new ActionResult(true, msg, null);
        }

        log("SEARCH " + normalized + " -> NOT FOUND.");
        return fail("Vehicle " + normalized + " not found in car park or waiting queue.");
    }

    /**
     * SIGNATURE FEATURE (Part C): "Gate Mistake Rollback & Auto-Admit Cascade"
     * Coordinates all 3 data structures in a single atomic guard action:
     *   (1) GateUndoStack.pop() retrieves the last mistaken gate action.
     *   (2) ParkedVehicleBST.delete() removes the erroneous entry (or restores exit/edit).
     *   (3) WaitingGateQueue.dequeue() automatically pulls the next waiting car (FIFO).
     *   (4) ParkedVehicleBST.insert() admits that waiting car into the freed slot.
     */
    public ActionResult undoLastAction() {
        if (undoStack.isEmpty()) {
            String msg = "Nothing to undo: Gate Undo Stack is empty.";
            log("UNDO ignored — stack is empty.");
            return fail(msg);
        }

        GateAction action = undoStack.pop();
        String targetPlate = action.getTargetRecord().getPlateNumber();

        switch (action.getType()) {
            case ENTRY_PARKED: {
                // Step (2): Delete mistaken entry from BST
                VehicleRecord removed = parkedTree.delete(targetPlate);
                if (removed == null) {
                    String msg = "UNDO skipped: " + targetPlate + " is no longer in the car park.";
                    log(msg);
                    return fail(msg);
                }

                // Steps (3) & (4): Auto-Admit Cascade from Queue -> BST
                if (!waitingQueue.isEmpty() && parkedTree.size() < maxParkedCapacity) {
                    VehicleRecord nextWaiting = waitingQueue.dequeue();
                    nextWaiting.setEntryMinute(currentMinute);
                    parkedTree.insert(nextWaiting);

                    String msg = "CASCADE UNDO: popped ENTRY(" + targetPlate + ") -> deleted from BST -> "
                            + "dequeued " + nextWaiting.getPlateNumber() + " -> inserted into BST ("
                            + parkedTree.size() + "/" + maxParkedCapacity + ").";
                    log(msg);
                    return new ActionResult(true, msg, nextWaiting.copy());
                }

                String msg = "UNDO ENTRY: popped ENTRY(" + targetPlate + ") -> deleted from BST. "
                        + "Queue empty, slot remains open (" + parkedTree.size() + "/" + maxParkedCapacity + ").";
                log(msg);
                return new ActionResult(true, msg, removed.copy());
            }

            case EXIT_OR_DELETE: {
                // Precondition checks BEFORE mutating BST or Queue (atomic rollback)
                if (parkedTree.search(targetPlate) != null || waitingQueue.containsPlate(targetPlate)) {
                    String msg = "Cannot undo exit: " + targetPlate + " is already in the system.";
                    log(msg);
                    return fail(msg);
                }

                VehicleRecord autoAdmitted = action.getAutoAdmittedVehicle();
                boolean canPullBack = (autoAdmitted != null
                        && parkedTree.search(autoAdmitted.getPlateNumber()) != null);

                if (canPullBack && waitingQueue.isFull()) {
                    undoStack.push(action); // Restore stack state safely
                    return fail("Cannot undo exit of " + targetPlate + ": waiting queue is full.");
                }

                int projectedParked = parkedTree.size() - (canPullBack ? 1 : 0);
                if (projectedParked >= maxParkedCapacity) {
                    undoStack.push(action); // Never violate N = maxParkedCapacity
                    return fail("Cannot undo exit of " + targetPlate + ": car park is currently full ("
                            + maxParkedCapacity + "/" + maxParkedCapacity + ").");
                }

                if (canPullBack) {
                    parkedTree.delete(autoAdmitted.getPlateNumber());
                    waitingQueue.requeueFront(autoAdmitted); // Restores original queued arrival time
                }

                VehicleRecord restored = action.getTargetRecord();
                parkedTree.insert(restored);
                String msg = "UNDO EXIT: restored " + restored.getPlateNumber() + " into BST"
                        + (canPullBack
                            ? " and returned " + autoAdmitted.getPlateNumber() + " to FRONT of Queue."
                            : ".");
                log(msg);
                return new ActionResult(true, msg, restored.copy());
            }

            case EDIT: {
                VehicleRecord prev = action.getPreviousRecord();
                VehicleRecord current = parkedTree.search(targetPlate);
                if (current == null || prev == null) {
                    return fail("Cannot undo edit: " + targetPlate + " is no longer parked.");
                }
                current.setDriverName(prev.getDriverName());
                current.setPhoneNumber(prev.getPhoneNumber());
                current.setFacultyBlock(prev.getFacultyBlock());
                String msg = "UNDO EDIT: restored previous details for " + targetPlate + ".";
                log(msg);
                return new ActionResult(true, msg, current.copy());
            }

            default:
                return fail("Unknown gate action type.");
        }
    }

    /** Advances the simulated guard post clock (capped at 23:59). */
    public ActionResult advanceClock(int minutes) {
        if (minutes <= 0) {
            return fail("Minutes to advance must be positive.");
        }
        int endOfDay = 23 * 60 + 59;
        if (currentMinute >= endOfDay) {
            String msg = "Clock already reached end of day (23:59).";
            log(msg);
            return fail(msg);
        }
        currentMinute = Math.min(endOfDay, currentMinute + minutes);
        String msg = "Simulated clock advanced +" + minutes + " min -> " + VehicleRecord.formatTime(currentMinute)
                + " (Overstays: " + getOverstayVehicles().size() + ").";
        log(msg);
        return new ActionResult(true, msg);
    }

    public void reset(int startMinute) {
        parkedTree.clear();
        waitingQueue.clear();
        undoStack.clear();
        activityLog.clear();
        currentMinute = startMinute;
        log("System reset (Clock=" + VehicleRecord.formatTime(currentMinute) + ").");
    }

    public List<VehicleRecord> getParkedVehiclesSorted() {
        return parkedTree.inOrderTraversal();
    }

    public List<VehicleRecord> getOverstayVehicles() {
        return parkedTree.findOverstays(currentMinute);
    }

    public List<VehicleRecord> getWaitingVehicles() {
        return waitingQueue.toList();
    }

    public List<GateAction> getUndoHistory() {
        return undoStack.toList();
    }

    public List<String> getActivityLog() {
        return Collections.unmodifiableList(activityLog);
    }

    public int getParkedCount() {
        return parkedTree.size();
    }

    public int getMaxParkedCapacity() {
        return maxParkedCapacity;
    }

    public int getWaitingCount() {
        return waitingQueue.size();
    }

    public int getWaitingCapacity() {
        return waitingQueue.getCapacity();
    }

    public int getUndoStackSize() {
        return undoStack.size();
    }

    public int getCurrentMinute() {
        return currentMinute;
    }

    public String getCurrentTimeFormatted() {
        return VehicleRecord.formatTime(currentMinute);
    }

    public String getBstRootPlate() {
        return parkedTree.getRootPlate();
    }

    public int getBstHeight() {
        return parkedTree.getHeight();
    }

    public void appendLog(String message) {
        log(message);
    }

    private void log(String message) {
        activityLog.add("[" + VehicleRecord.formatTime(currentMinute) + "] " + message);
    }

    private ActionResult fail(String message) {
        return new ActionResult(false, message, null);
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
