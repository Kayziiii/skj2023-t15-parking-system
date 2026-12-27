/*
 * SKJ2023 Data Structures Group Mini-Project (CLO3)
 * Topic T15: Faculty Car Park Guard Post (Parking Entry & Exit System)
 * Group 10 - Author (Slot 2 - Queue / Capacity Constraint):
 * Muhammad Afif Izzul bin Aziz (1252336)
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Custom fixed-capacity circular array FIFO Queue for vehicles waiting outside
 * the faculty car park barrier when all N = 10 parking slots are occupied.
 */
public class WaitingGateQueue {

    private final VehicleRecord[] buffer;
    private final int capacity;
    private int front;
    private int rear;
    private int size;

    public WaitingGateQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Queue capacity must be positive: " + capacity);
        }
        this.capacity = capacity;
        this.buffer = new VehicleRecord[capacity];
        this.front = 0;
        this.rear = 0;
        this.size = 0;
    }

    /**
     * Adds a vehicle to the rear of the waiting line.
     * Returns false when the queue is full or vehicle is null.
     * Time Complexity: O(1) | Space Complexity: O(1)
     */
    public boolean enqueue(VehicleRecord vehicle) {
        if (vehicle == null || isFull()) {
            return false;
        }
        buffer[rear] = vehicle;
        rear = (rear + 1) % capacity;
        size++;
        return true;
    }

    /**
     * Removes and returns the vehicle at the front of the waiting line, or null if empty.
     * Time Complexity: O(1) | Space Complexity: O(1)
     */
    public VehicleRecord dequeue() {
        if (isEmpty()) {
            return null;
        }
        VehicleRecord removed = buffer[front];
        buffer[front] = null;
        front = (front + 1) % capacity;
        size--;
        return removed;
    }

    /**
     * Places a previously auto-admitted vehicle back at the FRONT of the queue
     * during an Undo Exit rollback, preserving FIFO fairness without shifting.
     * Time Complexity: O(1) | Space Complexity: O(1)
     */
    public boolean requeueFront(VehicleRecord vehicle) {
        if (vehicle == null || isFull()) {
            return false;
        }
        front = (front - 1 + capacity) % capacity;
        buffer[front] = vehicle;
        size++;
        return true;
    }

    /**
     * Returns the front waiting vehicle without removing it, or null if empty.
     * Time Complexity: O(1) | Space Complexity: O(1)
     */
    public VehicleRecord peek() {
        return isEmpty() ? null : buffer[front];
    }

    /**
     * Checks whether the waiting queue is empty.
     * Time Complexity: O(1) | Space Complexity: O(1)
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Checks whether the waiting queue has reached its capacity limit.
     * Time Complexity: O(1) | Space Complexity: O(1)
     */
    public boolean isFull() {
        return size == capacity;
    }

    /**
     * Returns the current number of waiting vehicles.
     * Time Complexity: O(1) | Space Complexity: O(1)
     */
    public int size() {
        return size;
    }

    /**
     * Returns the maximum capacity of the waiting bay queue.
     * Time Complexity: O(1) | Space Complexity: O(1)
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Checks if a normalized plate number is currently waiting in the queue.
     * Time Complexity: O(m) where m is current queue size | Space Complexity: O(1)
     */
    public boolean containsPlate(String normalizedPlate) {
        if (normalizedPlate == null || normalizedPlate.isEmpty()) {
            return false;
        }
        for (int i = 0; i < size; i++) {
            int idx = (front + i) % capacity;
            if (buffer[idx] != null && buffer[idx].getPlateNumber().equals(normalizedPlate)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Removes all vehicles from the waiting queue.
     * Time Complexity: O(capacity) | Space Complexity: O(1)
     */
    public void clear() {
        Arrays.fill(buffer, null);
        front = 0;
        rear = 0;
        size = 0;
    }

    /**
     * Returns a snapshot list ordered from FRONT to REAR.
     * Time Complexity: O(m) where m is current queue size | Space Complexity: O(m)
     */
    public List<VehicleRecord> toList() {
        List<VehicleRecord> items = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            int idx = (front + i) % capacity;
            items.add(buffer[idx]);
        }
        return items;
    }
}
