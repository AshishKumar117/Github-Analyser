import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GitHubApiClientTest {

    @Test
    void extractsNextPageUrlFromLinkHeader() {
        String linkHeader = "<https://api.github.com/user/repos?page=2>; rel=\"next\", <https://api.github.com/user/repos?page=5>; rel=\"last\"";
        assertEquals("https://api.github.com/user/repos?page=2", GitHubApiClient.nextPageUrlFromLink(linkHeader));
    }

    @Test
    void returnsNullWhenNextLinkMissing() {
        assertNull(GitHubApiClient.nextPageUrlFromLink("<https://api.github.com/user/repos?page=5>; rel=\"last\""));
    }
}
