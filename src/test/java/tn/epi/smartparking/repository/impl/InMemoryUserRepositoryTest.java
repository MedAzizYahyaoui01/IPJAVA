package tn.epi.smartparking.repository.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.repository.UserRepository;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryUserRepositoryTest {

    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
    }

    @Test
    void save_shouldGiveTheNextId_whenUserIsNew() {
        // Act
        User first = userRepository.save(driver("a@mail.tn", "111 TU 1"));
        User second = userRepository.save(driver("b@mail.tn", "222 TU 2"));

        // Assert
        assertThat(first.id()).isEqualTo(1L);
        assertThat(second.id()).isEqualTo(2L);
        assertThat(userRepository.findAll()).hasSize(2);
    }

    @Test
    void save_shouldReplaceUser_whenIdAlreadyExists() {
        // Arrange
        User saved = userRepository.save(driver("a@mail.tn", "111 TU 1"));

        // Act
        userRepository.save(saved.withPlate("333 TU 3"));

        // Assert
        assertThat(userRepository.findAll()).hasSize(1);
        assertThat(userRepository.findById(saved.id()).orElseThrow().plates())
                .containsExactlyInAnyOrder("111 TU 1", "333 TU 3");
    }

    @Test
    void findByPlate_shouldFindOwner_whenPlateIsTypedDifferently() {
        // Arrange
        userRepository.save(driver("a@mail.tn", "111 TU 1"));

        // Act + Assert
        assertThat(userRepository.findByPlate(" 111 tu  1")).isPresent();
        assertThat(userRepository.findByPlate("999 TU 9")).isEmpty();
    }

    private User driver(String email, String plate) {
        return new User(null, "Test", "Driver", email, "", "pw", Role.DRIVER, Set.of(plate));
    }
}
