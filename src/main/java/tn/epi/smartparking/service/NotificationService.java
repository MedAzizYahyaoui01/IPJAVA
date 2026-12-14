package tn.epi.smartparking.service;

import tn.epi.smartparking.model.Notification;

import java.util.List;

/**
 * M8 - Service for messages to drivers and alerts to agents. A message is printed when it is
 * sent (no real email or SMS) and kept, so it can be read again from the menus.
 */
public interface NotificationService {

    /** Sends a message to one driver: confirmation, reminder, expiry, cancellation, invoice (F8.1). */
    void notifyDriver(String email, String message);

    /** Sends an alert to all agents: car park full, sensor fault, barrier opened by hand (F8.2). */
    void alertAgents(String message);

    /** Every message and alert, oldest first. */
    List<Notification> findAllNotifications();

    /** The alerts for the agents, oldest first (agent menu). */
    List<Notification> findAgentAlerts();

    /** The messages of one driver, oldest first (driver menu). */
    List<Notification> findMessagesOf(String email);
}
