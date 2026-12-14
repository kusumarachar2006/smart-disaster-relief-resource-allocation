import java.util.ArrayList;
import java.util.List;

/**
 * Allocates resources using a Priority-Based Greedy Algorithm.
 * Sorts areas by Priority Score in descending order, then distributes resources.
 */
public class GreedyAllocator {

    private static long sortOps = 0;//Counts the number of operations performed during sorting for complexity analysis 

    /**
     * Executes the Greedy resource allocation.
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
        
        AllocationResult result = new AllocationResult("Greedy Resource Allocation");
        
        // Measure start state
        Runtime runtime = Runtime.getRuntime();
        runtime.gc(); // Suggest garbage collection for cleaner memory profiling
        long startMemory = runtime.totalMemory() - runtime.freeMemory();
        long startTime = System.nanoTime();

        long ops = 0;
        
        // 1. Copy the list of areas original list
        List<Area> sortedAreas = new ArrayList<>(areas);
        ops += sortedAreas.size(); // Copy operations

        // 2. Sort areas by Priority Score descending using a custom Merge Sort
        /*Area A → 60,Area B → 95,Area C → 75 
           Area B → 95,Area C → 75,Area A → 60*/
        sortOps = 0;
        mergeSort(sortedAreas, 0, sortedAreas.size() - 1);
        ops += sortOps;
         //store initial resources                                   
        // Keep track of original resources for utilization calculations
        int initialTotalResources = availableFood + availableWater + availableMedicine + availableTents;

        // 3. Greedy Allocation
        int currentFood = availableFood;
        int currentWater = availableWater;
        int currentMedicine = availableMedicine;
        int currentTents = availableTents;

        for (Area area : sortedAreas) {
            ops++; // loop iteration check

            // Determine allocation for each resource
            int allocFood = Math.min(area.getFoodDemand(), currentFood);
            int allocWater = Math.min(area.getWaterDemand(), currentWater);
            int allocMedicine = Math.min(area.getMedicineDemand(), currentMedicine);
            int allocTents = Math.min(area.getTentsDemand(), currentTents);
            
            ops += 4; // 4 Math.min comparison operations

            // Deduct allocated resources from current pool
            currentFood -= allocFood;
            currentWater -= allocWater;
            currentMedicine -= allocMedicine;
            currentTents -= allocTents;
            
            ops += 4; // 4 subtraction operations

            // Record the allocation
            result.addAllocation(area, allocFood, allocWater, allocMedicine, allocTents);
            ops++; // allocation record step
        }

        // Fill remaining unallocated areas with NONE status
        for (Area area : areas) {
            if (result.getStatus(area.getId()) == AllocationResult.Status.NONE) {
                // Check if it's actually in our allocation map, if not add it as 0s
                if (!result.getFoodAllocation().containsKey(area.getId())) {
                    result.addAllocation(area, 0, 0, 0, 0);
                }
            }
        }

        // Measure end state
        long endTime = System.nanoTime();
        //measure memory after allocation
        long endMemory = runtime.totalMemory() - runtime.freeMemory();

        // Calculate and set metrics
        result.setExecutionTimeNano(endTime - startTime);
        result.setMemoryUsedBytes(Math.max(0, endMemory - startMemory));
        result.setOperationsCount(ops);

        if (initialTotalResources > 0) {
            double utilization = ((double) result.getTotalResourcesAllocated() / initialTotalResources) * 100.0;
            result.setResourceUtilization(utilization);
        } else {
            result.setResourceUtilization(0.0);
        }

        return result;
    }

    /**
     * Custom Merge Sort implementation to sort Areas in descending order of priority.
     */
    private static void mergeSort(List<Area> list, int left, int right) {
        if (left < right) {
            sortOps++; // division operation
            int mid = left + (right - left) / 2;
            
            mergeSort(list, left, mid);
            mergeSort(list, mid + 1, right);
            
            merge(list, left, mid, right);
        }
    }

    private static void merge(List<Area> list, int left, int mid, int right) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        List<Area> L = new ArrayList<>(n1);
        List<Area> R = new ArrayList<>(n2);

        for (int i = 0; i < n1; i++) {
            sortOps++;
            L.add(list.get(left + i));
        }
        for (int j = 0; j < n2; j++) {
            sortOps++;
            R.add(list.get(mid + 1 + j));
        }

        int i = 0, j = 0;
        int k = left;

        while (i < n1 && j < n2) {
            sortOps++; // Comparison of priorities
            
            // Sort in DESCENDING order: highest priority first
            if (L.get(i).getPriorityScore() >= R.get(j).getPriorityScore()) {
                list.set(k, L.get(i));
                i++;
            } else {
                list.set(k, R.get(j));
                j++;
            }
            k++;
            sortOps++; // Set operation
        }

        while (i < n1) {
            sortOps++;
            list.set(k, L.get(i));
            i++;
            k++;
        }

        while (j < n2) {
            sortOps++;
            list.set(k, R.get(j));
            j++;
            k++;
        }
    }
}
