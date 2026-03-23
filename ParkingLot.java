import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class ParkingLot {
    private final Map<Gate, PriorityQueue<Slot>> sSlots;
    private final Map<Gate, PriorityQueue<Slot>> mSlots;
    private final Map<Gate, PriorityQueue<Slot>> lSlots;
    private final PricingStrategy pricingStrategy;
    private final Map<String, Slot> slotRegistry;

    public ParkingLot(Map<Gate, PriorityQueue<Slot>> sSlots,
                      Map<Gate, PriorityQueue<Slot>> mSlots,
                      Map<Gate, PriorityQueue<Slot>> lSlots,
                      Map<String, Slot> slotRegistry,
                      PricingStrategy pricingStrategy) {
        this.sSlots = new HashMap<>(sSlots);
        this.mSlots = new HashMap<>(mSlots);
        this.lSlots = new HashMap<>(lSlots);
        this.slotRegistry = new HashMap<>(slotRegistry);
        this.pricingStrategy = pricingStrategy;
    }

    public Ticket park(VehicleDetails vehicle, LocalTime entryTime, Gate entryGate, SlotType requestedType) {
        validateCompatibility(vehicle.getType(), requestedType);
        PriorityQueue<Slot> queue = queueFor(entryGate, requestedType);
        if (queue == null || queue.isEmpty()) {
            throw new NoSlotAvailableException("No slot available for type " + requestedType);
        }
        Slot slot = queue.poll();
        if (slot == null) {
            throw new NoSlotAvailableException("No slot available for type " + requestedType);
        }
        removeFromAllQueues(slot, requestedType);
        slot.setAvailable(false);
        slot.setParkedVehicle(vehicle);
        return new Ticket(slot.getSlotId(), requestedType, slot.getLevel(), vehicle, entryGate, entryTime);
    }

    private void validateCompatibility(VehicleType vehicleType, SlotType requestedType) {
        switch (requestedType) {
            case S:
                if (vehicleType != VehicleType.TWO_WHEELER) throw new IncompatibleVehicleException("S fits only TWO_WHEELER");
                break;
            case M:
                if (!(vehicleType == VehicleType.TWO_WHEELER || vehicleType == VehicleType.FOUR_M))
                    throw new IncompatibleVehicleException("M fits TWO_WHEELER and FOUR_M");
                break;
            case L:
                break;
        }
    }

    private PriorityQueue<Slot> queueFor(Gate gate, SlotType type) {
        switch (type) {
            case S:
                return sSlots.get(gate);
            case M:
                return mSlots.get(gate);
            case L:
                return lSlots.get(gate);
            default:
                return null;
        }
    }

    private void removeFromAllQueues(Slot slot, SlotType type) {
        for (Map.Entry<Gate, PriorityQueue<Slot>> e : sSlots.entrySet()) {
            if (type == SlotType.S) e.getValue().remove(slot);
        }
        for (Map.Entry<Gate, PriorityQueue<Slot>> e : mSlots.entrySet()) {
            if (type == SlotType.M) e.getValue().remove(slot);
        }
        for (Map.Entry<Gate, PriorityQueue<Slot>> e : lSlots.entrySet()) {
            if (type == SlotType.L) e.getValue().remove(slot);
        }
    }

    public Map<SlotType, Integer> status() {
        Map<SlotType, Integer> counts = new HashMap<>();
        counts.put(SlotType.S, 0);
        counts.put(SlotType.M, 0);
        counts.put(SlotType.L, 0);
        for (Slot slot : slotRegistry.values()) {
            if (slot.isAvailable()) {
                if (slot instanceof SlotS) counts.put(SlotType.S, counts.get(SlotType.S) + 1);
                else if (slot instanceof SlotM) counts.put(SlotType.M, counts.get(SlotType.M) + 1);
                else if (slot instanceof SlotL) counts.put(SlotType.L, counts.get(SlotType.L) + 1);
            }
        }
        return counts;
    }

    public int exit(Ticket ticket, LocalTime exitTime) {
        Slot slot = slotRegistry.get(ticket.getSlotId());
        if (slot == null) throw new InvalidTicketException("Invalid ticket: slot not found");
        double fee = pricingStrategy.calculate(ticket.getEntryTime(), exitTime, slot.getPricePerHour());
        slot.setParkedVehicle(null);
        slot.setAvailable(true);
        reinsertToAllQueues(slot);
        return (int) Math.round(fee);
    }

    private void reinsertToAllQueues(Slot slot) {
        for (Map.Entry<Gate, PriorityQueue<Slot>> e : sSlots.entrySet()) {
            if (slot instanceof SlotS) e.getValue().add(slot);
        }
        for (Map.Entry<Gate, PriorityQueue<Slot>> e : mSlots.entrySet()) {
            if (slot instanceof SlotM) e.getValue().add(slot);
        }
        for (Map.Entry<Gate, PriorityQueue<Slot>> e : lSlots.entrySet()) {
            if (slot instanceof SlotL) e.getValue().add(slot);
        }
    }

    public Map<String, Slot> getSlotRegistry() {
        return new HashMap<>(slotRegistry);
    }
}
