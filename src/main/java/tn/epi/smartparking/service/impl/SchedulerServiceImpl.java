package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.service.AnalyticsService;
import tn.epi.smartparking.service.ReservationService;
import tn.epi.smartparking.service.SchedulerService;
import tn.epi.smartparking.simulation.SimulatedClock;

import java.time.LocalDateTime;

/**
 * Default implementation of {@link SchedulerService}.
 */
public class SchedulerServiceImpl implements SchedulerService {

    private final SimulatedClock clock;
    private final ReservationService reservationService;
    private final AnalyticsService analyticsService;

    public SchedulerServiceImpl(SimulatedClock clock, ReservationService reservationService,
                                AnalyticsService analyticsService) {
        this.clock = clock;
        this.reservationService = reservationService;
        this.analyticsService = analyticsService;
    }

    @Override
    public void advanceTime(int minutes) {
        if (minutes < 1 || minutes > 1440) {
            throw new IllegalArgumentException("Minutes must be between 1 and 1440");
        }
        // Minute by minute, so a job is never skipped (e.g. a reminder when jumping one hour ahead)
        for (int i = 0; i < minutes; i++) {
            clock.advanceMinutes(1);
            runJobs(clock.now());
        }
    }

    private void runJobs(LocalDateTime now) {
        reservationService.sendReminders(now);
        reservationService.expireOverdue(now);
        if (now.getMinute() == 0) {
            analyticsService.recordSnapshot(now);
        }
    }
}
