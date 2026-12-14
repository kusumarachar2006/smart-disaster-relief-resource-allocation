import java.util.ArrayList;
import java.util.List;

/**
 * Command-line test harness to verify the correctness and performance of the
 * resource allocation algorithms without launching the Swing GUI.
 */
public class AlgorithmTest {

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("   SMART DISASTER RELIEF RESOURCE ALLOCATION    ");
        System.out.println("         ALGORITHM CORRECTNESS TEST             ");
        System.out.println("=================================================");

        // 1. Setup Test Case (Simulated Flood)
        int foodAvailable = 2000;
        int waterAvailable = 2000;
        int medicineAvailable = 1000;
        int tentsAvailable = 500;

        List<Area> areas = new ArrayList<>();
        areas.add(new Area("T1", "Downtown (Epicenter)", 10000, "High", 700, 700, 400, 200));
        areas.add(new Area("T2", "North Suburb Slums", 6000, "High", 500, 500, 300, 150));
        areas.add(new Area("T3", "East Valley Suburb", 4000, "Medium", 300, 300, 200, 100));
        areas.add(new Area("T4", "South Hills Village", 2000, "Low", 150, 150, 100, 50));
        areas.add(new Area("T5", "West Coast Harbor", 800, "Low", 100, 100, 50, 20));

        System.out.println("\n--- Disaster Scenario: Severe Flood ---");
        System.out.printf("Available Resources: Food=%d, Water=%d, Medicine=%d, Tents=%d (Total Weight Capacity = %d)\n",
                foodAvailable, waterAvailable, medicineAvailable, tentsAvailable,
                (foodAvailable + waterAvailable + medicineAvailable + tentsAvailable));
        
        System.out.println("\nAffected Areas List:");
        for (Area area : areas) {
            System.out.printf("- %s | Priority Score: %d | Total Demand: %d\n",
                    area.getName(), area.getPriorityScore(), area.getTotalDemand());
        }

        // 2. Execute Greedy Algorithm
        System.out.println("\n-------------------------------------------------");
        System.out.println("Executing Priority-Based Greedy Algorithm...");
        System.out.println("-------------------------------------------------");
        
        AllocationResult greedyRes = GreedyAllocator.allocate(
                areas, foodAvailable, waterAvailable, medicineAvailable, tentsAvailable);
        
        printResultDetails(greedyRes, areas);

        // 3. Execute Dynamic Programming Algorithm
        System.out.println("\n-------------------------------------------------");
        System.out.println("Executing 0/1 Knapsack Dynamic Programming...");
        System.out.println("-------------------------------------------------");
        
        AllocationResult dpRes = DPAllocator.allocate(
                areas, foodAvailable, waterAvailable, medicineAvailable, tentsAvailable);
        
        printResultDetails(dpRes, areas);

        // 4. Performance Metrics Comparison Summary
        System.out.println("\n=================================================");
        System.out.println("        ALGORITHM PERFORMANCE COMPARISON         ");
        System.out.println("=================================================");
        System.out.printf("%-20s %-15s %-15s\n", "Metric", "Greedy", "Dynamic Programming");
        System.out.println("-------------------------------------------------");
        System.out.printf("%-20s %-15s %-15s\n", "Time Complexity", "O(N log N)", "O(N * W)");
        System.out.printf("%-20s %-15s %-15s\n", "Space Complexity", "O(1)", "O(N * W)");
        System.out.printf("%-20s %,d ns %-15s %,d ns\n", "Execution Time", greedyRes.getExecutionTimeNano(), "", dpRes.getExecutionTimeNano());
        System.out.printf("%-20s %,d Bytes %-10s %,d Bytes\n", "Memory Footprint", greedyRes.getMemoryUsedBytes(), "", dpRes.getMemoryUsedBytes());
        System.out.printf("%-20s %,d ops %-12s %,d ops\n", "Operations Count", greedyRes.getOperationsCount(), "", dpRes.getOperationsCount());
        System.out.printf("%-20s %.2f%% %-17s %.2f%%\n", "Resource Util.", greedyRes.getResourceUtilization(), "", dpRes.getResourceUtilization());
        
        // 5. Test Exporting
        System.out.println("\nTesting CSV Export...");
        boolean exportSuccess = CSVExporter.exportToCSV("Flood", "High", 22800, greedyRes, dpRes);
        if (exportSuccess) {
            System.out.println("CSV export successful! Row appended to results.csv.");
        } else {
            System.err.println("CSV export failed.");
        }
        
        System.out.println("\n=================================================");
        System.out.println("      TEST COMPLETED SUCCESSFULLY                ");
        System.out.println("=================================================");
    }

    private static void printResultDetails(AllocationResult result, List<Area> areas) {
        System.out.println("Allocations:");
        List<String> unallocated = new ArrayList<>();
        for (Area area : areas) {
            String areaId = area.getId();
            System.out.printf("  - Area: %-25s | Status: %-8s | Allocated: Food=%d, Water=%d, Med=%d, Tents=%d\n",
                    area.getName(),
                    result.getStatus(areaId),
                    result.getFoodAllocated(areaId),
                    result.getWaterAllocated(areaId),
                    result.getMedicineAllocated(areaId),
                    result.getTentsAllocated(areaId));
            if (result.getStatus(areaId) == AllocationResult.Status.NONE) {
                unallocated.add(area.getName());
            }
        }
        System.out.printf("Total Resources Distributed: Food=%d, Water=%d, Medicine=%d, Tents=%d (Total = %d)\n",
                result.getTotalFoodAllocated(), result.getTotalWaterAllocated(),
                result.getTotalMedicineAllocated(), result.getTotalTentsAllocated(),
                result.getTotalResourcesAllocated());
        System.out.printf("Resource Utilization: %.2f%%\n", result.getResourceUtilization());
        System.out.printf("Unallocated Areas: %s\n", unallocated.isEmpty() ? "None" : String.join(", ", unallocated));
    }
}
