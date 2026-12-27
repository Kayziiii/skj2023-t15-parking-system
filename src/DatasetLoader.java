/*
 * SKJ2023 Data Structures Group Mini-Project (CLO3)
 * Topic T15: Faculty Car Park Guard Post (Parking Entry & Exit System)
 * Group 10 - Author (Slot 5 - GUI, File I/O & Benchmark):
 * Muhammad Farid Naufal bin Fadhlullah (1250493)
 */

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Handles reading vehicle records from CSV dataset files and saving
 * formatted guard-post status reports to text files.
 */
public class DatasetLoader {

    public static class LoadSummary {
        public final int totalProcessed;
        public final int loadedParked;
        public final int loadedQueued;
        public final int rejectedFullOrDup;
        public final int skippedInvalid;

        public LoadSummary(int totalProcessed, int loadedParked, int loadedQueued,
                           int rejectedFullOrDup, int skippedInvalid) {
            this.totalProcessed = totalProcessed;
            this.loadedParked = loadedParked;
            this.loadedQueued = loadedQueued;
            this.rejectedFullOrDup = rejectedFullOrDup;
            this.skippedInvalid = skippedInvalid;
        }

        @Override
        public String toString() {
            return "Processed: " + totalProcessed
                    + " | Parked: " + loadedParked
                    + " | Queued: " + loadedQueued
                    + " | Rejected (Full/Dup): " + rejectedFullOrDup
                    + " | Invalid lines skipped: " + skippedInvalid;
        }
    }

    /**
     * Loads CSV rows (plateNumber,driverName,phoneNumber,facultyBlock,entryTime) into manager.
     * Pass maxRecordsToLoad <= 0 to load every valid row in the file.
     */
    public static LoadSummary loadFromCsv(ParkingLotManager manager, Path csvPath, int maxRecordsToLoad)
            throws IOException {
        if (!Files.exists(csvPath)) {
            throw new IOException("Dataset file not found: " + csvPath.toAbsolutePath());
        }

        int processed = 0;
        int parked = 0;
        int queued = 0;
        int rejected = 0;
        int skipped = 0;

        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line;
            boolean isFirstLine = true;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (isFirstLine) {
                    isFirstLine = false;
                    if (trimmed.toLowerCase().startsWith("platenumber,")) {
                        continue; // Skip CSV header row
                    }
                }
                if (maxRecordsToLoad > 0 && processed >= maxRecordsToLoad) {
                    break;
                }

                String[] parts = trimmed.split(",", -1);
                if (parts.length != 5) {
                    skipped++;
                    continue;
                }

                String normalizedPlate = VehicleRecord.normalizePlate(parts[0]);
                if (!VehicleRecord.isValidPlate(normalizedPlate)
                        || parts[1].trim().isEmpty()
                        || !VehicleRecord.isValidPhone(parts[2])
                        || parts[3].trim().isEmpty()) {
                    skipped++;
                    continue;
                }

                int entryMinute;
                try {
                    entryMinute = VehicleRecord.parseTime(parts[4]);
                } catch (IllegalArgumentException ex) {
                    skipped++;
                    continue;
                }

                int parkedBefore = manager.getParkedCount();
                int queuedBefore = manager.getWaitingCount();
                ParkingLotManager.ActionResult res = manager.enterVehicle(
                        parts[0], parts[1], parts[2], parts[3], entryMinute
                );
                processed++;

                if (res.success) {
                    if (manager.getParkedCount() > parkedBefore) {
                        parked++;
                    } else if (manager.getWaitingCount() > queuedBefore) {
                        queued++;
                    }
                } else {
                    rejected++;
                }
            }
        }

        LoadSummary summary = new LoadSummary(processed, parked, queued, rejected, skipped);
        manager.appendLog("CSV LOAD (" + csvPath.getFileName() + "): " + summary);
        return summary;
    }

    /**
     * Writes a human-readable snapshot report of the car park state to a text file.
     */
    public static void saveStatusReport(ParkingLotManager manager, Path outputPath) throws IOException {
        Path parent = outputPath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        int now = manager.getCurrentMinute();
        List<VehicleRecord> parked = manager.getParkedVehiclesSorted();
        List<VehicleRecord> waiting = manager.getWaitingVehicles();
        List<GateAction> undoItems = manager.getUndoHistory();
        List<String> logs = manager.getActivityLog();

        try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            writer.write("========================================================================\n");
            writer.write("SKJ2023 GROUP 10 - TOPIC T15: FACULTY CAR PARK GUARD POST REPORT\n");
            writer.write("Simulated Clock: " + manager.getCurrentTimeFormatted()
                    + " | Parked: " + manager.getParkedCount() + "/" + manager.getMaxParkedCapacity()
                    + " | Waiting: " + manager.getWaitingCount() + "/" + manager.getWaitingCapacity()
                    + " | Overstays (>1 hr): " + manager.getOverstayVehicles().size() + "\n");
            writer.write("========================================================================\n\n");

            writer.write("1. PARKED VEHICLES (BST In-Order by Plate Number)\n");
            writer.write(String.format("%-12s %-28s %-14s %-15s %-7s %-18s %-6s%n",
                    "Plate", "Driver Name", "Phone", "Block/Purpose", "In", "Time Status", "Fine"));
            writer.write("----------------------------------------------------------------------------------------------------\n");
            if (parked.isEmpty()) {
                writer.write("(none)\n");
            } else {
                for (VehicleRecord v : parked) {
                    writer.write(String.format("%-12s %-28s %-14s %-15s %-7s %-18s RM%-4d%n",
                            v.getPlateNumber(), v.getDriverName(), v.getPhoneNumber(),
                            v.getFacultyBlock(), v.getEntryTimeFormatted(),
                            v.getStatusText(now), v.getFineRM(now)));
                }
            }

            writer.write("\n2. WAITING GATE QUEUE (FIFO: FRONT -> REAR)\n");
            if (waiting.isEmpty()) {
                writer.write("(empty)\n");
            } else {
                for (int i = 0; i < waiting.size(); i++) {
                    writer.write("  #" + (i + 1) + " " + waiting.get(i) + "\n");
                }
            }

            writer.write("\n3. GATE UNDO STACK (LIFO: TOP -> BOTTOM)\n");
            if (undoItems.isEmpty()) {
                writer.write("(empty)\n");
            } else {
                for (int i = 0; i < undoItems.size(); i++) {
                    writer.write("  " + (i == 0 ? "[TOP] " : "      ") + undoItems.get(i) + "\n");
                }
            }

            writer.write("\n4. ACTIVITY LOG\n");
            for (String entry : logs) {
                writer.write("  " + entry + "\n");
            }
        }
    }
}
