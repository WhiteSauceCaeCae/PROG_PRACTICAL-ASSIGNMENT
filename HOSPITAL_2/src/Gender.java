/**
 * Represents the gender options available for a patient.
 * Used to restrict input to a fixed set of valid choices (Male / Female)
 * instead of allowing free-text entry.
 */
public enum Gender {
    MALE("Male"),
    FEMALE("Female");

    private final String label;

    Gender(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }

    /**
     * Converts a menu choice (1 or 2) into a Gender value.
     *
     * @param choice 1 for Male, 2 for Female
     * @return the matching Gender
     * @throws IllegalArgumentException if choice is not 1 or 2
     */
    public static Gender fromChoice(int choice) {
        switch (choice) {
            case 1:
                return MALE;
            case 2:
                return FEMALE;
            default:
                throw new IllegalArgumentException("Invalid gender choice. Please select 1 (Male) or 2 (Female).");
        }
    }
}
