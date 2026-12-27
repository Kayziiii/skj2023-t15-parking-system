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
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Part B empirical performance benchmark executed on the group's own machine.
 * Includes dedicated pre-loop HotSpot JVM warmup and measures pure operations:
 *   1) ParkedVehicleBST.search() [O(log n) avg] vs ArrayList linear scan [O(n)]
 *   2) WaitingGateQueue.dequeue() [O(1)]        vs ArrayList.remove(0) [O(n)]
 * Across N = 1,000, 10,000, and 100,000 shuffled records generated from the dataset.
 */
public class BenchmarkExperiment {

    private static final int[] SIZES = {1_000, 10_000, 100_000};
    private static final int SEARCH_QUERIES = 1_000;
    private static final int TRIALS = 5;
    private static final long SEED = 42L;
    private static final Path SEED_CSV = Paths.get("data", "faculty_parking_dataset.csv");
    private static final Path OUTPUT_CSV = Paths.get("data", "benchmark_results.csv");

    public static void main(String[] args) throws IOException {
        List<String[]> seedTemplates = loadSeedTemplates(SEED_CSV);

        // Dedicated pre-loop JVM JIT warmup so N=1,000 is not penalized by cold compilation
        warmUpJvm(seedTemplates);

        System.out.println("=========================================================================");
        System.out.println("SKJ2023 GROUP 10 - TOPIC T15: PART B PERFORMANCE BENCHMARK");
        System.out.println("Java Version : " + System.getProperty("java.version"));
        System.out.println("OS / Arch    : " + System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ")");
        System.out.println("Seed Records : " + seedTemplates.size() + " from " + SEED_CSV.getFileName());
        System.out.println("Trials       : " + TRIALS + " (mean reported after pre-loop JIT warmup)");
        System.out.println("=========================================================================\n");

        List<String> csvLines = new ArrayList<>();
        csvLines.add("experiment,data_size,chosen_structure_ms,alternative_ms,speedup_x,notes");

        // Experiment 1: BST Search vs Linear Search (1,000 random queries)
        System.out.println("EXPERIMENT 1: Tree Search (1,000 lookups) -- ParkedVehicleBST vs ArrayList Linear Scan");
        System.out.printf("%-12s %-18s %-18s %-12s %-12s%n",
                "Data Size", "BST Search (ms)", "Linear Scan (ms)", "Speedup", "BST Height");
        System.out.println("-------------------------------------------------------------------------");

        for (int n : SIZES) {
            List<VehicleRecord> records = generateShuffledRecords(n, seedTemplates, new Random(SEED + n));
            ParkedVehicleBST bst = new ParkedVehicleBST();
            List<VehicleRecord> list = new ArrayList<>(n);
            for (VehicleRecord v : records) {
                bst.insert(v);
                list.add(v);
            }

            List<String> queryPlates = pickQueryPlates(records, SEARCH_QUERIES, new Random(SEED + 999 + n));

            long bstTotalNs = 0;
            long linearTotalNs = 0;
            int guardSum = 0;

            for (int t = 0; t < TRIALS; t++) {
                long t0 = System.nanoTime();
                guardSum += runBstSearch(bst, queryPlates);
                long t1 = System.nanoTime();
                bstTotalNs += (t1 - t0);

                long t2 = System.nanoTime();
                guardSum += runLinearSearch(list, queryPlates);
                long t3 = System.nanoTime();
                linearTotalNs += (t3 - t2);
            }

            if (guardSum == 0) {
                throw new IllegalStateException("Benchmark queries unexpectedly returned zero matches.");
            }

            double bstMs = (bstTotalNs / (double) TRIALS) / 1_000_000.0;
            double linearMs = (linearTotalNs / (double) TRIALS) / 1_000_000.0;
            double speedup = linearMs / Math.max(bstMs, 0.0001);
            int height = bst.getHeight();

            System.out.printf("%-12d %-18.4f %-18.4f %-12s %-12d%n",
                    n, bstMs, linearMs, String.format("%.2fx", speedup), height);
            csvLines.add(String.format("BST_vs_LinearSearch,%d,%.4f,%.4f,%.2f,height=%d;queries=%d",
                    n, bstMs, linearMs, speedup, height, SEARCH_QUERIES));
        }

        // Experiment 2: Pure FIFO Dequeue (pre-populated BEFORE timing)
        System.out.println("\nEXPERIMENT 2: Pure FIFO Dequeue (N ops) -- WaitingGateQueue vs ArrayList.remove(0)");
        System.out.printf("%-12s %-20s %-20s %-12s%n",
                "Data Size", "Circular Queue (ms)", "ArrayList.rem(0)(ms)", "Speedup");
        System.out.println("-------------------------------------------------------------------------");

        for (int n : SIZES) {
            List<VehicleRecord> records = generateShuffledRecords(n, seedTemplates, new Random(SEED + 2000 + n));

            long qTotalNs = 0;
            long listTotalNs = 0;
            int guardSum = 0;

            int qTrials = (n == 100_000) ? 3 : TRIALS;
            for (int t = 0; t < qTrials; t++) {
                // Pre-populate BEFORE starting timers so we measure pure dequeue vs remove(0)
                WaitingGateQueue q = new WaitingGateQueue(n);
                for (VehicleRecord v : records) {
                    q.enqueue(v);
                }
                long t0 = System.nanoTime();
                guardSum += runQueueDequeueOnly(q);
                long t1 = System.nanoTime();
                qTotalNs += (t1 - t0);

                ArrayList<VehicleRecord> list = new ArrayList<>(records);
                long t2 = System.nanoTime();
                guardSum += runArrayListRemove0Only(list);
                long t3 = System.nanoTime();
                listTotalNs += (t3 - t2);
            }

            if (guardSum == 0) {
                throw new IllegalStateException("Queue benchmark unexpectedly dequeued zero items.");
            }

            double qMs = (qTotalNs / (double) qTrials) / 1_000_000.0;
            double listMs = (listTotalNs / (double) qTrials) / 1_000_000.0;
            double speedup = listMs / Math.max(qMs, 0.0001);

            System.out.printf("%-12d %-20.4f %-20.4f %-12s%n",
                    n, qMs, listMs, String.format("%.2fx", speedup));
            csvLines.add(String.format("CircularQueue_vs_ArrayListRemove0,%d,%.4f,%.4f,%.2f,trials=%d",
                    n, qMs, listMs, speedup, qTrials));
        }

        try (BufferedWriter writer = Files.newBufferedWriter(OUTPUT_CSV, StandardCharsets.UTF_8)) {
            for (String line : csvLines) {
                writer.write(line);
                writer.newLine();
            }
        }
        System.out.println("\nResults saved to: " + OUTPUT_CSV.toAbsolutePath());
    }

    private static void warmUpJvm(List<String[]> seedTemplates) {
        List<VehicleRecord> warmRecords = generateShuffledRecords(2_000, seedTemplates, new Random(7L));
        ParkedVehicleBST warmBst = new ParkedVehicleBST();
        List<VehicleRecord> warmList = new ArrayList<>(warmRecords);
        for (VehicleRecord v : warmRecords) {
            warmBst.insert(v);
        }
        List<String> warmQueries = pickQueryPlates(warmRecords, SEARCH_QUERIES, new Random(13L));

        int sink = 0;
        for (int i = 0; i < 40; i++) {
            sink += runBstSearch(warmBst, warmQueries);
            sink += runLinearSearch(warmList, warmQueries);
        }
        for (int i = 0; i < 20; i++) {
            WaitingGateQueue q = new WaitingGateQueue(warmRecords.size());
            for (VehicleRecord v : warmRecords) {
                q.enqueue(v);
            }
            sink += runQueueDequeueOnly(q);
            sink += runArrayListRemove0Only(new ArrayList<>(warmRecords));
        }
        if (sink == 0) {
            throw new IllegalStateException("JVM warmup produced unexpected zero count.");
        }
    }

    private static int runBstSearch(ParkedVehicleBST bst, List<String> queries) {
        int found = 0;
        for (String plate : queries) {
            if (bst.search(plate) != null) {
                found++;
            }
        }
        return found;
    }

    private static int runLinearSearch(List<VehicleRecord> list, List<String> queries) {
        int found = 0;
        for (String plate : queries) {
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getPlateNumber().equals(plate)) {
                    found++;
                    break;
                }
            }
        }
        return found;
    }

    private static int runQueueDequeueOnly(WaitingGateQueue q) {
        int count = 0;
        while (!q.isEmpty()) {
            if (q.dequeue() != null) {
                count++;
            }
        }
        return count;
    }

    private static int runArrayListRemove0Only(ArrayList<VehicleRecord> list) {
        int count = 0;
        while (!list.isEmpty()) {
            if (list.remove(0) != null) {
                count++;
            }
        }
        return count;
    }

    private static List<VehicleRecord> generateShuffledRecords(int count, List<String[]> seeds, Random rng) {
        List<VehicleRecord> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String[] seed = seeds.get(i % seeds.size());
            String plate = String.format("V%06d", i + 1);
            out.add(new VehicleRecord(plate, seed[1], seed[2], seed[3], 8 * 60 + (i % 360)));
        }
        Collections.shuffle(out, rng);
        return out;
    }

    private static List<String> pickQueryPlates(List<VehicleRecord> records, int queryCount, Random rng) {
        List<String> queries = new ArrayList<>(queryCount);
        int n = records.size();
        for (int i = 0; i < queryCount; i++) {
            queries.add(records.get(rng.nextInt(n)).getPlateNumber());
        }
        return queries;
    }

    private static List<String[]> loadSeedTemplates(Path path) throws IOException {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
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
                String[] parts = trimmed.split(",", -1);
                if (parts.length == 5) {
                    rows.add(parts);
                }
            }
        }
        return rows;
    }
}
