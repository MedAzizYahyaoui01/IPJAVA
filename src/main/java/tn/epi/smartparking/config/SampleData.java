package tn.epi.smartparking.config;

import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.SpotType;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.UserService;

import java.util.List;
import java.util.Set;

/**
 * Sample data loaded at startup, so the application can be shown in class without typing everything.
 */
public class SampleData {

    /** Logins of the sample accounts, printed at startup. */
    public static final String ACCOUNTS =
            "admin@smartpark.tn / admin123 | agent@smartpark.tn / agent123 | sami@mail.tn / sami123";

    public static void load(UserService userService, ParkingService parkingService) {
        loadSpots(parkingService);
        loadUsers(userService);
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
