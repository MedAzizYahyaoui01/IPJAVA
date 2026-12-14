package tn.epi.smartparking.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.epi.smartparking.model.Notification;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.simulation.SimulatedClock;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationServiceImplTest {

    private final LocalDateTime nineThirty = LocalDateTime.of(2026, 10, 26, 9, 30);
    private SimulatedClock clock;
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        clock = new SimulatedClock(nineThirty);
        notificationService = new NotificationServiceImpl(clock);
    }

    @Test
    void alertAgents_shouldBeInTheAlertList_withTheTimeOfTheClock() {
        // Act
        notificationService.alertAgents("Sensor fault on L2-A-05: no signal");
        clock.advanceMinutes(5);
        notificationService.notifyDriver("lina@mail.tn", "Reminder: spot L1-A-03 is waiting for you");

        // Assert: the driver message is not an alert
        assertThat(notificationService.findAgentAlerts()).singleElement().satisfies(alert -> {
            assertThat(alert.at()).isEqualTo(nineThirty);
            assertThat(alert).hasToString("26/10 09:30 [AGENT ALERT] Sensor fault on L2-A-05: no signal");
        });
        assertThat(notificationService.findAllNotifications()).hasSize(2);
    }

    @Test
    void findMessagesOf_shouldOnlyGiveTheMessagesOfThatDriver() {
        // Arrange
        notificationService.notifyDriver("lina@mail.tn", "Reservation #1: spot L1-A-03");
        notificationService.notifyDriver("sami@mail.tn", "Reservation #2: spot L1-B-03");
        clock.advanceMinutes(15);
        notificationService.notifyDriver("lina@mail.tn", "Reminder: spot L1-A-03 is waiting for you");

        // Act: the email is not case sensitive
        var messages = notificationService.findMessagesOf("LINA@mail.tn");

        // Assert: oldest first
        assertThat(messages).extracting(Notification::text)
                .containsExactly("Reservation #1: spot L1-A-03", "Reminder: spot L1-A-03 is waiting for you");
        assertThat(messages.get(1).at()).isEqualTo(nineThirty.plusMinutes(15));
    }
}
