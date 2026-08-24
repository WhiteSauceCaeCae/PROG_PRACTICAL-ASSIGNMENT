import java.util.List;
import java.util.Scanner;

/**
 * MediCare Hospital - Patient Admission System
 * Console-based, menu-driven application for one ward of 20 beds.
 */

Scanner scanner = new Scanner(System.in);
BedManager bedManager = new BedManager();
PatientManager patientManager = new PatientManager(bedManager);
String WARD_NUMBER = "Ward 1";

void main() {
    System.out.println("=====================================");
    System.out.println(" MediCare Hospital - Admission System");
    System.out.println("=====================================");

    boolean running = true;
    while (running) {
        printMainMenu();
        int choice = readInt("Enter your choice: ");
        switch (choice) {
            case 1: registerPatient(); break;
            case 2: searchPatient(); break;
            case 3: updatePatient(); break;
            case 4: deletePatient(); break;
            case 5: patientManager.displayAllPatients(); break;
            case 6: allocateBed(); break;
            case 7: releaseBed(); break;
            case 8: bedManager.displayWardLayout(); break;
            case 9: bedManager.displayAvailableBeds(); break;
            case 10: bedManager.displayOccupiedBeds(); break;
            case 11: sortPatients(); break;
            case 12: patientManager.printSummaryReport(); break;
            case 0:
                running = false;
                System.out.println("Goodbye!");
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }
    scanner.close();
}

void printMainMenu() {
    System.out.println("\n----------- MAIN MENU -----------");
    System.out.println("1.  Register a new patient");
    System.out.println("2.  Search for a patient (by Patient ID)");
    System.out.println("3.  Update a patient's details");
    System.out.println("4.  Delete a patient");
    System.out.println("5.  Display all registered patients");
    System.out.println("6.  Allocate a bed to an inpatient");
    System.out.println("7.  Release a bed (discharge)");
    System.out.println("8.  Display ward layout (4 x 5)");
    System.out.println("9.  Display available beds");
    System.out.println("10. Display occupied beds");
    System.out.println("11. Sort patients (surname / Patient ID)");
    System.out.println("12. Ward summary report");
    System.out.println("0.  Exit");
    System.out.println("----------------------------------");
}

// ----- Menu actions -----

void registerPatient() {
    System.out.println("\n-- Register New Patient --");
    String patientId = readPatientId("Enter Patient ID (exactly 13 digits): ");
    if (patientManager.findPatientById(patientId) != null) {
        System.out.println("A patient with this ID is already registered.");
        return;
    }
    System.out.print("Enter First Name: ");
    String firstName = scanner.nextLine().trim();
    System.out.print("Enter Last Name: ");
    String lastName = scanner.nextLine().trim();
    int age = readInt("Enter Age: ");
    Gender gender = readGender();
    System.out.print("Enter Medical Condition: ");
    String medicalCondition = scanner.nextLine().trim();
    PatientCategory category = readCategory();

    try {
        Patient patient;
        if (category == PatientCategory.INPATIENT) {
            patient = new Inpatient(patientId, firstName, lastName, age, gender,
                    medicalCondition, WARD_NUMBER);
        } else {
            patient = new Patient(patientId, firstName, lastName, age, gender,
                    medicalCondition, category);
        }
        patientManager.registerPatient(patient);
        System.out.println("Patient registered successfully.");
    } catch (IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
    }
}

void searchPatient() {
    System.out.println("\n-- Search Patient --");
    String patientId = readPatientId("Enter Patient ID (13 digits): ");
    Patient patient = patientManager.findPatientById(patientId);
    if (patient == null) {
        System.out.println("No patient found with ID " + patientId);
    } else {
        patient.displayDetails();
    }
}

void updatePatient() {
    System.out.println("\n-- Update Patient Details --");
    String patientId = readPatientId("Enter Patient ID (13 digits): ");
    Patient existing = patientManager.findPatientById(patientId);
    if (existing == null) {
        System.out.println("No patient found with ID " + patientId);
        return;
    }
    System.out.print("Enter First Name [" + existing.getFirstName() + "]: ");
    String firstName = scanner.nextLine().trim();
    if (firstName.isEmpty()) firstName = existing.getFirstName();

    System.out.print("Enter Last Name [" + existing.getLastName() + "]: ");
    String lastName = scanner.nextLine().trim();
    if (lastName.isEmpty()) lastName = existing.getLastName();

    int age = readInt("Enter Age [" + existing.getAge() + "]: ");
    Gender gender = readGender();

    System.out.print("Enter Medical Condition [" + existing.getMedicalCondition() + "]: ");
    String condition = scanner.nextLine().trim();
    if (condition.isEmpty()) condition = existing.getMedicalCondition();

    boolean updated = patientManager.updatePatient(patientId, firstName, lastName, age, gender, condition);
    System.out.println(updated ? "Patient updated successfully." : "Update failed.");
}

void deletePatient() {
    System.out.println("\n-- Delete Patient --");
    String patientId = readPatientId("Enter Patient ID (13 digits): ");
    boolean deleted = patientManager.deletePatient(patientId);
    System.out.println(deleted ? "Patient deleted successfully." : "No patient found with that ID.");
}

void allocateBed() {
    System.out.println("\n-- Allocate Bed --");
    String patientId = readPatientId("Enter Inpatient's Patient ID (13 digits): ");
    bedManager.displayAvailableBeds();
    System.out.print("Enter Bed Number to allocate (e.g. B01): ");
    String bedNumber = scanner.nextLine().trim().toUpperCase();
    try {
        patientManager.allocateBed(patientId, bedNumber);
        System.out.println("Bed " + bedNumber + " allocated to patient " + patientId);
    } catch (RuntimeException e) {
        System.out.println("Error: " + e.getMessage());
    }
}

void releaseBed() {
    System.out.println("\n-- Release Bed (Discharge) --");
    String patientId = readPatientId("Enter Patient ID (13 digits): ");
    try {
        patientManager.releaseBed(patientId);
        System.out.println("Bed released for patient " + patientId);
    } catch (RuntimeException e) {
        System.out.println("Error: " + e.getMessage());
    }
}

void sortPatients() {
    System.out.println("\n-- Sort Patients --");
    System.out.println("1. By Surname");
    System.out.println("2. By Patient ID");
    int choice = readInt("Enter choice: ");
    List<Patient> sorted;
    if (choice == 1) {
        sorted = patientManager.sortBySurname();
    } else {
        sorted = patientManager.sortByPatientId();
    }
    if (sorted.isEmpty()) {
        System.out.println("No patients registered.");
    }
    for (Patient p : sorted) {
        System.out.println(p);
    }
}

// ----- Input helpers -----

int readInt(String prompt) {
    while (true) {
        System.out.print(prompt);
        try {
            int value = Integer.parseInt(scanner.nextLine().trim());
            return value;
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid whole number.");
        }
    }
}

/** Repeatedly prompts until the user enters a valid 13-digit Patient ID. */
String readPatientId(String prompt) {
    while (true) {
        System.out.print(prompt);
        String id = scanner.nextLine().trim();
        if (Patient.isValidPatientId(id)) {
            return id;
        }
        System.out.println("Invalid Patient ID: it must be exactly 13 digits (numbers only). Try again.");
    }
}

/** Repeatedly prompts until the user selects a valid Gender option. */
Gender readGender() {
    while (true) {
        System.out.println("Select Gender:");
        System.out.println("  1. Male");
        System.out.println("  2. Female");
        System.out.print("Enter choice: ");
        String input = scanner.nextLine().trim();
        try {
            int choice = Integer.parseInt(input);
            return Gender.fromChoice(choice);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid choice. Please enter 1 for Male or 2 for Female.");
        }
    }
}

/** Repeatedly prompts until the user selects a valid Patient Category. */
PatientCategory readCategory() {
    while (true) {
        System.out.println("Select Patient Category:");
        System.out.println("  1. Inpatient");
        System.out.println("  2. Outpatient");
        System.out.println("  3. Emergency");
        System.out.print("Enter choice: ");
        String input = scanner.nextLine().trim();
        try {
            int choice = Integer.parseInt(input);
            return PatientCategory.fromChoice(choice);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid choice. Please enter 1, 2 or 3.");
        }
    }
}
