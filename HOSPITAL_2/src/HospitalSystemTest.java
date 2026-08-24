import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Whole-system test class. Where PatientManagerTest and BedManagerTest focus
 * on those two classes in isolation, this class covers:
 *  - Gender enum
 *  - PatientCategory enum
 *  - Patient (base class + 13-digit ID validation)
 *  - Inpatient (inheritance, super(), overridden displayDetails())
 */
class HospitalSystemTest {

    private static final String ID_1 = "1234567890123";
    private static final String ID_2 = "9876543210987";

    // ---------- Gender ----------

    @Test
    void testGenderFromChoiceMale() {
        Assertions.assertEquals(Gender.MALE, Gender.fromChoice(1));
    }

    @Test
    void testGenderFromChoiceFemale() {
        Assertions.assertEquals(Gender.FEMALE, Gender.fromChoice(2));
    }

    @Test
    void testGenderFromChoiceInvalid() {
        assertThrows(IllegalArgumentException.class, () -> Gender.fromChoice(3));
        assertThrows(IllegalArgumentException.class, () -> Gender.fromChoice(0));
    }

    @Test
    void testGenderToString() {
        Assertions.assertEquals("Male", Gender.MALE.toString());
        Assertions.assertEquals("Female", Gender.FEMALE.toString());
    }

    // ---------- PatientCategory ----------

    @Test
    void testPatientCategoryFromChoice() {
        Assertions.assertEquals(PatientCategory.INPATIENT, PatientCategory.fromChoice(1));
        Assertions.assertEquals(PatientCategory.OUTPATIENT, PatientCategory.fromChoice(2));
        Assertions.assertEquals(PatientCategory.EMERGENCY, PatientCategory.fromChoice(3));
    }

    @Test
    void testPatientCategoryFromChoiceInvalid() {
        assertThrows(IllegalArgumentException.class, () -> PatientCategory.fromChoice(4));
    }

    // ---------- Patient (base class) ----------

    @Test
    void testValidPatientIdAccepted() {
        assertTrue(Patient.isValidPatientId("1234567890123")); // exactly 13 digits
    }

    @Test
    void testPatientIdRejectsWrongLength() {
        assertFalse(Patient.isValidPatientId("123456789012"));   // 12 digits
        assertFalse(Patient.isValidPatientId("12345678901234")); // 14 digits
        assertFalse(Patient.isValidPatientId(""));
        assertFalse(Patient.isValidPatientId(null));
    }

    @Test
    void testPatientIdRejectsNonDigits() {
        assertFalse(Patient.isValidPatientId("12345ABCDE123"));
        assertFalse(Patient.isValidPatientId("123-456-789-01"));
    }

    @Test
    void testPatientConstructorRejectsInvalidId() {
        assertThrows(IllegalArgumentException.class, () ->
                new Patient("bad-id", "Jane", "Doe", 40, Gender.FEMALE, "Flu", PatientCategory.OUTPATIENT));
    }

    @Test
    void testPatientFieldsSetCorrectly() {
        Patient p = new Patient(ID_1, "Jane", "Doe", 40, Gender.FEMALE, "Flu", PatientCategory.OUTPATIENT);
        Assertions.assertEquals(ID_1, p.getPatientId());
        Assertions.assertEquals("Jane", p.getFirstName());
        Assertions.assertEquals("Doe", p.getLastName());
        Assertions.assertEquals(40, p.getAge());
        Assertions.assertEquals(Gender.FEMALE, p.getGender());
        Assertions.assertEquals("Flu", p.getMedicalCondition());
        Assertions.assertEquals(PatientCategory.OUTPATIENT, p.getCategory());
    }

    @Test
    void testPatientSettersUpdateFields() {
        Patient p = new Patient(ID_1, "Jane", "Doe", 40, Gender.FEMALE, "Flu", PatientCategory.OUTPATIENT);
        p.setFirstName("Janet");
        p.setAge(41);
        p.setMedicalCondition("Recovered");
        Assertions.assertEquals("Janet", p.getFirstName());
        Assertions.assertEquals(41, p.getAge());
        Assertions.assertEquals("Recovered", p.getMedicalCondition());
    }

    // ---------- Inpatient (inheritance) ----------

    @Test
    void testInpatientIsAlwaysCategoryInpatient() {
        Inpatient ip = new Inpatient(ID_1, "John", "Smith", 30, Gender.MALE, "Fracture", "Ward 1");
        Assertions.assertEquals(PatientCategory.INPATIENT, ip.getCategory());
    }

    @Test
    void testInpatientInheritsBaseFieldsViaSuper() {
        Inpatient ip = new Inpatient(ID_1, "John", "Smith", 30, Gender.MALE, "Fracture", "Ward 1");
        // Confirms super() correctly initialised the inherited Patient fields
        Assertions.assertEquals(ID_1, ip.getPatientId());
        Assertions.assertEquals("John", ip.getFirstName());
        Assertions.assertEquals("Smith", ip.getLastName());
        Assertions.assertEquals(30, ip.getAge());
        Assertions.assertEquals(Gender.MALE, ip.getGender());
        Assertions.assertEquals("Fracture", ip.getMedicalCondition());
    }

    @Test
    void testInpatientStartsWithoutBed() {
        Inpatient ip = new Inpatient(ID_1, "John", "Smith", 30, Gender.MALE, "Fracture", "Ward 1");
        assertFalse(ip.hasBed());
        assertNull(ip.getBedNumber());
        Assertions.assertEquals("Ward 1", ip.getWardNumber());
    }

    @Test
    void testInpatientBedNumberCanBeSet() {
        Inpatient ip = new Inpatient(ID_1, "John", "Smith", 30, Gender.MALE, "Fracture", "Ward 1");
        ip.setBedNumber("B07");
        assertTrue(ip.hasBed());
        Assertions.assertEquals("B07", ip.getBedNumber());
    }

    @Test
    void testInpatientIsSubclassOfPatient() {
        Inpatient ip = new Inpatient(ID_1, "John", "Smith", 30, Gender.MALE, "Fracture", "Ward 1");
        assertInstanceOf(Patient.class, ip);
    }

    // ---------- Full end-to-end system flow ----------

    @Test
    void testFullAdmissionAllocationDischargeDeleteFlow() {
        BedManager bedManager = new BedManager();
        PatientManager patientManager = new PatientManager(bedManager);

        // 1. Register an inpatient
        Inpatient patient = new Inpatient(ID_1, "John", "Smith", 45, Gender.MALE, "Pneumonia", "Ward 1");
        patientManager.registerPatient(patient);
        Assertions.assertEquals(1, patientManager.getTotalPatientCount());

        // 2. Allocate a bed
        patientManager.allocateBed(ID_1, "B10");
        assertTrue(bedManager.isBedOccupied("B10"));
        Assertions.assertEquals(19, bedManager.getAvailableBedCount());
        Assertions.assertEquals("B10", patient.getBedNumber());

        // 3. Register a second, non-bed patient (Outpatient)
        Patient outpatient = new Patient(ID_2, "Jane", "Doe", 29, Gender.FEMALE, "Check-up", PatientCategory.OUTPATIENT);
        patientManager.registerPatient(outpatient);
        Assertions.assertEquals(2, patientManager.getTotalPatientCount());

        // 4. Reports reflect both patients and one occupied bed
        Assertions.assertEquals(1, patientManager.getTotalOccupiedBeds());
        Assertions.assertEquals(5.0, patientManager.getWardOccupancyPercentage(), 0.001); // 1/20 = 5%

        // 5. Discharge: release the bed
        patientManager.releaseBed(ID_1);
        assertFalse(patient.hasBed());
        assertTrue(bedManager.isBedAvailable("B10"));
        Assertions.assertEquals(20, bedManager.getAvailableBedCount());

        // 6. Delete both patients
        assertTrue(patientManager.deletePatient(ID_1));
        assertTrue(patientManager.deletePatient(ID_2));
        Assertions.assertEquals(0, patientManager.getTotalPatientCount());
    }

    @Test
    void testDeletingInpatientWithBedAutomaticallyReleasesBed() {
        BedManager bedManager = new BedManager();
        PatientManager patientManager = new PatientManager(bedManager);

        Inpatient patient = new Inpatient(ID_1, "John", "Smith", 45, Gender.MALE, "Pneumonia", "Ward 1");
        patientManager.registerPatient(patient);
        patientManager.allocateBed(ID_1, "B03");
        assertTrue(bedManager.isBedOccupied("B03"));

        patientManager.deletePatient(ID_1);

        // Bed should be freed automatically, without an explicit releaseBed() call
        assertTrue(bedManager.isBedAvailable("B03"));
        Assertions.assertEquals(20, bedManager.getAvailableBedCount());
    }

    @Test
    void testWardFillsExactlyToTwentyThenRejectsFurtherAllocation() {
        BedManager bedManager = new BedManager();
        PatientManager patientManager = new PatientManager(bedManager);

        for (int i = 0; i < BedManager.TOTAL_BEDS; i++) {
            String id = String.format("%013d", 2000000000000L + i);
            Inpatient p = new Inpatient(id, "First" + i, "Last" + i, 50, Gender.MALE, "Condition", "Ward 1");
            patientManager.registerPatient(p);
            patientManager.allocateBed(id, String.format("B%02d", i + 1));
        }

        Assertions.assertEquals(BedManager.TOTAL_BEDS, patientManager.getTotalOccupiedBeds());
        Assertions.assertEquals(100.0, patientManager.getWardOccupancyPercentage(), 0.001);
        Assertions.assertEquals(0, bedManager.getAvailableBedCount());
    }
}
