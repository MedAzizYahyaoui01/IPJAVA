package tn.epi.smartparking.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.epi.smartparking.model.PaymentMethod;
import tn.epi.smartparking.model.Tariff;
import tn.epi.smartparking.service.BillingService;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BillingServiceImplTest {

    private final LocalDateTime day = LocalDateTime.of(2026, 10, 26, 0, 0);
    private BillingService billingService;

    @BeforeEach
    void setUp() {
        // Standard tariff: 1.50 TND per started hour, x1.5 at peak, 15 min free, 15 TND per day max
        billingService = new BillingServiceImpl(Tariff.standard());
    }

    @Test
    void computeFee_shouldReturnZero_whenStayIsShorterThan15Minutes() {
        // Arrange
        LocalDateTime entry = day.withHour(12);
        LocalDateTime exit = entry.plusMinutes(10);

        // Act
        double fee = billingService.computeFee(entry, exit);

        // Assert
        assertThat(fee).isEqualTo(0.0);
    }

    @Test
    void computeFee_shouldUseBaseRate_whenStayIsOffPeak() {
        // Arrange: 12:00-14:30 = 3 started hours x 1.50
        LocalDateTime entry = day.withHour(12);
        LocalDateTime exit = day.withHour(14).withMinute(30);

        // Act
        double fee = billingService.computeFee(entry, exit);

        // Assert
        assertThat(fee).isEqualTo(4.5);
    }

    @Test
    void computeFee_shouldApplyPeakMultiplier_whenStayIsInPeakHours() {
        // Arrange: 08:00-10:00 = 2 peak hours x 1.50 x 1.5
        LocalDateTime entry = day.withHour(8);
        LocalDateTime exit = day.withHour(10);

        // Act
        double fee = billingService.computeFee(entry, exit);

        // Assert
        assertThat(fee).isEqualTo(4.5);
    }

    @Test
    void computeFee_shouldBeCapped_whenStayLastsMostOfTheDay() {
        // Arrange: 00:00-23:00
        LocalDateTime entry = day;
        LocalDateTime exit = day.withHour(23);

        // Act
        double fee = billingService.computeFee(entry, exit);

        // Assert
        assertThat(fee).isEqualTo(15.0);
    }

    @Test
    void computeFee_shouldCostOneDailyCap_whenStayIsExactly24Hours() {
        // Arrange (bug 2: this used to cost 30.00, two daily caps)
        LocalDateTime entry = day;
        LocalDateTime exit = day.plusHours(24);

        // Act
        double fee = billingService.computeFee(entry, exit);

        // Assert
        assertThat(fee).isEqualTo(15.0);
    }

    @Test
    void computeFee_shouldCapEachBlockOf24Hours_whenStayIsLongerThanADay() {
        // Arrange: 25 h from midnight = one full day (capped at 15.00) + 1 off-peak hour (1.50)
        LocalDateTime entry = day;
        LocalDateTime exit = day.plusHours(25);

        // Act
        double fee = billingService.computeFee(entry, exit);

        // Assert
        assertThat(fee).isEqualTo(16.5);
    }

    @Test
    void pay_shouldGiveChange_whenCashIsMoreThanAmount() {
        // Act
        String paidBy = billingService.pay(4.5, new PaymentMethod.Cash(10));

        // Assert
        assertThat(paidBy).isEqualTo("cash, change 5.50 TND");
    }

    @Test
    void pay_shouldThrow_whenCashIsNotEnough() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> billingService.pay(4.5, new PaymentMethod.Cash(2)));
    }

    @Test
    void updateTariff_shouldChangeTheNextFees_whenAdminSetsANewHourlyRate() {
        // Arrange: 12:00-14:30 = 3 started hours, off-peak
        billingService.updateTariff(billingService.getTariff().withPrices(2.0, 20.0));

        // Act
        double fee = billingService.computeFee(day.withHour(12), day.withHour(14).withMinute(30));

        // Assert
        assertThat(fee).isEqualTo(6.0);
    }
}
