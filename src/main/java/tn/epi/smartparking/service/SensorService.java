package tn.epi.smartparking.service;

import tn.epi.smartparking.model.SensorEvent;

/**
 * M3 - Service that applies sensor events to the live map of the car park.
 */
public interface SensorService {

    /** Applies one sensor event to its spot (F3.1, F3.3) and alerts the agents if needed (F8.2). */
    void handle(SensorEvent event);
}
