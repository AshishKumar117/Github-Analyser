import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Estimate skills from language byte counts and repository files.
 */
public class SkillEstimator {
    private final List<String> toolFiles = List.of("pom.xml", "package.json", "requirements.txt", "build.gradle");

    public Map<String, Object> estimate(Map<String, Long> languageBytes, List<String> repoFiles) {
        Map<String, Object> result = new LinkedHashMap<>();
        Map<String, Double> percentages = new LinkedHashMap<>();

        long total = languageBytes.values().stream().mapToLong(Long::longValue).sum();
        if (total <= 0) {
            percentages.put("No language data", 100.0);
            result.put("languageBreakdown", percentages);
            result.put("tools", new ArrayList<String>());
            return result;
        }

        for (Map.Entry<String, Long> entry : languageBytes.entrySet()) {
            percentages.put(entry.getKey(), Math.round((entry.getValue() * 10000.0 / total)) / 100.0);
        }

        List<String> tools = new ArrayList<>();
        if (repoFiles != null) {
            for (String file : repoFiles) {
                if (toolFiles.contains(file) && !tools.contains(file))
                    tools.add(file);
            }
        }

        result.put("languageBreakdown", percentages);
        result.put("tools", tools);
        return result;
    }
}
