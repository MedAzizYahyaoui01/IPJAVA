package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.simulation.SensorSimulator;
import tn.epi.smartparking.simulation.SimulatedClock;

import java.util.Scanner;

/**
 * Menu of the sensor simulator: we play the spot sensors by hand (F3.1, F3.3).
 */
public class SimulatorController extends MenuController {

    private final SensorSimulator sensorSimulator;
    private final ParkingService parkingService;
    private final SimulatedClock clock;

    public SimulatorController(Scanner scanner, SensorSimulator sensorSimulator,
                               ParkingService parkingService, SimulatedClock clock) {
        super(scanner);
        this.sensorSimulator = sensorSimulator;
        this.parkingService = parkingService;
        this.clock = clock;
    }

    public void run() {
        loop();
    }

    @Override
    protected void printMenu() {
        System.out.println("""

                ==== Sensor simulator (time %s) ====
                1. A car arrives on a spot
                2. A car leaves a spot
                3. A sensor stops working
                4. Live map
                0. Back""".formatted(clock.now().toLocalTime()));
    }

    @Override
    protected boolean handle(String choice) {
        switch (choice) {
            case "1" -> {
                String spotId = readLine("Spot id: ");
                report(spotId, sensorSimulator.carArrives(spotId));
            }
            case "2" -> {
                String spotId = readLine("Spot id: ");
                report(spotId, sensorSimulator.carLeaves(spotId));
            }
            case "3" -> {
                String spotId = readLine("Spot id: ");
                report(spotId, sensorSimulator.sensorFails(spotId));
            }
            case "4" -> ConsoleView.printLiveMap(parkingService.findAllSpots());
            default -> {
                return false;
            }
        }
        return true;
    }

    private void report(String spotId, boolean applied) {
        ParkingSpot spot = parkingService.findSpot(spotId);
        if (applied) {
            System.out.println("Spot " + spot.getId() + " is now " + spot.getStatus() + ".");
        } else {
            System.out.println("Ignored: spot " + spot.getId() + " is " + spot.getStatus()
                    + ", this sensor event does not change it.");
        }
    }
}
