import java.util.*;

public class ParkingLotFactory {
    public static ParkingLot create(int levels,
                                    Map<Integer, Map<SlotType, Integer>> levelSlotMapping,
                                    List<Gate> gates,
                                    Map<Gate, Map<String, Integer>> gateSlotDistances,
                                    Map<SlotType, Double> pricesPerHour,
                                    PricingStrategy pricingStrategy) {
        Map<String, Slot> slotRegistry = new HashMap<>();
        List<Slot> allSlots = new ArrayList<>();

        for (int level = 1; level <= levels; level++) {
            Map<SlotType, Integer> counts = levelSlotMapping.getOrDefault(level, Collections.emptyMap());
            for (SlotType type : SlotType.values()) {
                int count = counts.getOrDefault(type, 0);
                for (int i = 1; i <= count; i++) {
                    String slotId = String.format("L%d-%s-%d", level, type, i);
                    Map<Gate, Integer> distancesForSlot = new HashMap<>();
                    for (Gate gate : gates) {
                        Map<String, Integer> distances = gateSlotDistances.getOrDefault(gate, Collections.emptyMap());
                        int d = distances.getOrDefault(slotId, Integer.MAX_VALUE);
                        distancesForSlot.put(gate, d);
                    }
                    double price = pricesPerHour.getOrDefault(type, 0.0);
                    Slot slot;
                    switch (type) {
                        case S:
                            slot = new SlotS(slotId, level, distancesForSlot, price);
                            break;
                        case M:
                            slot = new SlotM(slotId, level, distancesForSlot, price);
                            break;
                        default:
                            slot = new SlotL(slotId, level, distancesForSlot, price);
                    }
                    slotRegistry.put(slotId, slot);
                    allSlots.add(slot);
                }
            }
        }

        Map<Gate, PriorityQueue<Slot>> sSlots = new HashMap<>();
        Map<Gate, PriorityQueue<Slot>> mSlots = new HashMap<>();
        Map<Gate, PriorityQueue<Slot>> lSlots = new HashMap<>();

        for (Gate gate : gates) {
            PriorityQueue<Slot> sQ = new PriorityQueue<>(Comparator.comparingInt((Slot s) -> s.distanceFrom(gate)).thenComparing(Slot::getSlotId));
            PriorityQueue<Slot> mQ = new PriorityQueue<>(Comparator.comparingInt((Slot s) -> s.distanceFrom(gate)).thenComparing(Slot::getSlotId));
            PriorityQueue<Slot> lQ = new PriorityQueue<>(Comparator.comparingInt((Slot s) -> s.distanceFrom(gate)).thenComparing(Slot::getSlotId));
            for (Slot slot : allSlots) {
                if (!slot.isAvailable()) continue;
                if (slot instanceof SlotS) sQ.add(slot);
                if (slot instanceof SlotM) mQ.add(slot);
                if (slot instanceof SlotL) lQ.add(slot);
            }
            sSlots.put(gate, sQ);
            mSlots.put(gate, mQ);
            lSlots.put(gate, lQ);
        }

        return new ParkingLot(sSlots, mSlots, lSlots, slotRegistry, pricingStrategy);
    }
}
