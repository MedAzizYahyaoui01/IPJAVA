package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.ParkingLot;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.model.User;

import java.util.List;
import java.util.TreeSet;

/**
 * Printing helpers: the "View" of the console. The controllers decide what to show, this class shows it.
 */
public class ConsoleView {

    /** F3.2 - Every spot with its state, then the number of spots in each state. */
    public static void printLiveMap(ParkingLot lot) {
        System.out.println("\nLive map of " + lot.getName() + ":");
        lot.allSpots().forEach(s -> System.out.println("  " + s));
        System.out.printf("FREE %d | RESERVED %d | OCCUPIED %d | OUT_OF_SERVICE %d%n",
                lot.count(SpotStatus.FREE), lot.count(SpotStatus.RESERVED),
                lot.count(SpotStatus.OCCUPIED), lot.count(SpotStatus.OUT_OF_SERVICE));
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

    private static String plates(User user) {
        return user.plates().isEmpty() ? "-" : String.join(", ", new TreeSet<>(user.plates()));
    }
}
