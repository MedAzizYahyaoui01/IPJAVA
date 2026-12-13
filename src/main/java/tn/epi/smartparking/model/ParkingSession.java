package tn.epi.smartparking.model;

import java.time.Duration;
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
        public Closed close(LocalDateTime exit, double fee, String paidBy) {
            return new Closed(ticketId, plate, spotId, entry, exit, fee, paidBy);
        }
    }

    /**
     * A finished stay. The closed sessions are also the revenue records (M7).
     *
     * @param paidBy how the fee was paid, e.g. "card ****1234"
     */
    record Closed(String ticketId, String plate, String spotId, LocalDateTime entry, LocalDateTime exit,
                  double fee, String paidBy) implements ParkingSession {

        /** F6.3 - The invoice, printed at the pay station. Its number is the ticket id. */
        public String invoice() {
            long minutes = Duration.between(entry, exit).toMinutes();
            return """
                    ------------- INVOICE %s -------------
                    Plate:    %s
                    Spot:     %s
                    Entry:    %s %s
                    Exit:     %s %s   (%d h %02d min)
                    Amount:   %s
                    Paid by:  %s
                    --------------------------------------""".formatted(ticketId, plate, spotId,
                    entry.toLocalDate(), entry.toLocalTime(), exit.toLocalDate(), exit.toLocalTime(),
                    minutes / 60, minutes % 60, Money.format(fee), paidBy);
        }
    }
}
