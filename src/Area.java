/**
 * Represents a disaster-affected area requiring relief resources.
 */
public class Area {
    private final String id;
    private final String name;
    private final int population;
    private final String severity; // "Low", "Medium", "High"
    private final int foodDemand;
    private final int waterDemand;
    private final int medicineDemand;
    private final int tentsDemand;

    public Area(String id, String name, int population, String severity, 
                int foodDemand, int waterDemand, int medicineDemand, int tentsDemand) {
        this.id = id;
        this.name = name;
        this.population = population;
        this.severity = severity;
        this.foodDemand = foodDemand;
        this.waterDemand = waterDemand;
        this.medicineDemand = medicineDemand;
        this.tentsDemand = tentsDemand;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getPopulation() {
        return population;
    }

    public String getSeverity() {
        return severity;
    }

    public int getFoodDemand() {
        return foodDemand;
    }

    public int getWaterDemand() {
        return waterDemand;
    }

    public int getMedicineDemand() {
        return medicineDemand;
    }

    public int getTentsDemand() {
        return tentsDemand;
    }

    /**
     * Calculates the total resource demand of this area.
     * Used as the weight of this item in the Knapsack DP algorithm.
     */
    public int getTotalDemand() {
        return foodDemand + waterDemand + medicineDemand + tentsDemand;
    }

    /**
     * Calculates a Priority Score based on Severity, Population, and Total Demand.
     * High priority values indicate higher urgency.
     */
    public int getPriorityScore() {
        int severityVal;
        switch (severity.trim().toLowerCase()) {
            case "high":
                severityVal = 3;
                break;
            case "medium":
            case "med":
                severityVal = 2;
                break;
            case "low":
            default:
                severityVal = 1;
                break;
        }

        // Formula: Priority = (Severity * 150) + (Population / 10) + (TotalDemand / 2)
        // This ensures severity is the dominant factor, followed by population size and resource demand.
        return (severityVal * 150) + (population / 10) + (getTotalDemand() / 2);
    }

    @Override
    public String toString() {
        return String.format("%s (%s Severity, Pop: %d, Demand: %d, Priority: %d)",
                name, severity, population, getTotalDemand(), getPriorityScore());
    }
}
