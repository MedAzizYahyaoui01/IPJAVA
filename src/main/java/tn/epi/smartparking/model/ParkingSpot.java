package tn.epi.smartparking.model;

/**
 * M2 - One parking spot. A class and not a record, because its status changes over time.
 * The status can only change through {@link #changeStatus}, which follows section 6.3.
 */
public class ParkingSpot {

    private final String id;      // e.g. "L1-A-03" = level 1, zone A, number 3
    private final int level;
    private final String zone;
    private final int number;
    private final SpotType type;
    private SpotStatus status = SpotStatus.FREE;

    public ParkingSpot(int level, String zone, int number, SpotType type) {
        if (level < 0 || level > 9) {
            throw new IllegalArgumentException("Level must be between 0 and 9");
        }
        if (zone == null || !zone.trim().matches("[A-Za-z]")) {
            throw new IllegalArgumentException("Zone must be one letter");
        }
        if (number < 1 || number > 99) {
            throw new IllegalArgumentException("Spot number must be between 1 and 99");
        }
        if (type == null) {
            throw new IllegalArgumentException("Spot type is required");
        }
        this.level = level;
        this.zone = zone.trim().toUpperCase();
        this.number = number;
        this.type = type;
        this.id = "L%d-%s-%02d".formatted(level, this.zone, number);
    }

    public String getId()         { return id; }
    public int getLevel()         { return level; }
    public String getZone()       { return zone; }
    public int getNumber()        { return number; }
    public SpotType getType()     { return type; }
    public SpotStatus getStatus() { return status; }

    /** The level and zone of the spot, e.g. "L1-A". */
    public String getZoneId() {
        return "L" + level + "-" + zone;
    }

    public boolean isFree() {
        return status == SpotStatus.FREE;
    }

    /**
     * Moves the spot to a new state, if section 6.3 allows it.
     *
     * @throws IllegalStateException if the move is not allowed from the current state.
     */
    public void changeStatus(SpotStatus next) {
        if (status == next) {
            throw new IllegalStateException("Spot " + id + " is already " + status);
        }
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Spot " + id + " cannot go from " + status + " to " + next);
        }
        this.status = next;
    }

    @Override
    public String toString() {
        return "%s [%s, level %d, zone %s] %s".formatted(id, type, level, zone, status);
    }
}
