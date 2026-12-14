package tn.epi.smartparking.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** The table of section 6.3: which state can follow which. */
class SpotStatusTest {

    @Test
    void canMoveTo_shouldAllowTheMovesOfTheReport() {
        assertThat(SpotStatus.FREE.canMoveTo(SpotStatus.RESERVED)).isTrue();          // F4.2 reserve
        assertThat(SpotStatus.RESERVED.canMoveTo(SpotStatus.OCCUPIED)).isTrue();      // F3.1 car arrives
        assertThat(SpotStatus.OCCUPIED.canMoveTo(SpotStatus.FREE)).isTrue();          // F3.1 car leaves
        assertThat(SpotStatus.RESERVED.canMoveTo(SpotStatus.FREE)).isTrue();          // F4.3 / F4.4
        assertThat(SpotStatus.OCCUPIED.canMoveTo(SpotStatus.OUT_OF_SERVICE)).isTrue(); // F2.4 / F3.3
        assertThat(SpotStatus.OUT_OF_SERVICE.canMoveTo(SpotStatus.FREE)).isTrue();    // F2.4 repaired
    }

    @Test
    void canMoveTo_shouldRefuseTheOtherMoves() {
        assertThat(SpotStatus.OUT_OF_SERVICE.canMoveTo(SpotStatus.OCCUPIED)).isFalse();
        assertThat(SpotStatus.OUT_OF_SERVICE.canMoveTo(SpotStatus.RESERVED)).isFalse();
        assertThat(SpotStatus.OCCUPIED.canMoveTo(SpotStatus.RESERVED)).isFalse();
    }
}
