import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lightweight GitHub API helper using Jackson for JSON parsing.
 */
public class GitHubApiClient {
    private static final String API_BASE_URL = "https://api.github.com";
    private static final Pattern NEXT_LINK_PATTERN = Pattern.compile("<([^>]+)>;\\s*rel=\"next\"");

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    private HttpResponse<String> getWithResponse(String url) throws IOException {
        HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create(url))
                .header("Accept", "application/vnd.github+json");
        builder.header("User-Agent", "github-analyzer-app");
        String token = System.getenv("GITHUB_TOKEN");
        if (token != null && !token.isBlank()) {
            builder.header("Authorization", "Bearer " + token);
        }
        HttpRequest request = builder.build();
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Request interrupted", e);
        }
    }

    public UserProfile getUserProfile(String username) throws IOException {
        String url = API_BASE_URL + "/users/" + username;
        HttpResponse<String> resp = getWithResponse(url);
        if (resp.statusCode() == 404) {
            return null;
        }
        if (resp.statusCode() >= 400) {
            throw new IOException(formatApiError("profile", resp));
        }
        Map<String, Object> map = mapper.readValue(resp.body(), new TypeReference<>() {
        });
        return UserProfile.fromMap(map);
    }

    public List<Repository> getRepositories(String username) throws IOException {
        List<Repository> repositories = new ArrayList<>();
        String url = API_BASE_URL + "/users/" + username + "/repos?per_page=100";
        while (url != null) {
            HttpResponse<String> resp = getWithResponse(url);
            if (resp.statusCode() == 404) {
                return List.of();
            }
            if (resp.statusCode() >= 400) {
                throw new IOException(formatApiError("repos", resp));
            }
            List<Map<String, Object>> list = mapper.readValue(resp.body(), new TypeReference<>() {
            });
            for (Map<String, Object> entry : list) {
                repositories.add(Repository.fromMap(entry));
            }
            url = nextPageUrl(resp);
        }
        return repositories;
    }

    public Map<String, Long> getLanguages(String owner, String repo) throws IOException {
        String url = API_BASE_URL + "/repos/" + owner + "/" + repo + "/languages";
        HttpResponse<String> resp = getWithResponse(url);
        if (resp.statusCode() == 404) {
            return Map.of();
        }
        if (resp.statusCode() >= 400) {
            throw new IOException(formatApiError("languages", resp));
        }
        return mapper.readValue(resp.body(), new TypeReference<>() {
        });
    }

    public List<Instant> getCommitHistory(String owner, String repo) throws IOException {
        List<Instant> commits = new ArrayList<>();
        String url = API_BASE_URL + "/repos/" + owner + "/" + repo + "/commits?per_page=100";
        while (url != null) {
            HttpResponse<String> resp = getWithResponse(url);
            if (resp.statusCode() == 404) {
                return List.of();
            }
            if (resp.statusCode() >= 400) {
                throw new IOException(formatApiError("commits", resp));
            }
            List<Map<String, Object>> list = mapper.readValue(resp.body(), new TypeReference<>() {
            });
            for (Map<String, Object> entry : list) {
                Object commitObj = entry.get("commit");
                if (commitObj instanceof Map<?, ?> commitMap) {
                    Object author = commitMap.get("author");
                    if (author instanceof Map<?, ?> authorMap) {
                        Object date = authorMap.get("date");
                        if (date instanceof String ds) {
                            try {
                                commits.add(Instant.parse(ds));
                            } catch (Exception ignored) {
                            }
                        }
                    }
                }
            }
            url = nextPageUrl(resp);
        }
        return commits;
    }

    public List<String> getRepoFiles(String owner, String repo) throws IOException {
        String url = API_BASE_URL + "/repos/" + owner + "/" + repo + "/contents";
        HttpResponse<String> resp = getWithResponse(url);
        if (resp.statusCode() == 404) {
            return List.of();
        }
        if (resp.statusCode() >= 400) {
            throw new IOException(formatApiError("contents", resp));
        }
        List<Map<String, Object>> list = mapper.readValue(resp.body(), new TypeReference<>() {
        });
        List<String> files = new ArrayList<>();
        for (Map<String, Object> entry : list) {
            Object name = entry.get("name");
            if (name instanceof String ns) {
                files.add(ns);
            }
        }
        return files;
    }

    public List<Map<String, Object>> getContributorsStats(String owner, String repo) throws IOException {
        String url = API_BASE_URL + "/repos/" + owner + "/" + repo + "/stats/contributors";
        int attempts = 0;
        while (attempts < 3) {
            HttpResponse<String> resp = getWithResponse(url);
            if (resp.statusCode() == 202) {
                attempts++;
                try {
                    Thread.sleep(1000L * attempts);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IOException("Interrupted", e);
                }
                continue;
            }
            if (resp.statusCode() >= 400) {
                throw new IOException(formatApiError("contributors", resp));
            }
            return mapper.readValue(resp.body(), new TypeReference<>() {
            });
        }
        return List.of();
    }

    static String nextPageUrl(HttpResponse<String> response) {
        return nextPageUrlFromLink(response.headers().firstValue("Link").orElse(null));
    }

    static String nextPageUrlFromLink(String linkHeader) {
        if (linkHeader == null || linkHeader.isBlank()) {
            return null;
        }
        Matcher matcher = NEXT_LINK_PATTERN.matcher(linkHeader);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private static String formatApiError(String resource, HttpResponse<String> response) {
        String body = response.body() == null ? "" : response.body().replaceAll("\s+", " ").trim();
        if (body.length() > 180) {
            body = body.substring(0, 180) + "...";
        }
        return "Failed to fetch " + resource + " (HTTP " + response.statusCode() + "): " + body;
    }
}
