package tn.epi.smartparking.model;

/** M2/M3 - The four states of a spot (section 6.3 of the report). */
public enum SpotStatus {
    FREE, RESERVED, OCCUPIED, OUT_OF_SERVICE;

    /**
     * The moves allowed by the table of section 6.3.
     * The switch has no default: the compiler checks that every state is handled.
     */
    public boolean canMoveTo(SpotStatus next) {
        return switch (this) {
            case FREE -> next == RESERVED || next == OCCUPIED || next == OUT_OF_SERVICE;
            case RESERVED -> next == OCCUPIED || next == FREE || next == OUT_OF_SERVICE;
            case OCCUPIED -> next == FREE || next == OUT_OF_SERVICE;
            case OUT_OF_SERVICE -> next == FREE;
        };
    }
}
