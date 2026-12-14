import java.util.ArrayList;
import java.util.List;

/**
 * Allocates resources using a 0/1 Knapsack Dynamic Programming Algorithm.
 * Maximizes the total priority score of allocated areas under the total resource weight limit.
 */
public class DPAllocator {

    /**
     * Executes the Dynamic Programming (0/1 Knapsack) resource allocation.
     * 
     * @param areas The list of affected areas.
     * @param availableFood Available food.
     * @param availableWater Available water.
     * @param availableMedicine Available medicine.
     * @param availableTents Available tents.
     * @return An AllocationResult containing allocation details and metrics.
     */
    public static AllocationResult allocate(List<Area> areas, 
                                            int availableFood, 
                                            int availableWater, 
                                            int availableMedicine, 
                                            int availableTents) {
        
        AllocationResult result = new AllocationResult("Dynamic Programming (0/1 Knapsack)");
        
        // Measure start state
        Runtime runtime = Runtime.getRuntime();
        runtime.gc(); // Suggest garbage collection for cleaner memory profiling
        long startMemory = runtime.totalMemory() - runtime.freeMemory();
        long startTime = System.nanoTime();

        long ops = 0;
        int n = areas.size();
        
        // Capacity W = Total available resources
        int W = availableFood + availableWater + availableMedicine + availableTents;

        // Weights: Total demand of each area
        int[] weights = new int[n];
        // Values: Priority score of each area
        int[] values = new int[n];

        for (int i = 0; i < n; i++) {
            ops++;
            weights[i] = areas.get(i).getTotalDemand();
            values[i] = areas.get(i).getPriorityScore();
        }

        // DP Table: dp[i][w] stores maximum priority score using first i items and weight limit w
        // To handle potential OutOfMemory, cap the capacity at a safe limit, e.g., 50,000.
        // The GUI inputs will enforce this, but let's add a check.
        int dpCapacity = Math.min(W, 100000);
        int[][] dp = new int[n + 1][dpCapacity + 1];
        ops += (long) (n + 1) * (dpCapacity + 1); // Allocation operations approximation

        // Build table dp[][] in bottom-up manner
        for (int i = 0; i <= n; i++) {
            for (int w = 0; w <= dpCapacity; w++) {
                ops++; // Table cell loop check
                if (i == 0 || w == 0) {
                    dp[i][w] = 0;
                } else if (weights[i - 1] <= w) {
                    ops++; // Addition and comparison
                    int includeVal = values[i - 1] + dp[i - 1][w - weights[i - 1]];
                    int excludeVal = dp[i - 1][w];
                    if (includeVal > excludeVal) {
                        dp[i][w] = includeVal;
                    } else {
                        dp[i][w] = excludeVal;
                    }
                } else {
                    dp[i][w] = dp[i - 1][w];
                }
            }
        }

        // Backtracking to find selected areas
        int w = dpCapacity;
        boolean[] selected = new boolean[n];
        for (int i = n; i > 0 && w > 0; i--) {
            ops++;
            // If the value comes from inclusion of item (i-1)
            if (dp[i][w] != dp[i - 1][w]) {
                selected[i - 1] = true;
                w -= weights[i - 1];
                ops++; // Subtraction
            }
        }

        // Sort the selected areas by Priority Score descending
        // to allocate actual individual resources to the most critical selected areas first.
        List<Area> selectedAreas = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            ops++;
            if (selected[i]) {
                selectedAreas.add(areas.get(i));
            }
        }
        
        // Simple inline selection sort (descending priority) on selected areas for allocation ordering
        for (int i = 0; i < selectedAreas.size() - 1; i++) {
            int maxIdx = i;
            for (int j = i + 1; j < selectedAreas.size(); j++) {
                ops++;
                if (selectedAreas.get(j).getPriorityScore() > selectedAreas.get(maxIdx).getPriorityScore()) {
                    maxIdx = j;
                }
            }
            if (maxIdx != i) {
                Area temp = selectedAreas.get(i);
                selectedAreas.set(i, selectedAreas.get(maxIdx));
                selectedAreas.set(maxIdx, temp);
                ops += 3; // Swaps
            }
        }

        // Allocate resources to selected areas in order of priority
        int currentFood = availableFood;
        int currentWater = availableWater;
        int currentMedicine = availableMedicine;
        int currentTents = availableTents;

        for (Area area : selectedAreas) {
            ops++;
            int allocFood = Math.min(area.getFoodDemand(), currentFood);
            int allocWater = Math.min(area.getWaterDemand(), currentWater);
            int allocMedicine = Math.min(area.getMedicineDemand(), currentMedicine);
            int allocTents = Math.min(area.getTentsDemand(), currentTents);
            ops += 4;

            currentFood -= allocFood;
            currentWater -= allocWater;
            currentMedicine -= allocMedicine;
            currentTents -= allocTents;
            ops += 4;

            result.addAllocation(area, allocFood, allocWater, allocMedicine, allocTents);
            ops++;
        }

        // Record non-selected areas as NONE status
        for (Area area : areas) {
            ops++;
            if (!result.getFoodAllocation().containsKey(area.getId())) {
                result.addAllocation(area, 0, 0, 0, 0);
            }
        }

        // Measure end state
        long endTime = System.nanoTime();
        long endMemory = runtime.totalMemory() - runtime.freeMemory();

        // Calculate and set metrics
        result.setExecutionTimeNano(endTime - startTime);
        
        // DP memory is dominated by the DP table
        long memoryDelta = endMemory - startMemory;
        // Estimate minimum memory using the table size as a fallback if JVM GC makes memoryDelta negative or 0
        long estimatedDPTableMemory = (long) (n + 1) * (dpCapacity + 1) * 4L; // 4 bytes per int
        result.setMemoryUsedBytes(Math.max(estimatedDPTableMemory, memoryDelta));
        result.setOperationsCount(ops);

        int initialTotalResources = availableFood + availableWater + availableMedicine + availableTents;
        if (initialTotalResources > 0) {
            double utilization = ((double) result.getTotalResourcesAllocated() / initialTotalResources) * 100.0;
            result.setResourceUtilization(utilization);
        } else {
            result.setResourceUtilization(0.0);
        }

        return result;
    }
}
