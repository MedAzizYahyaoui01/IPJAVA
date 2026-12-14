package tn.epi.smartparking.model;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserTest {

    @Test
    void constructor_shouldNormalizePlate_whenTypedInLowerCaseWithSpaces() {
        // Act
        User user = driver("sami@mail.tn", "", " 123 tu  4567");

        // Assert
        assertThat(user.plates()).containsExactly("123 TU 4567");
    }

    @Test
    void constructor_shouldThrow_whenEmailIsInvalid() {
        assertThrows(IllegalArgumentException.class, () -> driver("sami.mail.tn", "", "123 TU 4567"));
    }

    @Test
    void constructor_shouldThrow_whenPhoneIsInvalid() {
        assertThrows(IllegalArgumentException.class, () -> driver("sami@mail.tn", "abc", "123 TU 4567"));
    }

    @Test
    void withPlate_shouldReturnNewUser_andKeepOriginalUnchanged() {
        // Arrange
        User user = driver("sami@mail.tn", "", "123 TU 4567");

        // Act
        User updated = user.withPlate("789 TU 1");

        // Assert: records are immutable, so the original keeps its single plate
        assertThat(updated.plates()).containsExactlyInAnyOrder("123 TU 4567", "789 TU 1");
        assertThat(user.plates()).containsExactly("123 TU 4567");
    }

    private User driver(String email, String phone, String plate) {
        return new User(null, "Sami", "Ben Salah", email, phone, "sami123", Role.DRIVER, Set.of(plate));
    }
}
