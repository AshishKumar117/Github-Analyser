import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkillEstimatorTest {

    @Test
    void estimatesLanguageBreakdownAndTools() {
        SkillEstimator estimator = new SkillEstimator();
        Map<String, Object> result = estimator.estimate(
                Map.of("Java", 300L, "Python", 100L),
                List.of("pom.xml", "README.md", "build.gradle"));

        Map<String, Double> breakdown = (Map<String, Double>) result.get("languageBreakdown");
        assertEquals(75.0, breakdown.get("Java"));
        assertEquals(25.0, breakdown.get("Python"));
        assertTrue(((List<String>) result.get("tools")).contains("pom.xml"));
        assertTrue(((List<String>) result.get("tools")).contains("build.gradle"));
    }
}
