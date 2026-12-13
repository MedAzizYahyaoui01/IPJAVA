package tn.epi.smartparking.model;

import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class MoneyTest {

    @Test
    void format_shouldUseADot_whateverTheLanguageOfTheComputer() {
        // Arrange: a French computer, as in audit bug 7
        Locale before = Locale.getDefault();
        Locale.setDefault(Locale.FRANCE);
        try {
            // Act + Assert
            assertThat(Money.format(5.25)).isEqualTo("5.25 TND");
            assertThat(Money.format(4.756)).isEqualTo("4.76 TND");
        } finally {
            Locale.setDefault(before);      // do not change the other tests
        }
    }
}
