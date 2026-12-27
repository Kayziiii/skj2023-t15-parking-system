/*
 * SKJ2023 Data Structures Group Mini-Project (CLO3)
 * Topic T15: Faculty Car Park Guard Post (Parking Entry & Exit System)
 * Group 10 - Author (Slot 5 - GUI, File I/O & Benchmark):
 * Muhammad Farid Naufal bin Fadhlullah (1250493)
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Deterministic console verifier for Part A (Hand Trace on 5 records).
 * Uses capacity N = 3 so Queue overflow, Stack Undo, and the Signature Feature
 * Cascade all trigger cleanly within 5 dataset records.
 */
public class HandTraceVerifier {

    private static final Path HAND_TRACE_CSV = Paths.get("data", "hand_trace_5_records.csv");

    public static void main(String[] args) throws IOException {
        List<String[]> rows = readRows(HAND_TRACE_CSV);
        if (rows.size() < 5) {
            throw new IllegalStateException("Expected 5 records in " + HAND_TRACE_CSV + ", found " + rows.size());
        }

        ParkingLotManager manager = new ParkingLotManager(3, 5, 10 * 60 + 30);

        System.out.println("=================================================================");
        System.out.println("SKJ2023 GROUP 10 - TOPIC T15: PART A HAND TRACE VERIFIER (5 RECS)");
        System.out.println("Car Park Capacity N = 3 | Waiting Queue = 5 | Clock = 10:30");
        System.out.println("=================================================================\n");

        // Steps 1 to 5: Enter the 5 dataset records in order
        for (int i = 0; i < 5; i++) {
            String[] r = rows.get(i);
            int entryMin = VehicleRecord.parseTime(r[4]);
            ParkingLotManager.ActionResult res = manager.enterVehicle(r[0], r[1], r[2], r[3], entryMin);
            printStep(i + 1, "ENTER " + r[0] + " (" + r[1] + ", " + r[4] + ")", res.message, manager);
        }

        // Step 6: Signature Feature Cascade -- UNDO wrong entry WXY1234
        ParkingLotManager.ActionResult undoRes = manager.undoLastAction();
        printStep(6, "UNDO (Signature Cascade: rollback wrong entry WXY1234)", undoRes.message, manager);

        // Step 7: EXIT BKM2041 (BST delete + auto-admit DEF9012 from Queue)
        ParkingLotManager.ActionResult exitRes = manager.exitOrDeleteVehicle("BKM2041");
        printStep(7, "EXIT BKM2041 (BST delete + auto-admit DEF9012)", exitRes.message, manager);

        System.out.println("Hand trace verification complete. Copy steps 1-7 onto paper, sign, and photograph.");
    }

    private static void printStep(int step, String actionTitle, String resultMsg, ParkingLotManager m) {
        System.out.println("STEP " + step + ": " + actionTitle);
        System.out.println("  Result : " + resultMsg);

        List<String> bstPlates = new ArrayList<>();
        for (VehicleRecord v : m.getParkedVehiclesSorted()) {
            bstPlates.add(v.getPlateNumber());
        }
        System.out.println("  BST    : size=" + m.getParkedCount() + "/3 | root=" + m.getBstRootPlate()
                + " | in-order=" + bstPlates);

        List<String> qPlates = new ArrayList<>();
        for (VehicleRecord v : m.getWaitingVehicles()) {
            qPlates.add(v.getPlateNumber());
        }
        System.out.println("  Queue  : size=" + m.getWaitingCount() + "/5 | front->rear=" + qPlates);

        List<String> sItems = new ArrayList<>();
        for (GateAction a : m.getUndoHistory()) {
            sItems.add(a.getType().name() + "(" + a.getTargetRecord().getPlateNumber() + ")");
        }
        System.out.println("  Stack  : size=" + m.getUndoStackSize() + " | top->bottom=" + sItems);
        System.out.println("-----------------------------------------------------------------");
    }

    private static List<String[]> readRows(Path csvPath) throws IOException {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (header) {
                    header = false;
                    continue;
                }
                rows.add(trimmed.split(",", -1));
            }
        }
        return rows;
    }
}
