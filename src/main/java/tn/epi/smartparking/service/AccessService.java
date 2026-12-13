package tn.epi.smartparking.service;

import tn.epi.smartparking.model.ParkingSession;
import tn.epi.smartparking.model.PaymentMethod;
import tn.epi.smartparking.model.User;

import java.time.LocalDateTime;

/**
 * M5 - Service for the entry and exit barriers (workflow 6.1).
 */
public interface AccessService {

    /**
     * The camera read a plate at the entry (F5.1, F5.2). A known plate opens a session "S...",
     * an unknown one gets a visitor ticket "T...". The car is sent to its reserved spot if it arrives
     * within 15 minutes of the start, otherwise to the first free standard spot.
     *
     * @throws IllegalStateException if this plate is already inside, or no standard spot is free.
     */
    ParkingSession.Active enter(String plate, LocalDateTime now);

    /**
     * The fee for the car at the exit, shown before the payment (F6.1).
     *
     * @throws IllegalStateException if this plate is not inside.
     */
    double computeExitFee(String plate, LocalDateTime now);

    /**
     * The camera read a plate at the exit (F5.3): the fee is paid first, then the session closes,
     * the barrier opens and a registered driver gets the invoice (F6.3).
     *
     * @param payment can be null when the fee is 0 (stay shorter than the free minutes).
     * @throws IllegalStateException    if this plate is not inside.
     * @throws IllegalArgumentException if the payment is refused (not enough cash, a wallet that is not
     *                                  the plate owner's): the session stays open.
     */
    ParkingSession.Closed exit(String plate, PaymentMethod payment, LocalDateTime now);

    /** An agent opens a barrier by hand, e.g. the camera cannot read a plate (F5.4). The agents are told. */
    void openBarrierManually(User agent, String reason);

    /** How many vehicles are inside. */
    int vehiclesInside();
}
