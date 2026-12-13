package tn.epi.smartparking.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import tn.epi.smartparking.model.ParkingSession;
import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.PaymentMethod;
import tn.epi.smartparking.model.Reservation;
import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.SpotType;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.repository.SessionRepository;
import tn.epi.smartparking.service.BillingService;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.ReservationService;
import tn.epi.smartparking.service.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccessServiceImplTest {

    private final LocalDateTime nine = LocalDateTime.of(2026, 10, 26, 9, 0);
    private final User sami = new User(1L, "Sami", "Ben Salah", "sami@mail.tn", "", "pw", Role.DRIVER,
            Set.of("123 TU 4567"));
    private final ParkingSession.Active visitorInside =
            new ParkingSession.Active("T1", "999 TU 1111", "L1-A-04", nine, true);

    @Mock
    private SessionRepository sessionRepository;
    @Mock
    private UserService userService;
    @Mock
    private ReservationService reservationService;
    @Mock
    private ParkingService parkingService;
    @Mock
    private BillingService billingService;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private AccessServiceImpl accessService;

    @Captor
    private ArgumentCaptor<ParkingSession> sessionCaptor;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
        // By default: nobody inside, no reservation, unknown plates, L1-A-04 is the first free standard spot
        when(sessionRepository.findActiveByPlate(anyString())).thenReturn(Optional.empty());
        when(reservationService.findReservationForArrival(anyString(), any(LocalDateTime.class)))
                .thenReturn(Optional.empty());
        when(userService.findUserByPlate(anyString())).thenReturn(Optional.empty());
        when(parkingService.findFreeSpots(SpotType.STANDARD))
                .thenReturn(List.of(new ParkingSpot(1, "A", 4, SpotType.STANDARD)));
    }

    @Test
    void enter_shouldOpenASessionOnTheFirstFreeStandardSpot_whenPlateIsKnown() {
        // Arrange
        when(userService.findUserByPlate("123 TU 4567")).thenReturn(Optional.of(sami));

        // Act: the plate is read in lower case
        ParkingSession.Active session = accessService.enter("123 tu 4567", nine);

        // Assert
        assertThat(session.ticketId()).startsWith("S");
        assertThat(session.visitor()).isFalse();
        assertThat(session.plate()).isEqualTo("123 TU 4567");
        assertThat(session.spotId()).isEqualTo("L1-A-04");
        verify(sessionRepository).save(session);
    }

    @Test
    void enter_shouldGiveAVisitorTicket_whenPlateIsUnknown() {
        // Act
        ParkingSession.Active session = accessService.enter("999 TU 1111", nine);

        // Assert
        assertThat(session.ticketId()).startsWith("T");
        assertThat(session.visitor()).isTrue();
    }

    @Test
    void enter_shouldSendTheCarToItsReservedSpot_whenItArrivesOnTime() {
        // Arrange
        Reservation reservation = new Reservation(1L, "sami@mail.tn", "123 TU 4567", "L2-B-02", nine);
        when(reservationService.findReservationForArrival("123 TU 4567", nine.minusMinutes(5)))
                .thenReturn(Optional.of(reservation));

        // Act
        ParkingSession.Active session = accessService.enter("123 TU 4567", nine.minusMinutes(5));

        // Assert
        assertThat(session.spotId()).isEqualTo("L2-B-02");
        verify(parkingService, never()).findFreeSpots(any());
    }

    @Test
    void enter_shouldRefuse_whenPlateIsAlreadyInside() {
        // Arrange (bug 5: the second entry used to replace the first session)
        when(sessionRepository.findActiveByPlate("999 TU 1111")).thenReturn(Optional.of(visitorInside));

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> accessService.enter("999 TU 1111", nine.plusHours(1)));
        verify(sessionRepository, never()).save(any(ParkingSession.class));
    }

    @Test
    void enter_shouldRefuse_whenNoStandardSpotIsFree() {
        // Arrange
        when(parkingService.findFreeSpots(SpotType.STANDARD)).thenReturn(List.of());

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> accessService.enter("999 TU 1111", nine));
        verify(sessionRepository, never()).save(any(ParkingSession.class));
    }

    @Test
    void exit_shouldKeepTheSessionOpen_whenPaymentIsRefused() {
        // Arrange
        LocalDateTime exit = nine.plusHours(2);
        PaymentMethod tooLittle = new PaymentMethod.Cash(2);
        when(sessionRepository.findActiveByPlate("999 TU 1111")).thenReturn(Optional.of(visitorInside));
        when(billingService.computeFee(nine, exit)).thenReturn(4.5);
        when(billingService.pay(4.5, tooLittle)).thenThrow(new IllegalArgumentException("Not enough cash"));

        // Act + Assert: no payment, no exit
        assertThrows(IllegalArgumentException.class, () -> accessService.exit("999 TU 1111", tooLittle, exit));
        verify(sessionRepository, never()).save(any(ParkingSession.class));
    }

    @Test
    void exit_shouldSaveAClosedSession_whenPaid() {
        // Arrange
        LocalDateTime exit = nine.plusHours(2);
        PaymentMethod card = new PaymentMethod.Card("1234");
        when(sessionRepository.findActiveByPlate("999 TU 1111")).thenReturn(Optional.of(visitorInside));
        when(billingService.computeFee(nine, exit)).thenReturn(4.5);
        when(billingService.pay(4.5, card)).thenReturn("card ****1234");

        // Act
        ParkingSession.Closed closed = accessService.exit("999 TU 1111", card, exit);

        // Assert: the Closed session replaces the Active one in the repository
        assertThat(closed.fee()).isEqualTo(4.5);
        assertThat(closed.spotId()).isEqualTo("L1-A-04");
        verify(sessionRepository).save(sessionCaptor.capture());
        assertThat(sessionCaptor.getValue()).isInstanceOf(ParkingSession.Closed.class);
    }

    @Test
    void exit_shouldRefuseTheWallet_whenThePlateHasNoAccount() {
        // Arrange: a visitor tries to pay with someone's wallet
        LocalDateTime exit = nine.plusHours(2);
        when(sessionRepository.findActiveByPlate("999 TU 1111")).thenReturn(Optional.of(visitorInside));
        when(billingService.computeFee(nine, exit)).thenReturn(4.5);

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> accessService.exit("999 TU 1111", new PaymentMethod.Wallet("sami@mail.tn"), exit));
        verify(billingService, never()).pay(anyDouble(), any(PaymentMethod.class));
        verify(sessionRepository, never()).save(any(ParkingSession.class));
    }

    @Test
    void exit_shouldAcceptTheOwnersWallet_andSendTheInvoice() {
        // Arrange
        LocalDateTime exit = nine.plusHours(2);
        PaymentMethod wallet = new PaymentMethod.Wallet("sami@mail.tn");
        ParkingSession.Active samiInside = new ParkingSession.Active("S1", "123 TU 4567", "L1-A-05", nine, false);
        when(sessionRepository.findActiveByPlate("123 TU 4567")).thenReturn(Optional.of(samiInside));
        when(userService.findUserByPlate("123 TU 4567")).thenReturn(Optional.of(sami));
        when(billingService.computeFee(nine, exit)).thenReturn(4.5);
        when(billingService.pay(4.5, wallet)).thenReturn("SmartPark wallet of sami@mail.tn");

        // Act
        accessService.exit("123 TU 4567", wallet, exit);

        // Assert
        verify(notificationService).notifyDriver("sami@mail.tn",
                "Invoice S1: 4.50 TND, paid by SmartPark wallet of sami@mail.tn");
    }

    @Test
    void openBarrierManually_shouldTellTheAgents() {
        // Arrange
        User agent = new User(2L, "Amira", "Trabelsi", "agent@smartpark.tn", "", "pw", Role.AGENT, Set.of());

        // Act
        accessService.openBarrierManually(agent, "dirty plate");

        // Assert
        verify(notificationService).alertAgents("Barrier opened manually by Amira Trabelsi: dirty plate");
    }
}
