/*
 * SKJ2023 Data Structures Group Mini-Project (CLO3)
 * Topic T15: Faculty Car Park Guard Post (Parking Entry & Exit System)
 * Group 10 - Author (Slot 4 - Core Manager & Signature Feature):
 * Muhammad 'Azim bin Mohd Isham (1250407)
 */

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Automated self-test suite covering normal operations, all 3 BST deletion cases,
 * empty/full/invalid edge cases, overstay fine logic, and the Signature Feature cascade.
 */
public class SystemSelfTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws IOException {
        System.out.println("=================================================================");
        System.out.println("SKJ2023 GROUP 10 - TOPIC T15: AUTOMATED SYSTEM SELF-TEST (14 TCs)");
        System.out.println("=================================================================");

        runTest("TC01", "Normal entry & sorted BST in-order display", SystemSelfTest::tc01NormalEntryAndSort);
        runTest("TC02", "Duplicate plate rejection (parked & queued)", SystemSelfTest::tc02DuplicateRejection);
        runTest("TC03", "Capacity N=10 routes 11th car to FIFO Queue", SystemSelfTest::tc03CapacityToQueue);
        runTest("TC04", "Circular Queue wrap-around, full & empty handling", SystemSelfTest::tc04CircularQueueEdgeCases);
        runTest("TC05", "Empty GateUndoStack pop/peek safe null handling", SystemSelfTest::tc05EmptyStackEdgeCases);
        runTest("TC06", "BST delete (leaf, 1-child, 2-child/root) & missing search", SystemSelfTest::tc06BstAllDeleteCases);
        runTest("TC07", "Overstay boundary (60 min = RM0, 61 min = RM50)", SystemSelfTest::tc07OverstayFineRule);
        runTest("TC08", "Signature Cascade: Undo WXY1234 auto-admits ABC5678", SystemSelfTest::tc08SignatureCascade);
        runTest("TC09", "Undo EDIT restores data & Undo EXIT respects N=10", SystemSelfTest::tc09UndoEditAndExit);
        runTest("TC10", "Invalid input rejection & full 35-record CSV load", SystemSelfTest::tc10InvalidAndCsvLoad);
        runTest("TC11", "Stale Undo-Exit rollback integrity & no duplicates", SystemSelfTest::tc11StaleUndoExitIntegrity);
        runTest("TC12", "Phone validation & CSV invalid-row classification", SystemSelfTest::tc12PhoneAndCsvInvalidRows);
        runTest("TC13", "500-node BST random insert & random-order delete stress", SystemSelfTest::tc13Bst500NodeDeleteStress);
        runTest("TC14", "2,000-op randomized manager invariant fuzzer", SystemSelfTest::tc14RandomizedInvariantFuzzer);

        System.out.println("-----------------------------------------------------------------");
        System.out.println("SUMMARY: " + passed + " PASSED, " + failed + " FAILED (Total: " + (passed + failed) + ")");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runTest(String id, String name, Runnable testFn) {
        try {
            testFn.run();
            passed++;
            System.out.printf("[PASS] %s - %s%n", id, name);
        } catch (Throwable t) {
            failed++;
            System.out.printf("[FAIL] %s - %s -> %s%n", id, name, t.getMessage());
        }
    }

    private static void check(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError(msg);
        }
    }

    private static void tc01NormalEntryAndSort() {
        ParkingLotManager m = new ParkingLotManager();
        check(m.enterVehicle("WXY1234", "Ali", "012-1110001", "FST", 600).success, "Insert WXY1234");
        check(m.enterVehicle("ABC5678", "Bala", "012-2220002", "Admin", 605).success, "Insert ABC5678");
        check(m.enterVehicle("JKL5510", "Citra", "012-3330003", "Library", 610).success, "Insert JKL5510");

        List<VehicleRecord> sorted = m.getParkedVehiclesSorted();
        check(sorted.size() == 3, "Expected 3 parked vehicles");
        check(sorted.get(0).getPlateNumber().equals("ABC5678"), "1st should be ABC5678");
        check(sorted.get(1).getPlateNumber().equals("JKL5510"), "2nd should be JKL5510");
        check(sorted.get(2).getPlateNumber().equals("WXY1234"), "3rd should be WXY1234");
    }

    private static void tc02DuplicateRejection() {
        ParkingLotManager m = new ParkingLotManager(2, 5, 630);
        check(m.enterVehicle("AAA111", "A", "011-1110001", "FST", 600).success, "1st parked");
        check(m.enterVehicle("BBB222", "B", "012-2220002", "FST", 600).success, "2nd parked");
        check(!m.enterVehicle("aaa 111", "Dup", "019-9990009", "Admin", 601).success, "Duplicate parked must fail");
        check(m.enterVehicle("CCC333", "C", "013-3330003", "Library", 602).success, "3rd queued");
        check(!m.enterVehicle("CCC333", "DupQ", "018-8880008", "Library", 603).success, "Duplicate queued must fail");
    }

    private static void tc03CapacityToQueue() {
        ParkingLotManager m = new ParkingLotManager(10, 15, 630);
        for (int i = 1; i <= 11; i++) {
            ParkingLotManager.ActionResult res = m.enterVehicle(
                    String.format("TST%03d", i), "Driver " + i, String.format("012-000%04d", i), "FST", 600 + i
            );
            check(res.success, "Entry " + i + " should succeed");
        }
        check(m.getParkedCount() == 10, "Parked count must stay capped at N=10");
        check(m.getWaitingCount() == 1, "11th car must be in WaitingGateQueue");
        check(m.getWaitingVehicles().get(0).getPlateNumber().equals("TST011"), "Queued car should be TST011");
    }

    private static void tc04CircularQueueEdgeCases() {
        WaitingGateQueue q = new WaitingGateQueue(3);
        check(q.isEmpty(), "New queue must be empty");
        check(q.dequeue() == null, "Dequeue on empty must return null");
        check(q.peek() == null, "Peek on empty must return null");

        VehicleRecord v1 = new VehicleRecord("QAA1", "A", "012-1000001", "B1", 600);
        VehicleRecord v2 = new VehicleRecord("QBB2", "B", "012-1000002", "B2", 601);
        VehicleRecord v3 = new VehicleRecord("QCC3", "C", "012-1000003", "B3", 602);
        VehicleRecord v4 = new VehicleRecord("QDD4", "D", "012-1000004", "B4", 603);

        check(q.enqueue(v1) && q.enqueue(v2) && q.enqueue(v3), "Fill queue to 3/3");
        check(q.isFull(), "Queue must report full");
        check(!q.enqueue(v4), "Enqueue on full queue must return false");

        // Trigger circular wrap-around
        check(q.dequeue().getPlateNumber().equals("QAA1"), "Dequeue FIFO 1st");
        check(q.enqueue(v4), "Wrap-around enqueue should succeed");
        check(q.dequeue().getPlateNumber().equals("QBB2"), "Dequeue FIFO 2nd");
        check(q.dequeue().getPlateNumber().equals("QCC3"), "Dequeue FIFO 3rd");
        check(q.dequeue().getPlateNumber().equals("QDD4"), "Dequeue FIFO 4th (wrapped)");
        check(q.isEmpty(), "Queue should be empty after draining");
    }

    private static void tc05EmptyStackEdgeCases() {
        GateUndoStack stack = new GateUndoStack();
        check(stack.isEmpty() && stack.size() == 0, "New stack empty");
        check(stack.pop() == null, "Pop empty stack must return null");
        check(stack.peek() == null, "Peek empty stack must return null");

        ParkingLotManager m = new ParkingLotManager();
        check(!m.undoLastAction().success, "Manager undo on empty stack must fail gracefully");
    }

    private static void tc06BstAllDeleteCases() {
        ParkedVehicleBST bst = new ParkedVehicleBST();
        String[] keys = {"M50", "F30", "T70", "B10", "H40", "P60", "W90", "G35"};
        for (String k : keys) {
            check(bst.insert(new VehicleRecord(k, "D-" + k, "012-4000001", "FST", 600)), "Insert " + k);
        }
        check(bst.search("MISSING") == null, "Search missing returns null");

        // Case 1: Delete leaf node (B10)
        check(bst.delete("B10").getPlateNumber().equals("B10"), "Delete leaf B10");
        // Case 2: Delete node with 1 child (H40 has left child G35)
        check(bst.delete("H40").getPlateNumber().equals("H40"), "Delete 1-child node H40");
        check(bst.search("G35") != null, "Child G35 must remain reachable");
        // Case 3: Delete node with 2 children — root (M50)
        check(bst.delete("M50").getPlateNumber().equals("M50"), "Delete 2-child root M50");
        check(bst.getRootPlate().equals("P60"), "In-order successor P60 should replace root M50");
        check(bst.size() == 5, "Remaining BST size should be 5");

        // Verify sorted order intact
        List<VehicleRecord> sorted = bst.inOrderTraversal();
        for (int i = 1; i < sorted.size(); i++) {
            check(sorted.get(i - 1).getPlateNumber().compareTo(sorted.get(i).getPlateNumber()) < 0,
                    "In-order traversal must remain strictly sorted");
        }
    }

    private static void tc07OverstayFineRule() {
        VehicleRecord v = new VehicleRecord("OVS123", "Tester", "012-5000001", "Library", 10 * 60);
        check(!v.isOverstay(11 * 60) && v.getFineRM(11 * 60) == 0, "Exactly 60 min must be RM0");
        check(v.isOverstay(11 * 60 + 1) && v.getFineRM(11 * 60 + 1) == 50, "61 min must be RM50 overstay");
    }

    private static void tc08SignatureCascade() {
        ParkingLotManager m = new ParkingLotManager();
        try {
            DatasetLoader.loadFromCsv(m, Paths.get("data", "faculty_parking_dataset.csv"), 12);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
        check(m.getParkedCount() == 10, "Should start with 10 parked");
        check(m.getWaitingCount() == 2, "Should start with 2 waiting");
        check(m.getOverstayVehicles().size() == 3, "Should start with 3 overstays (>1 hr)");
        check(m.getWaitingVehicles().get(0).getPlateNumber().equals("ABC5678"), "Queue front should be ABC5678");

        ParkingLotManager.ActionResult res = m.undoLastAction();
        check(res.success, "Signature Cascade undo should succeed");
        check(m.searchVehicle("WXY1234").success == false, "WXY1234 must be removed from BST & Queue");
        check(m.searchVehicle("ABC5678").record != null, "ABC5678 must be auto-admitted into BST");
        check(m.getParkedCount() == 10, "Parked count should return to 10/10");
        check(m.getWaitingCount() == 1, "Waiting queue should shrink to 1 (DEF9012)");
    }

    private static void tc09UndoEditAndExit() {
        ParkingLotManager m = new ParkingLotManager(2, 5, 630);
        m.enterVehicle("CAR1", "Old Name", "011-6000001", "Block A", 600);
        m.enterVehicle("CAR2", "Driver 2", "012-6000002", "Block B", 605);
        m.enterVehicle("CAR3", "Driver 3", "013-6000003", "Block C", 610); // queued

        check(m.editVehicle("CAR1", "New Name", "019-9990009", "Block Z").success, "Edit CAR1");
        check(m.undoLastAction().success, "Undo edit CAR1");
        check(m.searchVehicle("CAR1").record.getDriverName().equals("Old Name"), "Old name restored");

        check(m.exitOrDeleteVehicle("CAR2").success, "Exit CAR2 (auto-admits CAR3)");
        check(m.searchVehicle("CAR3").record != null, "CAR3 should now be parked");
        check(m.undoLastAction().success, "Undo exit CAR2");
        check(m.searchVehicle("CAR2").record != null, "CAR2 restored to BST");
        check(m.getParkedCount() == 2, "Must NEVER exceed max capacity N=2");
        check(m.getWaitingVehicles().get(0).getPlateNumber().equals("CAR3"),
                "CAR3 must be returned to FRONT of queue");
    }

    private static void tc10InvalidAndCsvLoad() {
        ParkingLotManager m = new ParkingLotManager();
        check(!m.enterVehicle("", "Ali", "012-7000001", "FST", 600).success, "Blank plate rejected");
        check(!m.enterVehicle("BAD@PLATE!", "Ali", "012-7000001", "FST", 600).success, "Bad chars rejected");
        check(!m.enterVehicle("OK123", "   ", "012-7000001", "FST", 600).success, "Blank name rejected");

        try {
            DatasetLoader.LoadSummary summary = DatasetLoader.loadFromCsv(
                    m, Paths.get("data", "faculty_parking_dataset.csv"), 0
            );
            check(summary.totalProcessed == 35, "Expected 35 records loaded, got " + summary.totalProcessed);
            check(summary.skippedInvalid == 0, "Expected 0 invalid CSV rows");
            check(summary.loadedParked == 10 && summary.loadedQueued == 15 && summary.rejectedFullOrDup == 10,
                    "Unexpected distribution: " + summary);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    private static void tc11StaleUndoExitIntegrity() {
        // Fill capacity N=2 (CAR1, CAR2), queue CAR3
        ParkingLotManager m = new ParkingLotManager(2, 2, 600);
        check(m.enterVehicle("CAR1", "Driver 1", "012-1110001", "FST", 600).success, "Enter CAR1");
        check(m.enterVehicle("CAR2", "Driver 2", "012-1110002", "Admin", 601).success, "Enter CAR2");
        check(m.enterVehicle("CAR3", "Driver 3", "012-1110003", "Library", 602).success, "Queue CAR3");

        // Exit CAR2 -> auto-admits CAR3
        check(m.exitOrDeleteVehicle("CAR2").success, "Exit CAR2");
        // Re-enter CAR2? First exit CAR3 so CAR2 can park again
        check(m.exitOrDeleteVehicle("CAR3").success, "Exit CAR3");
        check(m.enterVehicle("CAR2", "Driver 2 New", "012-1110002", "Admin", 610).success, "Re-enter CAR2");
        // Now undo stack top is ENTRY(CAR2), then EXIT(CAR3), then EXIT(CAR2)
        check(m.undoLastAction().success, "Undo re-entry CAR2");
        check(m.undoLastAction().success, "Undo exit CAR3");
        // Now undo EXIT(CAR2) when CAR3 is parked (should pull CAR3 back to queue front and restore CAR2)
        check(m.undoLastAction().success, "Undo exit CAR2");
        assertManagerInvariants(m, "TC11-after-sequence");

        // Also test undo EXIT when target plate is somehow already present in queue or parked
        ParkingLotManager m2 = new ParkingLotManager(2, 2, 600);
        m2.enterVehicle("PAA1", "Driver A", "012-2220001", "FST", 600);
        m2.enterVehicle("PBB2", "Driver B", "012-2220002", "Admin", 601);
        m2.enterVehicle("PCC3", "Driver C", "012-2220003", "Library", 602);
        m2.exitOrDeleteVehicle("PBB2"); // auto-admits PCC3
        // Now fill queue to capacity (2/2)
        m2.enterVehicle("PDD4", "Driver D", "012-2220004", "FKAB", 603);
        m2.enterVehicle("PEE5", "Driver E", "012-2220005", "FPBU", 604);
        assertManagerInvariants(m2, "TC11-full-queue");
        // Top of stack is EXIT_OR_DELETE(PBB2) with autoAdmitted=PCC3; queue is FULL so rollback must fail cleanly
        ParkingLotManager.ActionResult res = m2.undoLastAction();
        check(!res.success, "Undo exit must fail cleanly when waiting queue is full");
        assertManagerInvariants(m2, "TC11-after-rejected-undo");
    }

    private static void tc12PhoneAndCsvInvalidRows() {
        ParkingLotManager m = new ParkingLotManager();
        check(!m.enterVehicle("TST999", "Ali", "not-a-phone!!!", "FST", 600).success,
                "Invalid phone string must be rejected");
        check(!m.enterVehicle("TST998", "Ali", "-------", "FST", 600).success,
                "Phone with fewer than 7 digits must be rejected");

        try {
            Path tempCsv = Files.createTempFile("t15_invalid_test_", ".csv");
            String csv = "plateNumber,driverName,phoneNumber,facultyBlock,entryTime\n"
                    + "VAL100,Aiman,012-3456789,FST Block A,10:00\n"
                    + "BAD@1,Siti,013-5551234,Admin,10:05\n"
                    + "VAL101,Harith,abc,Library,10:10\n";
            Files.write(tempCsv, csv.getBytes(StandardCharsets.UTF_8));
            DatasetLoader.LoadSummary summary = DatasetLoader.loadFromCsv(m, tempCsv, 0);
            Files.deleteIfExists(tempCsv);

            check(summary.loadedParked == 1, "Expected 1 valid parked row, got " + summary.loadedParked);
            check(summary.skippedInvalid == 2,
                    "Expected 2 skippedInvalid rows, got " + summary.skippedInvalid + " (" + summary + ")");
            check(summary.rejectedFullOrDup == 0,
                    "Expected 0 rejectedFullOrDup rows, got " + summary.rejectedFullOrDup);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    private static void tc13Bst500NodeDeleteStress() {
        int n = 500;
        List<VehicleRecord> records = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            records.add(new VehicleRecord(
                    String.format("BST%04d", i), "Driver " + i, "012-300" + String.format("%04d", i),
                    "FST Block A", 600 + (i % 60)
            ));
        }

        Collections.shuffle(records, new Random(123L));
        ParkedVehicleBST bst = new ParkedVehicleBST();
        for (VehicleRecord v : records) {
            check(bst.insert(v), "Insert failed for " + v.getPlateNumber());
        }
        check(bst.size() == n, "Expected BST size " + n);

        List<VehicleRecord> deleteOrder = new ArrayList<>(records);
        Collections.shuffle(deleteOrder, new Random(456L));

        int remaining = n;
        for (VehicleRecord target : deleteOrder) {
            String plate = target.getPlateNumber();
            VehicleRecord deleted = bst.delete(plate);
            remaining--;
            check(deleted != null && deleted.getPlateNumber().equals(plate), "Delete failed for " + plate);
            check(bst.size() == remaining, "Size mismatch after deleting " + plate);
            check(bst.search(plate) == null, "Deleted key still reachable: " + plate);

            List<VehicleRecord> sorted = bst.inOrderTraversal();
            check(sorted.size() == remaining, "In-order count mismatch");
            for (int i = 1; i < sorted.size(); i++) {
                check(sorted.get(i - 1).getPlateNumber().compareTo(sorted.get(i).getPlateNumber()) < 0,
                        "BST ordering violated after deleting " + plate);
            }
        }
        check(bst.isEmpty() && bst.getRootPlate() == null, "BST must be empty after deleting all 500 nodes");
    }

    private static void tc14RandomizedInvariantFuzzer() {
        ParkingLotManager m = new ParkingLotManager(5, 8, 540);
        Random rng = new Random(2026L);
        String[] blocks = {"FST Block A", "Admin Office", "Library", "DKP 1", "FKAB Lab"};

        for (int step = 1; step <= 2_000; step++) {
            int op = rng.nextInt(100);
            String plate = String.format("FZ%02d", rng.nextInt(25));

            if (op < 38) {
                m.enterVehicle(plate, "Driver " + plate, "012-777" + String.format("%04d", rng.nextInt(9999)),
                        blocks[rng.nextInt(blocks.length)], null);
            } else if (op < 58) {
                m.exitOrDeleteVehicle(plate);
            } else if (op < 72) {
                m.editVehicle(plate, "Edited " + step, "013-888" + String.format("%04d", rng.nextInt(9999)),
                        blocks[rng.nextInt(blocks.length)]);
            } else if (op < 82) {
                m.searchVehicle(plate);
            } else if (op < 96) {
                m.undoLastAction();
            } else {
                m.advanceClock(15);
            }

            assertManagerInvariants(m, "fuzz-step-" + step);
        }
    }

    private static void assertManagerInvariants(ParkingLotManager m, String context) {
        int parkedCount = m.getParkedCount();
        int waitingCount = m.getWaitingCount();
        check(parkedCount >= 0 && parkedCount <= m.getMaxParkedCapacity(),
                context + ": parkedCount out of bounds: " + parkedCount);
        check(waitingCount >= 0 && waitingCount <= m.getWaitingCapacity(),
                context + ": waitingCount out of bounds: " + waitingCount);

        List<VehicleRecord> sorted = m.getParkedVehiclesSorted();
        check(sorted.size() == parkedCount, context + ": BST inOrder size mismatch");

        Set<String> parkedSet = new HashSet<>();
        for (int i = 0; i < sorted.size(); i++) {
            String p = sorted.get(i).getPlateNumber();
            check(parkedSet.add(p), context + ": duplicate plate in BST: " + p);
            if (i > 0) {
                check(sorted.get(i - 1).getPlateNumber().compareTo(p) < 0,
                        context + ": BST not strictly ascending at " + p);
            }
        }

        List<VehicleRecord> waiting = m.getWaitingVehicles();
        check(waiting.size() == waitingCount, context + ": Queue size mismatch");
        Set<String> waitingSet = new HashSet<>();
        for (VehicleRecord w : waiting) {
            String p = w.getPlateNumber();
            check(waitingSet.add(p), context + ": duplicate plate in Queue: " + p);
            check(!parkedSet.contains(p), context + ": plate in BOTH BST and Queue: " + p);
        }

        if (waitingCount > 0) {
            check(parkedCount == m.getMaxParkedCapacity(),
                    context + ": car stranded in queue (" + waitingCount + ") while park not full ("
                            + parkedCount + "/" + m.getMaxParkedCapacity() + ")");
        }
    }
}
