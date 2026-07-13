import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

/**
 * Calculates a quality score for a repository using weighted criteria.
 */
public class RepoScorer {

    /**
     * Score a single repository using the project's weighted rules.
     */
    public double scoreRepository(Repository repository) {
        if (repository == null)
            return 0.0;
        double score = 0.0;
        score += repository.isHasReadme() ? 15 : 0;
        score += repository.getDescription() != null && !repository.getDescription().isBlank() ? 10 : 0;
        score += Math.min(repository.getStars() * 2.0, 20.0);
        score += repository.isHasLicense() ? 5 : 0;

        int commitCount = repository.getCommitCount();
        if (commitCount <= 10)
            score += commitCount * 1.5;
        else
            score += 15;

        boolean recent = repository.getLastUpdated() != null
                && repository.getLastUpdated().isAfter(Instant.now().minus(90, ChronoUnit.DAYS));
        score += recent ? 15 : 0;

        Map<String, Long> languages = repository.getLanguages();
        score += languages != null && languages.size() > 1 ? 5 : 0;

        return score;
    }

    /**
     * Aggregate profile score (average of repo scores) — equal weight per repo.
     */
    public double aggregateProfileScore(List<Repository> repos) {
        if (repos == null || repos.isEmpty())
            return 0.0;
        double sum = 0.0;
        for (Repository r : repos)
            sum += scoreRepository(r);
        return sum / repos.size();
    }
}
