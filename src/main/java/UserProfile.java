import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Map;

public class UserProfile {
    private String username;
    private String bio;
    private int followers;
    private Instant createdAt;
    private int publicRepos;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getBio() {
        return bio == null ? "" : bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public int getFollowers() {
        return followers;
    }

    public void setFollowers(int followers) {
        this.followers = followers;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public int getPublicRepos() {
        return publicRepos;
    }

    public void setPublicRepos(int publicRepos) {
        this.publicRepos = publicRepos;
    }

    public int getAccountAgeYears() {
        if (createdAt == null) {
            return 0;
        }
        return (int) ChronoUnit.YEARS.between(createdAt, Instant.now());
    }

    public String getAccountAgeDescription() {
        if (createdAt == null) {
            return "unknown";
        }
        return createdAt.atOffset(ZoneOffset.UTC).toLocalDate().toString();
    }

    public static UserProfile fromJson(String json) {
        // Use Jackson if available via GitHubApiClient; fallback minimal parsing
        UserProfile profile = new UserProfile();
        if (json == null || json.isBlank())
            return profile;
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            Map<String, Object> m = mapper.readValue(json, new com.fasterxml.jackson.core.type.TypeReference<>() {
            });
            profile.setUsername((String) m.get("login"));
            profile.setBio((String) m.get("bio"));
            Object followers = m.get("followers");
            if (followers instanceof Number)
                profile.setFollowers(((Number) followers).intValue());
            Object publicRepos = m.get("public_repos");
            if (publicRepos instanceof Number)
                profile.setPublicRepos(((Number) publicRepos).intValue());
            Object created = m.get("created_at");
            if (created instanceof String)
                profile.setCreatedAt(Instant.parse((String) created));
        } catch (Exception e) {
            // best-effort fallback: leave defaults
        }
        return profile;
    }

    public static UserProfile fromMap(Map<String, Object> m) {
        UserProfile p = new UserProfile();
        if (m == null)
            return p;
        p.setUsername((String) m.get("login"));
        p.setBio((String) m.get("bio"));
        Object followers = m.get("followers");
        if (followers instanceof Number)
            p.setFollowers(((Number) followers).intValue());
        Object publicRepos = m.get("public_repos");
        if (publicRepos instanceof Number)
            p.setPublicRepos(((Number) publicRepos).intValue());
        Object created = m.get("created_at");
        if (created instanceof String)
            p.setCreatedAt(Instant.parse((String) created));
        return p;
    }
}
