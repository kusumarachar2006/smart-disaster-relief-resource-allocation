import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Handles exporting algorithm comparison data to a CSV file.
 * The CSV file is compatible with Microsoft Power BI.
 */
public class CSVExporter {

    private static final String CSV_FILE_NAME = "results.csv";
    private static final String HEADER = "DisasterType,Severity,AffectedPopulation,Algorithm,ExecutionTime,MemoryUsage,Operations,TimeComplexity,SpaceComplexity,ResourceUtilization,Winner";

    /**
     * Appends a run's results to the CSV file.
     * 
     * @param disasterType Type of disaster (e.g., Flood, Earthquake).
     * @param severity Overall severity level (e.g., Low, Medium, High).
     * @param totalPopulation Total affected population.
     * @param greedyResult Result of the Greedy run.
     * @param dpResult Result of the DP run.
     * @return true if export succeeded, false otherwise.
     */
    public static boolean exportToCSV(String disasterType, 
                                      String severity, 
                                      int totalPopulation, 
                                      AllocationResult greedyResult, 
                                      AllocationResult dpResult) {
        
        File csvFile = new File(CSV_FILE_NAME);
        boolean isNewFile = !csvFile.exists();

        // Determine the winner dynamically
        // If DP allocates more resources, it wins on utilization.
        // If they allocate the same, Greedy wins on speed (lower execution time).
        String winner;
        if (dpResult.getResourceUtilization() > greedyResult.getResourceUtilization()) {
            winner = "Dynamic Programming (Optimal)";
        } else if (greedyResult.getResourceUtilization() > dpResult.getResourceUtilization()) {
            winner = "Greedy (Optimal)";
        } else {
            winner = "Greedy (Fastest)";
        }

        try (FileWriter fw = new FileWriter(csvFile, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            
            if (isNewFile) {
                bw.write(HEADER);
                bw.newLine();
            }

            // 1. Write Greedy row
            String greedyRow = String.format("%s,%s,%d,%s,%d,%d,%d,%s,%s,%.2f,%s",
                    escapeCSV(disasterType),
                    escapeCSV(severity),
                    totalPopulation,
                    "Greedy",
                    greedyResult.getExecutionTimeNano(),
                    greedyResult.getMemoryUsedBytes(),
                    greedyResult.getOperationsCount(),
                    "O(N log N)",
                    "O(1)",
                    greedyResult.getResourceUtilization(),
                    winner
            );
            bw.write(greedyRow);
            bw.newLine();

            // 2. Write DP row
            String dpRow = String.format("%s,%s,%d,%s,%d,%d,%d,%s,%s,%.2f,%s",
                    escapeCSV(disasterType),
                    escapeCSV(severity),
                    totalPopulation,
                    "Dynamic Programming",
                    dpResult.getExecutionTimeNano(),
                    dpResult.getMemoryUsedBytes(),
                    dpResult.getOperationsCount(),
                    "O(N * W)",
                    "O(N * W)",
                    dpResult.getResourceUtilization(),
                    winner
            );
            bw.write(dpRow);
            bw.newLine();

            return true;
        } catch (IOException e) {
            System.err.println("Error writing to CSV file: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Escapes values containing commas or quotes for CSV safety.
     */
    private static String escapeCSV(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
