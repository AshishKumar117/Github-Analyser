import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Analyze commit timestamps to derive frequency, most active period and
 * consistency.
 */
public class ActivityAnalyzer {
    public Map<String, Object> analyze(List<Instant> commits) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (commits == null || commits.isEmpty()) {
            result.put("commitFrequency", "No commits recorded");
            result.put("mostActivePeriod", "No data");
            result.put("consistency", "No activity data");
            return result;
        }

        Instant min = commits.stream().min(Instant::compareTo).orElse(Instant.now());
        Instant max = commits.stream().max(Instant::compareTo).orElse(Instant.now());
        long days = Math.max(1, java.time.Duration.between(min, max).toDays());
        double perDay = commits.size() / (double) days;
        result.put("commitFrequency", String.format("%.2f commits/day over %d days", perDay, days));

        Map<Integer, Integer> hourCounts = new java.util.HashMap<>();
        for (Instant i : commits) {
            int hour = ZonedDateTime.ofInstant(i, ZoneId.systemDefault()).getHour();
            hourCounts.put(hour, hourCounts.getOrDefault(hour, 0) + 1);
        }
        int best = hourCounts.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(0);
        result.put("mostActivePeriod", best + ":00 - " + ((best + 1) % 24) + ":00");

        result.put("consistency", commits.size() >= 10 ? "Steady activity" : "Limited activity");
        return result;
    }
}
