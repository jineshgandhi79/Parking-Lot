import java.time.LocalTime;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Gate g1 = new Gate(1);
        Gate g2 = new Gate(2);
        Gate g3 = new Gate(3);
        List<Gate> gates = Arrays.asList(g1, g2, g3);

        Map<Integer, Map<SlotType, Integer>> levelMapping = new HashMap<>();
        Map<SlotType, Integer> level1 = new HashMap<>();
        level1.put(SlotType.S, 2);
        level1.put(SlotType.M, 2);
        level1.put(SlotType.L, 1);
        Map<SlotType, Integer> level2 = new HashMap<>();
        level2.put(SlotType.S, 1);
        level2.put(SlotType.M, 1);
        level2.put(SlotType.L, 1);
        levelMapping.put(1, level1);
        levelMapping.put(2, level2);

        Map<SlotType, Double> prices = new HashMap<>();
        prices.put(SlotType.S, 10.0);
        prices.put(SlotType.M, 20.0);
        prices.put(SlotType.L, 30.0);

        Map<Gate, Map<String, Integer>> distances = new HashMap<>();

        List<String> allSlotIds = new ArrayList<>();
        for (int level = 1; level <= 2; level++) {
            Map<SlotType, Integer> counts = level == 1 ? level1 : level2;
            for (SlotType type : SlotType.values()) {
                int count = counts.getOrDefault(type, 0);
                for (int i = 1; i <= count; i++) {
                    allSlotIds.add(String.format("L%d-%s-%d", level, type, i));
                }
            }
        }

        for (Gate gate : gates) {
            Map<String, Integer> map = new HashMap<>();
            int base = gate.getId() * 10;
            int idx = 0;
            for (String slotId : allSlotIds) {
                map.put(slotId, base + idx);
                idx++;
            }
            distances.put(gate, map);
        }

        PricingStrategy pricing = new HourlyPricing();

        ParkingLot lot = ParkingLotFactory.create(2, levelMapping, gates, distances, prices, pricing);

        VehicleDetails bike = new VehicleDetails("BIKE-001", VehicleType.TWO_WHEELER, "Alice");
        VehicleDetails car = new VehicleDetails("CAR-001", VehicleType.FOUR_M, "Bob");

        LocalTime now = LocalTime.now();

        Ticket t1 = lot.park(bike, now.minusMinutes(70), g1, SlotType.S);
        System.out.println("Parked bike at " + t1.getSlotId());

        Ticket t2 = lot.park(car, now.minusMinutes(125), g2, SlotType.M);
        System.out.println("Parked car at " + t2.getSlotId());

        System.out.println("Status after parking: " + lot.status());

        int fee1 = lot.exit(t1, now);
        System.out.println("Fee for bike: " + fee1);

        int fee2 = lot.exit(t2, now.plusMinutes(10));
        System.out.println("Fee for car: " + fee2);

        System.out.println("Status after exit: " + lot.status());
    }
}
