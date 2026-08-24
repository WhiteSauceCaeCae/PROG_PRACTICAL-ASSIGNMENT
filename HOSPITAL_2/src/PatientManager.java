import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Manages the collection of patients and coordinates bed allocation
 * through the BedManager.
 */
public class PatientManager {

    private final List<Patient> patients = new ArrayList<>();
    private final BedManager bedManager;

    public PatientManager(BedManager bedManager) {
        this.bedManager = bedManager;
    }

    public BedManager getBedManager() {
        return bedManager;
    }

    /**
     * Registers a new patient. Prevents duplicate Patient IDs.
     */
    public void registerPatient(Patient patient) {
        if (findPatientById(patient.getPatientId()) != null) {
            throw new IllegalArgumentException("A patient with ID " + patient.getPatientId() + " already exists.");
        }
        patients.add(patient);
    }

    /** Searches for a patient using their Patient ID. Returns null if not found. */
    public Patient findPatientById(String patientId) {
        for (Patient p : patients) {
            if (p.getPatientId().equals(patientId)) {
                return p;
            }
        }
        return null;
    }

    /**
     * Updates an existing patient's details (first name, last name, age, gender,
     * medical condition). The Patient ID and category are not changed here.
     */
    public boolean updatePatient(String patientId, String firstName, String lastName,
                                 int age, Gender gender, String medicalCondition) {
        Patient patient = findPatientById(patientId);
        if (patient == null) {
            return false;
        }
        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setAge(age);
        patient.setGender(gender);
        patient.setMedicalCondition(medicalCondition);
        return true;
    }

    /**
     * Deletes a patient. If the patient is an Inpatient with an allocated bed,
     * the bed is released first.
     */
    public boolean deletePatient(String patientId) {
        Patient patient = findPatientById(patientId);
        if (patient == null) {
            return false;
        }
        if (patient instanceof Inpatient) {
            Inpatient inpatient = (Inpatient) patient;
            if (inpatient.hasBed()) {
                bedManager.releaseBed(inpatient.getBedNumber());
            }
        }
        patients.remove(patient);
        return true;
    }

    public List<Patient> getAllPatients() {
        return new ArrayList<>(patients);
    }

    public int getTotalPatientCount() {
        return patients.size();
    }

    /** Displays every registered patient's details. */
    public void displayAllPatients() {
        if (patients.isEmpty()) {
            System.out.println("No patients registered.");
            return;
        }
        for (Patient p : patients) {
            p.displayDetails();
        }
    }

    /** Returns patients sorted by surname (last name), ascending. */
    public List<Patient> sortBySurname() {
        List<Patient> sorted = new ArrayList<>(patients);
        sorted.sort(Comparator.comparing(Patient::getLastName, String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }

    /** Returns patients sorted by Patient ID, ascending. */
    public List<Patient> sortByPatientId() {
        List<Patient> sorted = new ArrayList<>(patients);
        sorted.sort(Comparator.comparing(Patient::getPatientId));
        return sorted;
    }

    /**
     * Allocates an available bed to an Inpatient.
     * Only patients in the INPATIENT category may be allocated a bed.
     */
    public void allocateBed(String patientId, String bedNumber) {
        Patient patient = findPatientById(patientId);
        if (patient == null) {
            throw new IllegalArgumentException("No patient found with ID " + patientId);
        }
        if (!(patient instanceof Inpatient)) {
            throw new IllegalStateException("Only Inpatients may be allocated a hospital bed.");
        }
        if (bedManager.getAvailableBedCount() == 0) {
            throw new IllegalStateException("No beds are available.");
        }
        Inpatient inpatient = (Inpatient) patient;
        if (inpatient.hasBed()) {
            throw new IllegalStateException("Patient " + patientId + " already has bed " + inpatient.getBedNumber());
        }
        bedManager.allocateBed(bedNumber, patientId);
        inpatient.setBedNumber(bedNumber);
    }

    /** Releases the bed held by the given patient (e.g. on discharge). */
    public void releaseBed(String patientId) {
        Patient patient = findPatientById(patientId);
        if (!(patient instanceof Inpatient)) {
            throw new IllegalArgumentException("No inpatient found with ID " + patientId);
        }
        Inpatient inpatient = (Inpatient) patient;
        if (!inpatient.hasBed()) {
            throw new IllegalStateException("Patient " + patientId + " does not currently occupy a bed.");
        }
        bedManager.releaseBed(inpatient.getBedNumber());
        inpatient.setBedNumber(null);
    }

    // ----- Reports -----

    public double getWardOccupancyPercentage() {
        return bedManager.getOccupancyPercentage();
    }

    public int getTotalOccupiedBeds() {
        return bedManager.getOccupiedBedCount();
    }

    public void printSummaryReport() {
        System.out.println("\n=== Ward Summary Report ===");
        System.out.println("Total registered patients : " + getTotalPatientCount());
        System.out.println("Total occupied beds        : " + getTotalOccupiedBeds() + " / " + BedManager.TOTAL_BEDS);
        System.out.printf("Ward occupancy percentage   : %.1f%%%n", getWardOccupancyPercentage());
    }
}
