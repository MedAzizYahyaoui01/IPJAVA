package tn.epi.smartparking.config;

import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.service.UserService;

import java.util.Set;

/**
 * Sample data loaded at startup, so the application can be shown in class without typing everything.
 */
public class SampleData {

    /** Logins of the sample accounts, printed at startup. */
    public static final String ACCOUNTS =
            "admin@smartpark.tn / admin123 | agent@smartpark.tn / agent123 | sami@mail.tn / sami123";

    public static void load(UserService userService) {
        // M1 - one account per role
        userService.saveUser(new User(null, "Admin", "SmartPark", "admin@smartpark.tn", "",
                "admin123", Role.ADMIN, Set.of()));
        userService.saveUser(new User(null, "Amira", "Trabelsi", "agent@smartpark.tn", "+216 71 000 111",
                "agent123", Role.AGENT, Set.of()));
        userService.saveUser(new User(null, "Sami", "Ben Salah", "sami@mail.tn", "+216 20 123 456",
                "sami123", Role.DRIVER, Set.of("123 TU 4567")));
    }
}
