import java.util.Map;

public class SlotS extends Slot {
    public SlotS(String slotId, int level, Map<Gate, Integer> gateDistances, double pricePerHour) {
        super(slotId, level, gateDistances, pricePerHour);
    }

    @Override
    public double getPricePerHour() {
        return pricePerHour;
    }
}
