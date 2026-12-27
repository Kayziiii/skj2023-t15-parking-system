/*
 * SKJ2023 Data Structures Group Mini-Project (CLO3)
 * Topic T15: Faculty Car Park Guard Post (Parking Entry & Exit System)
 * Group 10 - Author (Slot 3 - Tree/BST & Model):
 * Muhammad Farid Naufal bin Fadhlullah (1250493)
 */

import java.util.regex.Pattern;

/**
 * Represents a single vehicle record registered at the faculty car park guard post.
 * The normalized plate number serves as the unique key for ParkedVehicleBST.
 */
public class VehicleRecord {
    public static final int OVERSTAY_LIMIT_MINUTES = 60;
    public static final int OVERSTAY_FINE_RM = 50;

    private static final Pattern PLATE_PATTERN = Pattern.compile("^[A-Z0-9]{2,12}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+\\-\\s()]{7,18}$");

    private final String plateNumber;
    private String driverName;
    private String phoneNumber;
    private String facultyBlock;
    private int entryMinute; // Minutes since 00:00 (e.g. 10:30 -> 630)

    public VehicleRecord(String plateNumber, String driverName, String phoneNumber,
                         String facultyBlock, int entryMinute) {
        String normalized = normalizePlate(plateNumber);
        if (!isValidPlate(normalized)) {
            throw new IllegalArgumentException("Invalid plate number: " + plateNumber);
        }
        if (driverName == null || driverName.trim().isEmpty()) {
            throw new IllegalArgumentException("Driver name cannot be blank.");
        }
        if (!isValidPhone(phoneNumber)) {
            throw new IllegalArgumentException("Invalid phone number: " + phoneNumber + " (use 7-18 digits/+-()/space).");
        }
        if (facultyBlock == null || facultyBlock.trim().isEmpty()) {
            throw new IllegalArgumentException("Faculty block / purpose cannot be blank.");
        }
        if (entryMinute < 0 || entryMinute >= 24 * 60) {
            throw new IllegalArgumentException("Entry minute out of range (0-1439): " + entryMinute);
        }

        this.plateNumber = normalized;
        this.driverName = driverName.trim();
        this.phoneNumber = phoneNumber.trim();
        this.facultyBlock = facultyBlock.trim();
        this.entryMinute = entryMinute;
    }

    /** Time: O(L), Space: O(L) where L is plate string length. */
    public static String normalizePlate(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().toUpperCase().replaceAll("\\s+", "");
    }

    /** Time: O(L), Space: O(1). Validates alphanumeric plates between 2 and 12 characters. */
    public static boolean isValidPlate(String normalizedPlate) {
        return normalizedPlate != null && PLATE_PATTERN.matcher(normalizedPlate).matches();
    }

    /** Time: O(L), Space: O(1). Validates phone format and requires at least 7 digits. */
    public static boolean isValidPhone(String phone) {
        if (phone == null) {
            return false;
        }
        String trimmed = phone.trim();
        if (!PHONE_PATTERN.matcher(trimmed).matches()) {
            return false;
        }
        int digits = 0;
        for (int i = 0; i < trimmed.length(); i++) {
            if (Character.isDigit(trimmed.charAt(i))) {
                digits++;
            }
        }
        return digits >= 7;
    }

    /** Time: O(1), Space: O(1). Parses "HH:MM" into minutes since midnight. */
    public static int parseTime(String hhmm) {
        if (hhmm == null) {
            throw new IllegalArgumentException("Time cannot be null.");
        }
        String[] parts = hhmm.trim().split(":");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Time must be HH:MM: " + hhmm);
        }
        int hour = Integer.parseInt(parts[0].trim());
        int min = Integer.parseInt(parts[1].trim());
        if (hour < 0 || hour > 23 || min < 0 || min > 59) {
            throw new IllegalArgumentException("Invalid time value: " + hhmm);
        }
        return hour * 60 + min;
    }

    /** Time: O(1), Space: O(1). Formats minutes since midnight into "HH:MM". */
    public static String formatTime(int minutes) {
        int clamped = Math.max(0, Math.min(23 * 60 + 59, minutes));
        int h = clamped / 60;
        int m = clamped % 60;
        return String.format("%02d:%02d", h, m);
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        if (driverName == null || driverName.trim().isEmpty()) {
            throw new IllegalArgumentException("Driver name cannot be blank.");
        }
        this.driverName = driverName.trim();
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        if (!isValidPhone(phoneNumber)) {
            throw new IllegalArgumentException("Invalid phone number: " + phoneNumber + " (use 7-18 digits/+-()/space).");
        }
        this.phoneNumber = phoneNumber.trim();
    }

    public String getFacultyBlock() {
        return facultyBlock;
    }

    public void setFacultyBlock(String facultyBlock) {
        if (facultyBlock == null || facultyBlock.trim().isEmpty()) {
            throw new IllegalArgumentException("Faculty block / purpose cannot be blank.");
        }
        this.facultyBlock = facultyBlock.trim();
    }

    public int getEntryMinute() {
        return entryMinute;
    }

    public void setEntryMinute(int entryMinute) {
        if (entryMinute < 0 || entryMinute >= 24 * 60) {
            throw new IllegalArgumentException("Entry minute out of range (0-1439): " + entryMinute);
        }
        this.entryMinute = entryMinute;
    }

    public String getEntryTimeFormatted() {
        return formatTime(entryMinute);
    }

    /** Time: O(1), Space: O(1). */
    public int getParkedDuration(int currentMinute) {
        return Math.max(0, currentMinute - entryMinute);
    }

    /** Time: O(1), Space: O(1). Overstay strictly exceeds 60 minutes. */
    public boolean isOverstay(int currentMinute) {
        return getParkedDuration(currentMinute) > OVERSTAY_LIMIT_MINUTES;
    }

    /** Time: O(1), Space: O(1). Returns RM50 fine if overstay, else RM0. */
    public int getFineRM(int currentMinute) {
        return isOverstay(currentMinute) ? OVERSTAY_FINE_RM : 0;
    }

    /** Time: O(1), Space: O(1). */
    public String getStatusText(int currentMinute) {
        int duration = getParkedDuration(currentMinute);
        if (duration > OVERSTAY_LIMIT_MINUTES) {
            return "OVERSTAY +" + (duration - OVERSTAY_LIMIT_MINUTES) + " min";
        }
        return (OVERSTAY_LIMIT_MINUTES - duration) + " min left";
    }

    /** Creates a defensive deep copy so undo snapshots cannot be mutated by later edits. */
    public VehicleRecord copy() {
        return new VehicleRecord(plateNumber, driverName, phoneNumber, facultyBlock, entryMinute);
    }

    @Override
    public String toString() {
        return plateNumber + " (" + driverName + " - " + facultyBlock + " @ " + getEntryTimeFormatted() + ")";
    }
}
