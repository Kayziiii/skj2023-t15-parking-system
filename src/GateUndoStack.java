/*
 * SKJ2023 Data Structures Group Mini-Project (CLO3)
 * Topic T15: Faculty Car Park Guard Post (Parking Entry & Exit System)
 * Group 10 - Author (Slot 1 - Stack / Undo Twist):
 * Nur Insyirah binti Jalalluddin (1250799)
 */

import java.util.ArrayList;
import java.util.List;

/**
 * Custom singly-linked-node LIFO Stack storing gate actions for multi-step Undo.
 * Addresses the T15 twist: wrong entries, exits, and edits at the gate can be undone.
 */
public class GateUndoStack {

    private static class Node {
        GateAction data;
        Node next;

        Node(GateAction data, Node next) {
            this.data = data;
            this.next = next;
        }
    }

    private Node top;
    private int size;

    public GateUndoStack() {
        this.top = null;
        this.size = 0;
    }

    /**
     * Pushes a gate action onto the top of the stack.
     * Time Complexity: O(1) | Space Complexity: O(1)
     */
    public void push(GateAction action) {
        if (action == null) {
            throw new IllegalArgumentException("Cannot push null GateAction onto stack.");
        }
        top = new Node(action, top);
        size++;
    }

    /**
     * Removes and returns the most recent gate action, or null if the stack is empty.
     * Time Complexity: O(1) | Space Complexity: O(1)
     */
    public GateAction pop() {
        if (isEmpty()) {
            return null;
        }
        GateAction removed = top.data;
        top = top.next;
        size--;
        return removed;
    }

    /**
     * Returns the most recent gate action without removing it, or null if empty.
     * Time Complexity: O(1) | Space Complexity: O(1)
     */
    public GateAction peek() {
        return isEmpty() ? null : top.data;
    }

    /**
     * Checks whether the stack has no actions.
     * Time Complexity: O(1) | Space Complexity: O(1)
     */
    public boolean isEmpty() {
        return top == null;
    }

    /**
     * Returns the number of undoable actions stored.
     * Time Complexity: O(1) | Space Complexity: O(1)
     */
    public int size() {
        return size;
    }

    /**
     * Clears all stored undo history.
     * Time Complexity: O(1) | Space Complexity: O(1)
     */
    public void clear() {
        top = null;
        size = 0;
    }

    /**
     * Returns a snapshot list ordered from TOP (most recent) to BOTTOM (oldest).
     * Time Complexity: O(k) where k is stack size | Space Complexity: O(k)
     */
    public List<GateAction> toList() {
        List<GateAction> items = new ArrayList<>(size);
        Node current = top;
        while (current != null) {
            items.add(current.data);
            current = current.next;
        }
        return items;
    }
}
