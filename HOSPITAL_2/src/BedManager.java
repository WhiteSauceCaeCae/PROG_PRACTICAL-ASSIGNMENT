import java.util.LinkedHashMap;
import java.util.Map;

public class BedManager {
    public static final int ROWS = 4;
    public static final int COLS = 5;
    public static final int TOTAL_BEDS = ROWS * COLS;

    // Explicitly declared bed numbers, arranged int the 4 x 5 layout
    private final String[][] bedNumbers ={
            {"B01","B02","B03","B04","B05"},
            {"B06","B07","B08","B09","B10"},
            {"B11","B12","B13","B14","B15"},
            {"B16","B17","B18","B19","B20"}
    };

    private final Patient[][] bedOccupants = new Patient[ROWS][COLS];

    // Tracks which bed number is currently occupied by which patient ID
    // (null / absent = bed is available)
    private final Map<String, String> occupiedBeds = new LinkedHashMap<>(); // bedNumber -> patientId

    public BedManager() {
        int bedCount = 1;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                bedNumbers[row][col] = String.format("B%02d", bedCount);
                bedCount++;
            }
        }
    }

    /** Returns the full 4x5 grid of declared bed numbers. */
    public String[][] getBedLayout() {
        return bedNumbers;
    }

    /** Returns true if the given bed number exists in the ward (B01..B20). */
    public boolean isValidBedNumber(String bedNumber) {
        if (bedNumber == null) {
            return false;
        }
        for (String[] row : bedNumbers) {
            for (String bed : row) {
                if (bed.equals(bedNumber)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isBedAvailable(String bedNumber) {
        return isValidBedNumber(bedNumber) && !occupiedBeds.containsKey(bedNumber);
    }

    public boolean isBedOccupied(String bedNumber) {
        return occupiedBeds.containsKey(bedNumber);
    }

    /**
     * Allocates the given bed to the given patient ID.
     *
     * @throws IllegalArgumentException if the bed number does not exist
     * @throws IllegalStateException    if the bed is already occupied
     */
    public void allocateBed(String bedNumber, String patientId) {
        if (!isValidBedNumber(bedNumber)) {
            throw new IllegalArgumentException("Bed " + bedNumber + " does not exist in this ward.");
        }
        if (isBedOccupied(bedNumber)) {
            throw new IllegalStateException("Bed " + bedNumber + " is already occupied.");
        }
        occupiedBeds.put(bedNumber, patientId);
    }

    /** Releases the given bed (e.g. when a patient is discharged). */
    public void releaseBed(String bedNumber) {
        if (!isBedOccupied(bedNumber)) {
            throw new IllegalStateException("Bed " + bedNumber + " is not currently occupied.");
        }
        occupiedBeds.remove(bedNumber);
    }

    public int getOccupiedBedCount() {
        return occupiedBeds.size();
    }

    public int getAvailableBedCount() {
        return TOTAL_BEDS - occupiedBeds.size();
    }

    public double getOccupancyPercentage() {
        return (occupiedBeds.size() * 100.0) / TOTAL_BEDS;
    }

    public String getPatientIdForBed(String bedNumber) {
        return occupiedBeds.get(bedNumber);
    }

    /** Displays the full 4x5 ward layout, marking each bed Free/Occupied. */
    public void displayWardLayout() {
        System.out.println("\n=== Ward Layout (4 x 5) ===");
        for (String[] row : bedNumbers) {
            StringBuilder sb = new StringBuilder();
            for (String bed : row) {
                String status = isBedOccupied(bed) ? "(Occ)" : "(Free)";
                sb.append(bed).append(status).append("  ");
            }
            System.out.println(sb.toString().trim());
        }
    }

    public void displayAvailableBeds() {
        System.out.println("\n=== Available Beds ===");
        boolean any = false;
        for (String[] row : bedNumbers) {
            for (String bed : row) {
                if (!isBedOccupied(bed)) {
                    System.out.println(bed);
                    any = true;
                }
            }
        }
        if (!any) {
            System.out.println("No beds available.");
        }
    }

    public void displayOccupiedBeds() {
        System.out.println("\n=== Occupied Beds ===");
        if (occupiedBeds.isEmpty()) {
            System.out.println("No beds are currently occupied.");
            return;
        }
        for (Map.Entry<String, String> entry : occupiedBeds.entrySet()) {
            System.out.println(entry.getKey() + " -> Patient ID: " + entry.getValue());
        }
    }


}
