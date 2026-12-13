package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.Money;
import tn.epi.smartparking.model.Notification;
import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.Reservation;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.model.Tariff;
import tn.epi.smartparking.model.User;

import java.util.List;
import java.util.TreeSet;

/**
 * Printing helpers: the "View" of the console. The controllers decide what to show, this class shows it.
 */
public class ConsoleView {

    /**
     * F3.2 - One line per level and zone, then the number of spots in each state. Example:
     * <pre>  L1-A  (4 free)  [ ]01D [ ]02E [R]03  [ ]04  [ ]05</pre>
     */
    public static void printNotifications(String title, List<Notification> notifications) {
        System.out.println(title + " (" + notifications.size() + ")");
        if (notifications.isEmpty()) {
            System.out.println("  Nothing yet.");
        }
        notifications.forEach(n -> System.out.println("  " + n));
    }

    public static void printLiveMap(List<ParkingSpot> spots) {
        System.out.println("\nLive map   [ ] free  [R] reserved  [X] occupied  [#] out of service");
        System.out.println("           D disabled  E electric  M motorbike   (spot id = L1-A-03)");

        // The spots come sorted by id, so all the spots of a zone are next to each other
        List<String> zones = spots.stream().map(ParkingSpot::getZoneId).distinct().toList();
        for (String zone : zones) {
            List<ParkingSpot> spotsOfZone = spots.stream().filter(s -> s.getZoneId().equals(zone)).toList();
            long free = spotsOfZone.stream().filter(ParkingSpot::isFree).count();
            StringBuilder line = new StringBuilder();
            for (ParkingSpot spot : spotsOfZone) {
                line.append(cell(spot)).append(' ');
            }
            System.out.printf("  %s  (%d free)  %s%n", zone, free, line.toString().stripTrailing());
        }
        System.out.printf("FREE %d | RESERVED %d | OCCUPIED %d | OUT_OF_SERVICE %d%n",
                count(spots, SpotStatus.FREE), count(spots, SpotStatus.RESERVED),
                count(spots, SpotStatus.OCCUPIED), count(spots, SpotStatus.OUT_OF_SERVICE));
    }

    /** F2.3 */
    public static void printTariff(Tariff tariff) {
        System.out.println("Tariff: " + Money.format(tariff.hourlyRate()) + " per started hour, at most "
                + Money.format(tariff.dailyCap()) + " per day, x" + tariff.peakMultiplier()
                + " in peak hours (08-10, 17-19), first " + tariff.freeMinutes() + " minutes free");
    }

    /** F4 - Active reservations, one per line. */
    public static void printReservations(List<Reservation> reservations) {
        System.out.println("\nReservations:");
        if (reservations.isEmpty()) {
            System.out.println("  (none)");
        }
        for (Reservation r : reservations) {
            System.out.printf("  #%-3d %s  at %s, held until %s  %-12s %s%n", r.id(), r.spotId(),
                    r.start().toLocalTime(), r.heldUntil().toLocalTime(), r.plate(), r.driverEmail());
        }
    }

    /** One account, without its password. */
    public static void printUser(User user) {
        System.out.println("""
                #%d %s (%s)
                  Email:  %s
                  Phone:  %s
                  Plates: %s""".formatted(user.id(), user.fullName(), user.role(), user.email(),
                user.phone().isEmpty() ? "-" : user.phone(), plates(user)));
    }

    /** F1.4 - All accounts, one per line. */
    public static void printUsers(List<User> users) {
        System.out.println("\nAccounts:");
        for (User user : users) {
            System.out.printf("  #%-3d %-7s %-22s %-22s %s%n",
                    user.id(), user.role(), user.fullName(), user.email(), plates(user));
        }
    }

    /** "L1-A" for the spot L1-A-03. */
    /** "[R]03 " = spot number 3, reserved, standard type. */
    private static String cell(ParkingSpot spot) {
        String state = switch (spot.getStatus()) {
            case FREE -> " ";
            case RESERVED -> "R";
            case OCCUPIED -> "X";
            case OUT_OF_SERVICE -> "#";
        };
        String type = switch (spot.getType()) {
            case STANDARD -> " ";
            case DISABLED -> "D";
            case ELECTRIC -> "E";
            case MOTORBIKE -> "M";
        };
        return "[" + state + "]" + "%02d".formatted(spot.getNumber()) + type;
    }

    private static long count(List<ParkingSpot> spots, SpotStatus status) {
        return spots.stream().filter(s -> s.getStatus() == status).count();
    }

    private static String plates(User user) {
        return user.plates().isEmpty() ? "-" : String.join(", ", new TreeSet<>(user.plates()));
    }
}
