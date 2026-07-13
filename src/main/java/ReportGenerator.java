import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class ReportGenerator {
    public String generate(UserProfile profile, List<Repository> repositories, double overallScore,
            Map<String, Object> activity, Map<String, Object> skills) {
        StringBuilder report = new StringBuilder();
        report.append("# GitHub Portfolio Report\n\n");
        report.append("## Profile Summary\n");
        report.append("- Username: ").append(profile.getUsername()).append("\n");
        report.append("- Bio: ").append(profile.getBio()).append("\n");
        report.append("- Followers: ").append(profile.getFollowers()).append("\n");
        report.append("- Account age: ").append(profile.getAccountAgeDescription()).append("\n");
        report.append("- Public repositories: ").append(profile.getPublicRepos()).append("\n\n");

        report.append("## Portfolio Quality\n");
        report.append("Overall score: ").append(String.format("%.2f/100", overallScore)).append("\n");
        report.append("This score blends documentation, maintenance, popularity, and language breadth.\n\n");

        report.append("## Top Repositories\n");
        List<Repository> ranked = repositories.stream()
                .sorted(Comparator.comparingDouble((Repository repo) -> new RepoScorer().scoreRepository(repo))
                        .reversed())
                .limit(3)
                .toList();
        for (Repository repository : ranked) {
            double score = new RepoScorer().scoreRepository(repository);
            report.append("- ").append(repository.getName()).append(" (score: ").append(String.format("%.2f", score))
                    .append(")\n");
            report.append("  - Description: ").append(repository.getDescription().isBlank() ? "missing" : "present")
                    .append("\n");
            report.append("  - README: ").append(repository.isHasReadme() ? "yes" : "no").append("\n");
            report.append("  - License: ").append(repository.isHasLicense() ? "yes" : "no").append("\n");
            report.append("  - Stars: ").append(repository.getStars()).append("\n");
        }
        report.append("\n");

        report.append("## Skill Breakdown\n");
        Map<String, Double> languageBreakdown = (Map<String, Double>) skills.get("languageBreakdown");
        for (Map.Entry<String, Double> entry : languageBreakdown.entrySet()) {
            report.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append("%\n");
        }
        report.append("\n");

        report.append("## Activity Summary\n");
        report.append("- Commit frequency: ").append(activity.get("commitFrequency")).append("\n");
        report.append("- Most active period: ").append(activity.get("mostActivePeriod")).append("\n");
        report.append("- Consistency: ").append(activity.get("consistency")).append("\n");
        return report.toString();
    }
}
