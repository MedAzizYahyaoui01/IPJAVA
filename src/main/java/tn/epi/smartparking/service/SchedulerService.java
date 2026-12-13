package tn.epi.smartparking.service;

/**
 * The "Scheduler" actor of the spec: the internal clock that runs the timed jobs.
 */
public interface SchedulerService {

    /**
     * Moves the simulated clock forward one minute at a time. At each minute: reminders (F8.1) and
     * expired reservations (F4.4); at each full hour: an occupancy snapshot for the forecast (F7.3).
     *
     * @throws IllegalArgumentException if minutes is not between 1 and 1440 (one day).
     */
    void advanceTime(int minutes);
}
