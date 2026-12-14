package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.Notification;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.simulation.SimulatedClock;

import java.util.ArrayList;
import java.util.List;

/**
 * Default implementation of {@link NotificationService}: prints to the console and keeps the list
 * in memory. The time of each message comes from the simulated clock.
 */
public class NotificationServiceImpl implements NotificationService {

    private final SimulatedClock clock;
    private final List<Notification> notifications = new ArrayList<>();

    public NotificationServiceImpl(SimulatedClock clock) {
        this.clock = clock;
    }

    @Override
    public void notifyDriver(String email, String message) {
        send(new Notification(clock.now(), email, message));
    }

    @Override
    public void alertAgents(String message) {
        send(new Notification(clock.now(), Notification.AGENTS, message));
    }

    @Override
    public List<Notification> findAllNotifications() {
        return List.copyOf(notifications);
    }

    @Override
    public List<Notification> findAgentAlerts() {
        return notifications.stream().filter(Notification::isAgentAlert).toList();
    }

    @Override
    public List<Notification> findMessagesOf(String email) {
        return notifications.stream().filter(n -> n.to().equalsIgnoreCase(email)).toList();
    }

    private void send(Notification notification) {
        notifications.add(notification);
        System.out.println("  >> " + notification);      // a real system would send an email or an SMS
    }
}
