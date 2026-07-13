import java.time.Instant;
import java.util.Collections;
import java.util.Map;

public class Repository {
    private String name;
    private String description;
    private int stars;
    private boolean hasReadme;
    private boolean hasLicense;
    private Map<String, Long> languages = Collections.emptyMap();
    private int commitCount;
    private Instant lastUpdated;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description == null ? "" : description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getStars() {
        return stars;
    }

    public void setStars(int stars) {
        this.stars = stars;
    }

    public boolean isHasReadme() {
        return hasReadme;
    }

    public void setHasReadme(boolean hasReadme) {
        this.hasReadme = hasReadme;
    }

    public boolean isHasLicense() {
        return hasLicense;
    }

    public void setHasLicense(boolean hasLicense) {
        this.hasLicense = hasLicense;
    }

    public Map<String, Long> getLanguages() {
        return languages;
    }

    public void setLanguages(Map<String, Long> languages) {
        this.languages = languages == null ? Collections.emptyMap() : languages;
    }

    public int getCommitCount() {
        return commitCount;
    }

    public void setCommitCount(int commitCount) {
        this.commitCount = commitCount;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public static Repository fromMap(Map<String, Object> values) {
        Repository repository = new Repository();
        if (values == null) {
            return repository;
        }
        repository.setName((String) values.get("name"));
        repository.setDescription((String) values.get("description"));
        repository.setStars(((Number) values.getOrDefault("stargazers_count", 0)).intValue());
        repository.setHasReadme(Boolean.TRUE.equals(values.get("has_readme")));
        repository.setHasLicense(Boolean.TRUE.equals(values.get("has_license")));

        Object updatedAt = values.get("updated_at");
        if (updatedAt instanceof String value) {
            repository.setLastUpdated(Instant.parse(value));
        }

        Object languages = values.get("languages");
        if (languages instanceof Map<?, ?> rawLanguages) {
            Map<String, Long> mappedLanguages = new java.util.LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : rawLanguages.entrySet()) {
                mappedLanguages.put(String.valueOf(entry.getKey()), ((Number) entry.getValue()).longValue());
            }
            repository.setLanguages(mappedLanguages);
        }

        Object commitCount = values.get("commit_count");
        if (commitCount instanceof Number number) {
            repository.setCommitCount(number.intValue());
        }
        return repository;
    }
}
