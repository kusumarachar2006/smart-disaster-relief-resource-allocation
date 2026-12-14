import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Stores the results and performance metrics of a resource allocation run.
 */
public class AllocationResult {
    public enum Status {
        FULL,       // All demands of the area were met
        PARTIAL,    // Some resources were allocated, but did not meet full demands
        NONE        // No resources could be allocated
    }

    private final String algorithmName;
    private final List<Area> allocatedAreas;
    
    // Resource allocation breakdown per area ID
    private final Map<String, Integer> foodAllocation;
    private final Map<String, Integer> waterAllocation;
    private final Map<String, Integer> medicineAllocation;
    private final Map<String, Integer> tentsAllocation;
    private final Map<String, Status> allocationStatus;

    // Aggregates
    private int totalFoodAllocated = 0;
    private int totalWaterAllocated = 0;
    private int totalMedicineAllocated = 0;
    private int totalTentsAllocated = 0;

    // Performance Metrics
    private long executionTimeNano = 0;
    private long memoryUsedBytes = 0;
    private long operationsCount = 0;
    private double resourceUtilization = 0.0; // percentage

    public AllocationResult(String algorithmName) {
        this.algorithmName = algorithmName;
        this.allocatedAreas = new ArrayList<>();
        this.foodAllocation = new HashMap<>();
        this.waterAllocation = new HashMap<>();
        this.medicineAllocation = new HashMap<>();
        this.tentsAllocation = new HashMap<>();
        this.allocationStatus = new HashMap<>();
    }

    public void addAllocation(Area area, int food, int water, int medicine, int tents) {
        String areaId = area.getId();
        foodAllocation.put(areaId, food);
        waterAllocation.put(areaId, water);
        medicineAllocation.put(areaId, medicine);
        tentsAllocation.put(areaId, tents);

        totalFoodAllocated += food;
        totalWaterAllocated += water;
        totalMedicineAllocated += medicine;
        totalTentsAllocated += tents;

        int totalAllocated = food + water + medicine + tents;
        int totalDemanded = area.getTotalDemand();

        if (totalAllocated == 0) {
            allocationStatus.put(areaId, Status.NONE);
        } else if (totalAllocated >= totalDemanded) {
            allocationStatus.put(areaId, Status.FULL);
            allocatedAreas.add(area);
        } else {
            allocationStatus.put(areaId, Status.PARTIAL);
            allocatedAreas.add(area);
        }
    }

    // Getters and Setters for metrics
    public String getAlgorithmName() { return algorithmName; }
    public List<Area> getAllocatedAreas() { return allocatedAreas; }
    public Map<String, Integer> getFoodAllocation() { return foodAllocation; }
    public Map<String, Integer> getWaterAllocation() { return waterAllocation; }
    public Map<String, Integer> getMedicineAllocation() { return medicineAllocation; }
    public Map<String, Integer> getTentsAllocation() { return tentsAllocation; }
    public Map<String, Status> getAllocationStatus() { return allocationStatus; }

    public int getFoodAllocated(String areaId) { return foodAllocation.getOrDefault(areaId, 0); }
    public int getWaterAllocated(String areaId) { return waterAllocation.getOrDefault(areaId, 0); }
    public int getMedicineAllocated(String areaId) { return medicineAllocation.getOrDefault(areaId, 0); }
    public int getTentsAllocated(String areaId) { return tentsAllocation.getOrDefault(areaId, 0); }
    public Status getStatus(String areaId) { return allocationStatus.getOrDefault(areaId, Status.NONE); }

    public int getTotalFoodAllocated() { return totalFoodAllocated; }
    public int getTotalWaterAllocated() { return totalWaterAllocated; }
    public int getTotalMedicineAllocated() { return totalMedicineAllocated; }
    public int getTotalTentsAllocated() { return totalTentsAllocated; }
    public int getTotalResourcesAllocated() {
        return totalFoodAllocated + totalWaterAllocated + totalMedicineAllocated + totalTentsAllocated;
    }

    public long getExecutionTimeNano() { return executionTimeNano; }
    public void setExecutionTimeNano(long executionTimeNano) { this.executionTimeNano = executionTimeNano; }

    public long getMemoryUsedBytes() { return memoryUsedBytes; }
    public void setMemoryUsedBytes(long memoryUsedBytes) { this.memoryUsedBytes = memoryUsedBytes; }

    public long getOperationsCount() { return operationsCount; }
    public void setOperationsCount(long operationsCount) { this.operationsCount = operationsCount; }

    public double getResourceUtilization() { return resourceUtilization; }
    public void setResourceUtilization(double resourceUtilization) { this.resourceUtilization = resourceUtilization; }
}
