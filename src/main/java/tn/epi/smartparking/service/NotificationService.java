package tn.epi.smartparking.service;

import java.util.List;

/**
 * M8 - Service for messages to drivers and agents. Printed to the console for now.
 */
public interface NotificationService {

    /** Sends a message to one driver (F8.1). */
    void notifyDriver(String email, String message);

    /** Sends an alert to all agents (F8.2). */
    void alertAgents(String message);

    /** Returns every message sent so far. */
    List<String> sent();
}
