package tn.epi.smartparking.model;

import java.time.LocalDateTime;

/**
 * M5 - One stay in the car park, from entry to exit (workflow 6.1).
 * Sealed so a session is either Active or Closed, nothing else.
 */
public sealed interface ParkingSession {

    String ticketId();      // "S1" for a known driver, "T2" for a visitor ticket
    String plate();
    String spotId();        // the spot the car was sent to at the entry
    LocalDateTime entry();

    record Active(String ticketId, String plate, String spotId, LocalDateTime entry, boolean visitor)
            implements ParkingSession {

        /** The session once the fee is paid. */
        public Closed close(LocalDateTime exit, double fee, String payment) {
            return new Closed(ticketId, plate, spotId, entry, exit, fee, payment);
        }
    }

    /** @param payment what the payment printed, e.g. "Paid 5.25 TND by card ****1234" */
    record Closed(String ticketId, String plate, String spotId, LocalDateTime entry, LocalDateTime exit,
                  double fee, String payment) implements ParkingSession {}
}
