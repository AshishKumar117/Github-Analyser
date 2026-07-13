import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ActivityAnalyzerTest {

    @Test
    void reportsUsefulActivitySummary() {
        ActivityAnalyzer analyzer = new ActivityAnalyzer();
        Map<String, Object> result = analyzer.analyze(List.of(
                Instant.parse("2024-01-01T10:00:00Z"),
                Instant.parse("2024-01-02T10:00:00Z"),
                Instant.parse("2024-01-03T11:00:00Z")));

        assertTrue(result.get("commitFrequency").toString().contains("commits/day"));
        assertTrue(result.get("mostActivePeriod").toString().contains(":"));
        assertTrue(result.get("consistency").toString().length() > 0);
    }
}
