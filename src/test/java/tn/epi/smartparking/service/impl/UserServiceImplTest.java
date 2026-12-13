package tn.epi.smartparking.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.repository.UserRepository;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    private final User sami = new User(1L, "Sami", "Ben Salah", "sami@mail.tn", "", "sami123",
            Role.DRIVER, Set.of("123 TU 4567"));

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void saveUser_shouldSaveUser_whenEmailAndPlateAreNew() {
        // Arrange
        User lina = newDriver("lina@mail.tn", "456 TU 7890");
        when(userRepository.findByEmail("lina@mail.tn")).thenReturn(Optional.empty());
        when(userRepository.findByPlate("456 TU 7890")).thenReturn(Optional.empty());
        when(userRepository.save(lina)).thenReturn(lina.withId(2L));

        // Act
        User saved = userService.saveUser(lina);

        // Assert
        assertThat(saved.id()).isEqualTo(2L);
        verify(userRepository, times(1)).save(lina);
    }

    @Test
    void saveUser_shouldThrow_whenEmailAlreadyExists() {
        // Arrange
        when(userRepository.findByEmail("sami@mail.tn")).thenReturn(Optional.of(sami));

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> userService.saveUser(newDriver("sami@mail.tn", "999 TU 9")));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void saveUser_shouldThrow_whenPlateBelongsToAnotherUser() {
        // Arrange
        when(userRepository.findByEmail("lina@mail.tn")).thenReturn(Optional.empty());
        when(userRepository.findByPlate("123 TU 4567")).thenReturn(Optional.of(sami));

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> userService.saveUser(newDriver("lina@mail.tn", "123 TU 4567")));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_shouldReturnUser_whenPasswordMatches() {
        // Arrange
        when(userRepository.findByEmail("sami@mail.tn")).thenReturn(Optional.of(sami));

        // Act
        Optional<User> result = userService.login("sami@mail.tn", "sami123");

        // Assert
        assertThat(result).contains(sami);
    }

    @Test
    void login_shouldReturnEmpty_whenPasswordIsWrong() {
        // Arrange
        when(userRepository.findByEmail("sami@mail.tn")).thenReturn(Optional.of(sami));

        // Act
        Optional<User> result = userService.login("sami@mail.tn", "wrong");

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void addPlate_shouldSaveUserWithBothPlates_whenPlateIsFree() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(sami));
        when(userRepository.findByPlate("789 TU 1")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(sami.withPlate("789 TU 1"));

        // Act
        userService.addPlate(1L, "789 TU 1");

        // Assert: the user given to the repository has the old and the new plate
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().plates()).containsExactlyInAnyOrder("123 TU 4567", "789 TU 1");
    }

    private User newDriver(String email, String plate) {
        return new User(null, "Lina", "Haddad", email, "", "lina123", Role.DRIVER, Set.of(plate));
    }
}
