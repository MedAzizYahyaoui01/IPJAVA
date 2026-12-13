package tn.epi.smartparking.model;

import java.time.LocalDateTime;

/** M7 - One measure of the car park occupancy at one moment. */
public record Snapshot(LocalDateTime at, double occupancyRate) {}
