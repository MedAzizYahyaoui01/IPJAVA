package tn.epi.smartparking.simulation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import tn.epi.smartparking.model.SensorEvent;
import tn.epi.smartparking.service.SensorService;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SensorSimulatorTest {

    private final LocalDateTime start = LocalDateTime.of(2026, 10, 26, 9, 0);

    @Mock
    private SensorService sensorService;

    private SensorSimulator sensorSimulator;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
        sensorSimulator = new SensorSimulator(sensorService, new SimulatedClock(start));
    }

    @Test
    void carArrives_shouldSendACarDetectedEvent_atTheTimeOfTheClock() {
        // Arrange: records have equals(), so Mockito can compare the event we expect
        SensorEvent expected = new SensorEvent.CarDetected("L1-A-04", start);
        when(sensorService.handle(expected)).thenReturn(true);

        // Act
        boolean applied = sensorSimulator.carArrives("L1-A-04");

        // Assert
        assertThat(applied).isTrue();
        verify(sensorService).handle(expected);
    }
}
