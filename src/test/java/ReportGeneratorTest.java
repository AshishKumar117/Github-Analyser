import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportGeneratorTest {

    @Test
    void generatesReadableMarkdownReport() {
        UserProfile profile = new UserProfile();
        profile.setUsername("octocat");
        profile.setFollowers(42);
        profile.setPublicRepos(3);
        profile.setCreatedAt(Instant.parse("2020-01-01T00:00:00Z"));

        Repository repository = new Repository();
        repository.setName("sample");
        repository.setDescription("demo");
        repository.setHasReadme(true);
        repository.setHasLicense(true);
        repository.setStars(10);
        repository.setCommitCount(5);
        repository.setLastUpdated(Instant.now());
        repository.setLanguages(Map.of("Java", 100L, "Python", 50L));

        ReportGenerator generator = new ReportGenerator();
        String report = generator.generate(
                profile,
                List.of(repository),
                55.5,
                Map.of("commitFrequency", "1.00 commits/day", "mostActivePeriod", "10:00 - 11:00", "consistency",
                        "Steady activity"),
                Map.of("languageBreakdown", Map.of("Java", 66.67, "Python", 33.33), "tools", List.of("pom.xml")));

        assertTrue(report.contains("GitHub Portfolio Report"));
        assertTrue(report.contains("octocat"));
        assertTrue(report.contains("sample"));
    }
}
