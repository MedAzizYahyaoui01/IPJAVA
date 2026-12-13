package tn.epi.smartparking.service;

import tn.epi.smartparking.model.SensorEvent;

/**
 * M3 - Service that applies sensor events to the live map of the car park.
 */
public interface SensorService {

    /**
     * Applies one sensor event to its spot (F3.1, F3.3) and alerts the agents if needed (F8.2).
     * A sensor only reports what it sees, so some events must not change the spot:
     * an OUT_OF_SERVICE spot is closed by an agent, and a RESERVED spot is waiting for its driver.
     *
     * @return true if the spot changed, false if the event was ignored.
     * @throws IllegalArgumentException if there is no such spot.
     */
    boolean handle(SensorEvent event);
}
