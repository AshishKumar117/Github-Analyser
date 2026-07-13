import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

public class App {
    public static void main(String[] args) {
        if (args.length > 0 && "--serve".equalsIgnoreCase(args[0])) {
            String username = args.length > 1 ? args[1] : "octocat";
            int port = args.length > 2 ? parsePort(args[2]) : 8080;
            serve(username, port);
            return;
        }

        String username = args.length > 0 ? args[0] : "octocat";
        try {
            System.out.println(generateReport(username));
        } catch (IOException e) {
            System.err.println("Live GitHub fetch failed: " + e.getMessage());
            System.out.println(generateDemoReport(username, e.getMessage()));
        }
    }

    private static void serve(String username, int port) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
            final String report = buildServerReport(username);
            server.createContext("/", exchange -> writeHtmlResponse(exchange, renderHtml(username, report)));
            server.createContext("/report.txt", exchange -> writeTextResponse(exchange, report));
            server.start();
            System.out.println("GitHub Analyzer live server running at http://localhost:" + port + "/");
            System.out.println("Serving report for: " + username);
            new CountDownLatch(1).await();
        } catch (Exception e) {
            System.err.println("Failed to start server: " + e.getMessage());
        }
    }

    private static String buildServerReport(String username) {
        try {
            return generateReport(username);
        } catch (IOException e) {
            return generateDemoReport(username, e.getMessage());
        }
    }

    private static String generateReport(String username) throws IOException {
        GitHubApiClient client = new GitHubApiClient();
        UserProfile profile = client.getUserProfile(username);
        if (profile == null) {
            throw new IOException("User not found: " + username);
        }

        List<Repository> repos = client.getRepositories(username);
        long totalRepos = repos.size();

        Map<String, Long> aggregateLang = new java.util.HashMap<>();
        List<String> allFiles = new ArrayList<>();
        List<Instant> allCommits = new ArrayList<>();

        for (Repository repository : repos) {
            try {
                Map<String, Long> langs = client.getLanguages(username, repository.getName());
                repository.setLanguages(langs);
                langs.forEach((key, value) -> aggregateLang.merge(key, value, Long::sum));

                List<Instant> commits = client.getCommitHistory(username, repository.getName());
                repository.setCommitCount(commits.size());
                allCommits.addAll(commits);

                List<String> files = client.getRepoFiles(username, repository.getName());
                allFiles.addAll(files);
            } catch (IOException ignored) {
                // Continue with partial data.
            }
        }

        RepoScorer scorer = new RepoScorer();
        double overall = scorer.aggregateProfileScore(repos);

        ActivityAnalyzer activityAnalyzer = new ActivityAnalyzer();
        Map<String, Object> activity = activityAnalyzer.analyze(allCommits);

        SkillEstimator estimator = new SkillEstimator();
        Map<String, Object> skills = estimator.estimate(aggregateLang, allFiles);

        ReportGenerator reportGenerator = new ReportGenerator();
        String report = reportGenerator.generate(profile, repos, overall, activity, skills);
        return report + "\nSummary: analyzed " + totalRepos + " repositories for " + username;
    }

    private static String generateDemoReport(String username, String reason) {
        UserProfile profile = new UserProfile();
        profile.setUsername(username);
        profile.setFollowers(0);
        profile.setPublicRepos(0);
        profile.setBio("Live GitHub API unavailable; showing demo report.");

        Repository repository = new Repository();
        repository.setName("demo-repo");
        repository.setDescription("Offline sample repository");
        repository.setHasReadme(true);
        repository.setHasLicense(true);
        repository.setStars(5);
        repository.setCommitCount(12);
        repository.setLastUpdated(Instant.now());
        repository.setLanguages(Map.of("Java", 1200L, "HTML", 200L));

        RepoScorer scorer = new RepoScorer();
        double overall = scorer.aggregateProfileScore(List.of(repository));

        ActivityAnalyzer activityAnalyzer = new ActivityAnalyzer();
        Map<String, Object> activity = activityAnalyzer.analyze(List.of(
                Instant.now().minusSeconds(86400L * 3),
                Instant.now().minusSeconds(86400L * 2),
                Instant.now().minusSeconds(86400L)));

        SkillEstimator estimator = new SkillEstimator();
        Map<String, Object> skills = estimator.estimate(Map.of("Java", 1200L, "HTML", 200L), List.of("pom.xml"));

        ReportGenerator reportGenerator = new ReportGenerator();
        String report = reportGenerator.generate(profile, List.of(repository), overall, activity, skills);
        return report + "\n\nNote: live GitHub API fetch failed (" + reason + "); demo data shown instead.";
    }

    private static String renderHtml(String username, String report) {
        return "<!doctype html><html><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<title>GitHub Analyzer</title><style>body{font-family:system-ui,sans-serif;margin:0;background:#0f172a;color:#e2e8f0}"
                + ".wrap{max-width:1100px;margin:0 auto;padding:32px}header{display:flex;justify-content:space-between;align-items:baseline;gap:16px;flex-wrap:wrap}"
                + ".card{background:#111827;border:1px solid #334155;border-radius:16px;padding:20px;box-shadow:0 20px 60px rgba(0,0,0,.25)}"
                + "pre{white-space:pre-wrap;word-break:break-word;font-family:ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;line-height:1.45;margin:0}"
                + "a{color:#93c5fd}</style></head><body><div class=\"wrap\"><header><div><h1>GitHub Analyzer</h1><p>Live report for "
                + escapeHtml(username) + "</p></div><p><a href=\"/report.txt\">Download text report</a></p></header>"
                + "<div class=\"card\"><pre>" + escapeHtml(report) + "</pre></div></div></body></html>";
    }

    private static void writeHtmlResponse(HttpExchange exchange, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(bytes);
        }
    }

    private static void writeTextResponse(HttpExchange exchange, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(bytes);
        }
    }

    private static String escapeHtml(String value) {
        return value == null ? ""
                : value.replace("&", "&amp;").replace("<", "&lt;")
                        .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static int parsePort(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 8080;
        }
    }
}
