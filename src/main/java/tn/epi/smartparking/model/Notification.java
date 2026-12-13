package tn.epi.smartparking.model;

import java.time.LocalDateTime;

/**
 * M8 - A message sent to one driver, or an alert sent to all the agents.
 *
 * @param to the email of the driver, or {@link #AGENTS} for an agent alert
 */
public record Notification(LocalDateTime at, String to, String text) {

    /** The "to" of an alert: every agent (and admin) can read it. */
    public static final String AGENTS = "AGENTS";

    public boolean isAgentAlert() {
        return to.equals(AGENTS);
    }

    /** One line, e.g. "26/10 09:30 [AGENT ALERT] Sensor fault on L2-A-05: no signal". */
    @Override
    public String toString() {
        String target = isAgentAlert() ? "AGENT ALERT" : "DRIVER " + to;
        return "%02d/%02d %s [%s] %s".formatted(at.getDayOfMonth(), at.getMonthValue(), at.toLocalTime(),
                target, text);
    }
}
