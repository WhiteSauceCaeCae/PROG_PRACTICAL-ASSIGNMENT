/**
 * Represents the three categories of patients treated by the hospital.
 * Only INPATIENT category patients may be allocated a hospital bed.
 */
public enum PatientCategory {
    INPATIENT("Inpatient"),
    OUTPATIENT("Outpatient"),
    EMERGENCY("Emergency");

    private final String label;

    PatientCategory(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }

    /**
     * Converts a menu choice (1, 2 or 3) into a PatientCategory value.
     */
    public static PatientCategory fromChoice(int choice) {
        switch (choice) {
            case 1:
                return INPATIENT;
            case 2:
                return OUTPATIENT;
            case 3:
                return EMERGENCY;
            default:
                throw new IllegalArgumentException(
                        "Invalid category choice. Please select 1 (Inpatient), 2 (Outpatient) or 3 (Emergency).");
        }
    }
}
