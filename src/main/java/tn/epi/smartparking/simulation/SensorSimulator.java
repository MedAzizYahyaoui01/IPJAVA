package tn.epi.smartparking.simulation;

import tn.epi.smartparking.model.SensorEvent;
import tn.epi.smartparking.service.SensorService;

/**
 * Stands in for the real spot sensors (spec section 1): it creates the same events a sensor would
 * send, at the time of the clock, and gives them to the sensor service.
 */
public class SensorSimulator {

    private final SensorService sensorService;
    private final SimulatedClock clock;

    public SensorSimulator(SensorService sensorService, SimulatedClock clock) {
        this.sensorService = sensorService;
        this.clock = clock;
    }

    /** @return false if the event was ignored (see {@link SensorService#handle}). */
    public boolean carArrives(String spotId) {
        return sensorService.handle(new SensorEvent.CarDetected(spotId, clock.now()));
    }

    public boolean carLeaves(String spotId) {
        return sensorService.handle(new SensorEvent.CarLeft(spotId, clock.now()));
    }

    public boolean sensorFails(String spotId) {
        return sensorService.handle(new SensorEvent.SensorFault(spotId, clock.now(), "no signal"));
    }
}
