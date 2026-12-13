package tn.epi.smartparking.model;

/** M6 - How a fee can be paid (F6.2). Like the course's sealed Payment example. */
public sealed interface PaymentMethod {

    record Card(String last4) implements PaymentMethod {
        public Card {
            if (last4 == null || !last4.matches("\\d{4}")) {
                throw new IllegalArgumentException("Type the 4 last digits of the card");
            }
        }
    }

    record Cash(double given) implements PaymentMethod {
        public Cash {
            if (given <= 0) {
                throw new IllegalArgumentException("Cash given must be more than 0");
            }
        }
    }

    /** The SmartPark account of a registered driver ("pays online" in the spec). */
    record Wallet(String driverEmail) implements PaymentMethod {
        public Wallet {
            if (driverEmail == null || driverEmail.isBlank()) {
                throw new IllegalArgumentException("The wallet needs a SmartPark account");
            }
        }
    }
}
