import java.time.Duration;
import java.time.LocalTime;

public class HourlyPricing implements PricingStrategy {
    @Override
    public double calculate(LocalTime entryTime, LocalTime exitTime, double pricePerHour) {
        long minutes = Duration.between(entryTime, exitTime).toMinutes();
        if (minutes <= 0) {
            return 0.0;
        }
        long hours = (minutes + 59) / 60;
        return hours * pricePerHour;
    }
}
