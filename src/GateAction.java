/*
 * SKJ2023 Data Structures Group Mini-Project (CLO3)
 * Topic T15: Faculty Car Park Guard Post (Parking Entry & Exit System)
 * Group 10 - Author (Slot 1 - Stack / Undo Twist):
 * Nur Insyirah binti Jalalluddin (1250799)
 */

/**
 * Immutable snapshot of a single gate operation pushed onto GateUndoStack.
 * Defensive copies prevent later edits from corrupting rollback history.
 */
public class GateAction {
    public enum Type {
        ENTRY_PARKED,
        EXIT_OR_DELETE,
        EDIT
    }

    private final Type type;
    private final VehicleRecord targetRecord;
    private final VehicleRecord previousRecord;
    private final VehicleRecord autoAdmittedVehicle;
    private final int timestampMinute;
    private final String description;

    public GateAction(Type type, VehicleRecord targetRecord, VehicleRecord previousRecord,
                      VehicleRecord autoAdmittedVehicle, int timestampMinute, String description) {
        if (type == null || targetRecord == null) {
            throw new IllegalArgumentException("GateAction type and targetRecord cannot be null.");
        }
        this.type = type;
        this.targetRecord = targetRecord.copy();
        this.previousRecord = previousRecord == null ? null : previousRecord.copy();
        this.autoAdmittedVehicle = autoAdmittedVehicle == null ? null : autoAdmittedVehicle.copy();
        this.timestampMinute = timestampMinute;
        this.description = description == null ? "" : description;
    }

    public Type getType() {
        return type;
    }

    public VehicleRecord getTargetRecord() {
        return targetRecord.copy();
    }

    public VehicleRecord getPreviousRecord() {
        return previousRecord == null ? null : previousRecord.copy();
    }

    public VehicleRecord getAutoAdmittedVehicle() {
        return autoAdmittedVehicle == null ? null : autoAdmittedVehicle.copy();
    }

    public int getTimestampMinute() {
        return timestampMinute;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        String base = type.name() + "(" + targetRecord.getPlateNumber() + ") @ "
                + VehicleRecord.formatTime(timestampMinute);
        if (autoAdmittedVehicle != null) {
            return base + " [admitted " + autoAdmittedVehicle.getPlateNumber() + "]";
        }
        return base;
    }
}
