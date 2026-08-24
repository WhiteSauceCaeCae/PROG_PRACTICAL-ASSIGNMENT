/**
 * Represents an Inpatient - a patient who requires a hospital bed.
 * Extends Patient and adds ward number and bed number information.
 */
public class Inpatient extends Patient {

    private String wardNumber;
    private String bedNumber; // e.g. "B01" .. "B20"

    public Inpatient(String patientId, String firstName, String lastName, int age,
                     Gender gender, String medicalCondition, String wardNumber) {
        // Inpatients are always PatientCategory.INPATIENT
        super(patientId, firstName, lastName, age, gender, medicalCondition, PatientCategory.INPATIENT);
        this.wardNumber = wardNumber;
        this.bedNumber = null; // no bed assigned yet at registration
    }

    public String getWardNumber() {
        return wardNumber;
    }

    public void setWardNumber(String wardNumber) {
        this.wardNumber = wardNumber;
    }

    public String getBedNumber() {
        return bedNumber;
    }

    public void setBedNumber(String bedNumber) {
        this.bedNumber = bedNumber;
    }

    public boolean hasBed() {
        return bedNumber != null;
    }

    /**
     * Overrides displayDetails() to also show ward and bed information.
     */
    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Ward Number      : " + wardNumber);
        System.out.println("Bed Number       : " + (bedNumber != null ? bedNumber : "Not allocated"));
    }
}
