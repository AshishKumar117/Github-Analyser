import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RepoScorerTest {

    @Test
    void scoresAWellDocumentedRepoHigherThanABareRepo() {
        RepoScorer scorer = new RepoScorer();

        Repository goodRepo = new Repository();
        goodRepo.setName("excellent-project");
        goodRepo.setDescription("A polished utility");
        goodRepo.setStars(25);
        goodRepo.setHasReadme(true);
        goodRepo.setHasLicense(true);
        goodRepo.setCommitCount(20);
        goodRepo.setLastUpdated(Instant.now());
        Map<String, Long> languages = new LinkedHashMap<>();
        languages.put("Java", 1200L);
        languages.put("Python", 400L);
        goodRepo.setLanguages(languages);

        Repository bareRepo = new Repository();
        bareRepo.setName("minimal-project");
        bareRepo.setDescription("");
        bareRepo.setStars(0);
        bareRepo.setHasReadme(false);
        bareRepo.setHasLicense(false);
        bareRepo.setCommitCount(1);
        bareRepo.setLastUpdated(Instant.now().minusSeconds(60 * 60 * 24 * 200));
        bareRepo.setLanguages(Map.of("Java", 300L));

        double goodScore = scorer.scoreRepository(goodRepo);
        double bareScore = scorer.scoreRepository(bareRepo);

        assertTrue(goodScore > bareScore, "Well-documented and active repositories should score higher");
    }
}
