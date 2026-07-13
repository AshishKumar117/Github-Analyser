# GitHub Analyzer

GitHub portfolio analyzer for Java 25. It fetches a user profile, repositories, languages, commit history, and repo metadata, then prints a Markdown report or serves it locally.

## Build

```powershell
mvn clean test
mvn package
```

## Run

CLI report for a user:

```powershell
java -jar target/github-analyzer-1.0.0.jar octocat
```

Live local report server:

```powershell
java -jar target/github-analyzer-1.0.0.jar --serve octocat 8080
```

Then open:

```text
http://localhost:8080/
```

## Notes

- Set `GITHUB_TOKEN` to reduce the chance of GitHub API rate limits.
- The build produces a shaded executable JAR with dependencies included.
