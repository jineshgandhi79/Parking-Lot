import java.util.Map;

public abstract class Slot {
    private final String slotId;
    private final int level;
    private boolean available;
    private VehicleDetails parkedVehicle;
    private final Map<Gate, Integer> gateDistances;
    protected final double pricePerHour;

    protected Slot(String slotId, int level, Map<Gate, Integer> gateDistances, double pricePerHour) {
        this.slotId = slotId;
        this.level = level;
        this.available = true;
        this.gateDistances = gateDistances;
        this.pricePerHour = pricePerHour;
    }

    public String getSlotId() {
        return slotId;
    }

    public int getLevel() {
        return level;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public VehicleDetails getParkedVehicle() {
        return parkedVehicle;
    }

    public void setParkedVehicle(VehicleDetails parkedVehicle) {
        this.parkedVehicle = parkedVehicle;
    }

    public int distanceFrom(Gate gate) {
        return gateDistances.getOrDefault(gate, Integer.MAX_VALUE);
    }

    public Map<Gate, Integer> getGateDistances() {
        return gateDistances;
    }

    public abstract double getPricePerHour();
}
