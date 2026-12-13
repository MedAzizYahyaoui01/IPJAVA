package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.service.NotificationService;

import java.util.ArrayList;
import java.util.List;

/**
 * Default implementation of {@link NotificationService}: prints to the console and keeps a log.
 */
public class NotificationServiceImpl implements NotificationService {

    private final List<String> log = new ArrayList<>();

    @Override
    public void notifyDriver(String email, String message) {
        send("[DRIVER " + email + "] " + message);
    }

    @Override
    public void alertAgents(String message) {
        send("[AGENT ALERT] " + message);
    }

    @Override
    public List<String> sent() {
        return List.copyOf(log);
    }

    private void send(String line) {
        log.add(line);
        System.out.println("  >> " + line);
    }
}
