package tn.epi.smartparking.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import tn.epi.smartparking.service.AnalyticsService;
import tn.epi.smartparking.service.ReservationService;
import tn.epi.smartparking.simulation.SimulatedClock;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class SchedulerServiceImplTest {

    private final LocalDateTime start = LocalDateTime.of(2026, 10, 26, 8, 58);

    @Mock
    private ReservationService reservationService;

    @Mock
    private AnalyticsService analyticsService;

    private SimulatedClock clock;
    private SchedulerServiceImpl schedulerService;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
        clock = new SimulatedClock(start);
        schedulerService = new SchedulerServiceImpl(clock, reservationService, analyticsService);
    }

    @Test
    void advanceTime_shouldRunTheJobsEveryMinute_andTakeASnapshotOnTheHour() {
        // Act: 08:58 -> 09:01
        schedulerService.advanceTime(3);

        // Assert
        assertThat(clock.now()).isEqualTo(start.plusMinutes(3));
        verify(reservationService, times(3)).sendReminders(any(LocalDateTime.class));
        verify(reservationService, times(3)).expireOverdue(any(LocalDateTime.class));
        verify(analyticsService, times(1)).recordSnapshot(any(LocalDateTime.class));
        verify(analyticsService).recordSnapshot(LocalDateTime.of(2026, 10, 26, 9, 0));
    }

    @Test
    void advanceTime_shouldThrow_whenMinutesIsZero() {
        assertThrows(IllegalArgumentException.class, () -> schedulerService.advanceTime(0));
        verify(reservationService, never()).expireOverdue(any(LocalDateTime.class));
        assertThat(clock.now()).isEqualTo(start);
    }
}
