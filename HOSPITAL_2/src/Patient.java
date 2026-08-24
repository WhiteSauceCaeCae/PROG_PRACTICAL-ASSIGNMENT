import java.util.regex.Pattern;

/**
 * Base class representing a hospital patient.
 * Used directly for Outpatient and Emergency patients (they do not need
 * ward/bed information). Inpatient extends this class to add bed allocation.
 */
public class Patient {

    // Patient ID must be EXACTLY 13 digits (e.g. South African ID number format)
    private static final Pattern PATIENT_ID_PATTERN = Pattern.compile("^\\d{13}$");

    private String patientId;
    private String firstName;
    private String lastName;
    private int age;
    private Gender gender;
    private String medicalCondition;
    private PatientCategory category;

    public Patient(String patientId, String firstName, String lastName, int age,
                   Gender gender, String medicalCondition, PatientCategory category) {
        setPatientId(patientId);
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.gender = gender;
        this.medicalCondition = medicalCondition;
        this.category = category;
    }

    /**
     * Validates that a patient ID is exactly 13 digits long.
     */
    public static boolean isValidPatientId(String id) {
        return id != null && PATIENT_ID_PATTERN.matcher(id).matches();
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        if (!isValidPatientId(patientId)) {
            throw new IllegalArgumentException("Patient ID must be exactly 13 digits.");
        }
        this.patientId = patientId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getMedicalCondition() {
        return medicalCondition;
    }

    public void setMedicalCondition(String medicalCondition) {
        this.medicalCondition = medicalCondition;
    }

    public PatientCategory getCategory() {
        return category;
    }

    public void setCategory(PatientCategory category) {
        this.category = category;
    }

    /**
     * Displays the patient's details. Subclasses override this to add
     * extra information (e.g. ward and bed number for Inpatients).
     */
    public void displayDetails() {
        System.out.println("-------------------------------------------");
        System.out.println("Patient ID       : " + patientId);
        System.out.println("Name             : " + firstName + " " + lastName);
        System.out.println("Age              : " + age);
        System.out.println("Gender           : " + gender);
        System.out.println("Medical Condition: " + medicalCondition);
        System.out.println("Category         : " + category);
    }

    @Override
    public String toString() {
        return patientId + " - " + firstName + " " + lastName + " (" + category + ")";
    }
}
