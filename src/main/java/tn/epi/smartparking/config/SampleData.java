package tn.epi.smartparking.config;

import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.Snapshot;
import tn.epi.smartparking.model.SpotType;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.service.AnalyticsService;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.UserService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Sample data loaded at startup, so the application can be shown in class without typing everything.
 */
public class SampleData {

    /** Logins of the sample accounts, printed at startup. */
    public static final String ACCOUNTS =
            "admin@smartpark.tn / admin123 | agent@smartpark.tn / agent123 | sami@mail.tn / sami123";

    /**
     * Occupancy of a typical weekday, hour by hour (0h to 23h): quiet at night,
     * full in the morning and evening peaks.
     */
    private static final double[] TYPICAL_DAY = {
            0.05, 0.05, 0.05, 0.05, 0.05, 0.10,     // 00h - 05h
            0.25, 0.55, 0.85, 0.95, 0.65, 0.60,     // 06h - 11h
            0.65, 0.60, 0.55, 0.60, 0.65, 0.85,     // 12h - 17h
            0.95, 0.60, 0.35, 0.20, 0.10, 0.05      // 18h - 23h
    };

    public static void load(UserService userService, ParkingService parkingService,
                            AnalyticsService analyticsService, LocalDate today) {
        loadSpots(parkingService);
        loadUsers(userService);
        loadHistory(analyticsService, today);
    }

    /** M2 - One car park: 2 levels x 2 zones x 5 spots = 20 spots (F2.1). */
    private static void loadSpots(ParkingService parkingService) {
        for (int level = 1; level <= 2; level++) {
            for (String zone : List.of("A", "B")) {
                for (int number = 1; number <= 5; number++) {
                    SpotType type = switch (number) {
                        case 1 -> SpotType.DISABLED;
                        case 2 -> SpotType.ELECTRIC;
                        default -> SpotType.STANDARD;
                    };
                    parkingService.addSpot(level, zone, number, type);
                }
            }
        }
    }

    /** M7 - The 7 days before today, one snapshot per hour, so the forecast has data (F7.3). */
    private static void loadHistory(AnalyticsService analyticsService, LocalDate today) {
        for (int daysAgo = 7; daysAgo >= 1; daysAgo--) {
            LocalDate day = today.minusDays(daysAgo);
            boolean weekend = day.getDayOfWeek() == DayOfWeek.SATURDAY || day.getDayOfWeek() == DayOfWeek.SUNDAY;
            for (int hour = 0; hour < 24; hour++) {
                double rate = weekend ? TYPICAL_DAY[hour] / 2 : TYPICAL_DAY[hour];   // weekends are quieter
                analyticsService.addHistory(new Snapshot(day.atTime(hour, 0), rate));
            }
        }
    }

    /** M1 - One account per role. */
    private static void loadUsers(UserService userService) {
        userService.saveUser(new User(null, "Admin", "SmartPark", "admin@smartpark.tn", "",
                "admin123", Role.ADMIN, Set.of()));
        userService.saveUser(new User(null, "Amira", "Trabelsi", "agent@smartpark.tn", "+216 71 000 111",
                "agent123", Role.AGENT, Set.of()));
        userService.saveUser(new User(null, "Sami", "Ben Salah", "sami@mail.tn", "+216 20 123 456",
                "sami123", Role.DRIVER, Set.of("123 TU 4567")));
    }
}
