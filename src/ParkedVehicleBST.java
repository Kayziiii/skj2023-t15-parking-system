/*
 * SKJ2023 Data Structures Group Mini-Project (CLO3)
 * Topic T15: Faculty Car Park Guard Post (Parking Entry & Exit System)
 * Group 10 - Author (Slot 3 - Tree/BST & Model):
 * Muhammad Farid Naufal bin Fadhlullah (1250493)
 */

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Queue;

/**
 * Custom node-based Binary Search Tree keyed by normalized vehicle plate number.
 * Insert and search are iterative to avoid StackOverflowError on 100k+ benchmarks.
 */
public class ParkedVehicleBST {

    private static class Node {
        VehicleRecord data;
        Node left;
        Node right;

        Node(VehicleRecord data) {
            this.data = data;
        }
    }

    private Node root;
    private int size;

    public ParkedVehicleBST() {
        this.root = null;
        this.size = 0;
    }

    /**
     * Inserts a vehicle record iteratively ordered by plate number.
     * Rejects null records and duplicate plate numbers.
     * Time Complexity: O(log n) average, O(n) worst (skewed tree) | Space Complexity: O(1)
     */
    public boolean insert(VehicleRecord vehicle) {
        if (vehicle == null) {
            return false;
        }
        String key = vehicle.getPlateNumber();
        if (root == null) {
            root = new Node(vehicle);
            size++;
            return true;
        }

        Node current = root;
        while (true) {
            int cmp = key.compareTo(current.data.getPlateNumber());
            if (cmp == 0) {
                return false; // Duplicate plate rejected
            } else if (cmp < 0) {
                if (current.left == null) {
                    current.left = new Node(vehicle);
                    size++;
                    return true;
                }
                current = current.left;
            } else {
                if (current.right == null) {
                    current.right = new Node(vehicle);
                    size++;
                    return true;
                }
                current = current.right;
            }
        }
    }

    /**
     * Searches for a parked vehicle iteratively by plate number.
     * Time Complexity: O(log n) average, O(n) worst | Space Complexity: O(1)
     */
    public VehicleRecord search(String plateNumber) {
        String key = VehicleRecord.normalizePlate(plateNumber);
        if (key.isEmpty()) {
            return null;
        }

        Node current = root;
        while (current != null) {
            int cmp = key.compareTo(current.data.getPlateNumber());
            if (cmp == 0) {
                return current.data;
            } else if (cmp < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return null;
    }

    /**
     * Deletes a vehicle by plate number and returns the removed record (or null if missing).
     * Explicitly handles all 3 BST deletion cases:
     *   Case 1: Leaf node (0 children) -> unlink directly.
     *   Case 2: One child (left or right) -> promote single child.
     *   Case 3: Two children -> replace with in-order successor (min of right subtree).
     * Time Complexity: O(log n) average, O(n) worst | Space Complexity: O(h) recursion / O(1) iterative
     */
    public VehicleRecord delete(String plateNumber) {
        String key = VehicleRecord.normalizePlate(plateNumber);
        if (key.isEmpty() || root == null) {
            return null;
        }

        Node parent = null;
        Node current = root;

        while (current != null) {
            int cmp = key.compareTo(current.data.getPlateNumber());
            if (cmp == 0) {
                break;
            }
            parent = current;
            current = (cmp < 0) ? current.left : current.right;
        }

        if (current == null) {
            return null; // Not found
        }

        VehicleRecord removed = current.data;

        // Case 3: Two children -> find in-order successor (leftmost node in right subtree)
        if (current.left != null && current.right != null) {
            Node succParent = current;
            Node successor = current.right;
            while (successor.left != null) {
                succParent = successor;
                successor = successor.left;
            }
            current.data = successor.data;
            // Now delete successor node (guaranteed to have at most 1 child: right)
            if (succParent.left == successor) {
                succParent.left = successor.right;
            } else {
                succParent.right = successor.right;
            }
        } else {
            // Case 1 (0 children -> replacement is null) & Case 2 (1 child -> non-null child)
            Node replacement = (current.left != null) ? current.left : current.right;
            if (parent == null) {
                root = replacement;
            } else if (parent.left == current) {
                parent.left = replacement;
            } else {
                parent.right = replacement;
            }
        }

        size--;
        return removed;
    }

    /**
     * Returns all parked vehicles sorted ascending by plate number using iterative in-order traversal.
     * Time Complexity: O(n) | Space Complexity: O(n)
     */
    public List<VehicleRecord> inOrderTraversal() {
        List<VehicleRecord> result = new ArrayList<>(size);
        Deque<Node> stack = new ArrayDeque<>();
        Node current = root;

        while (current != null || !stack.isEmpty()) {
            while (current != null) {
                stack.push(current);
                current = current.left;
            }
            current = stack.pop();
            result.add(current.data);
            current = current.right;
        }
        return result;
    }

    /**
     * Scans parked vehicles in sorted plate order and returns those exceeding 60 minutes.
     * Time Complexity: O(n) | Space Complexity: O(k) where k is number of overstay vehicles
     */
    public List<VehicleRecord> findOverstays(int currentMinute) {
        List<VehicleRecord> overstays = new ArrayList<>();
        for (VehicleRecord record : inOrderTraversal()) {
            if (record.isOverstay(currentMinute)) {
                overstays.add(record);
            }
        }
        return overstays;
    }

    /**
     * Computes tree height iteratively using BFS level traversal (safe for large trees).
     * An empty tree has height 0; a single-node tree has height 1.
     * Time Complexity: O(n) | Space Complexity: O(w) where w is max width of tree
     */
    public int getHeight() {
        if (root == null) {
            return 0;
        }
        Queue<Node> queue = new ArrayDeque<>();
        queue.offer(root);
        int height = 0;

        while (!queue.isEmpty()) {
            int levelCount = queue.size();
            for (int i = 0; i < levelCount; i++) {
                Node node = queue.poll();
                if (node.left != null) {
                    queue.offer(node.left);
                }
                if (node.right != null) {
                    queue.offer(node.right);
                }
            }
            height++;
        }
        return height;
    }

    /** Time Complexity: O(1) | Space Complexity: O(1) */
    public int size() {
        return size;
    }

    /** Time Complexity: O(1) | Space Complexity: O(1) */
    public boolean isEmpty() {
        return root == null;
    }

    /** Time Complexity: O(1) | Space Complexity: O(1) */
    public void clear() {
        root = null;
        size = 0;
    }

    /** Returns the root plate number (useful for HandTraceVerifier output), or null if empty. */
    public String getRootPlate() {
        return root == null ? null : root.data.getPlateNumber();
    }
}
