package edu.nwmissouri.isl.professorcase.kafka.util;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Reads recent posts from one Bluesky account.
 */
public class BlueskySource implements PostSource {
    // === Bluesky feed address ===
    private static final String FEED_URL = "https://public.api.bsky.app/xrpc/app.bsky.feed.getAuthorFeed";

    private final String handle;

    public BlueskySource(String handle) {
        this.handle = handle;
    }

    // === Fetch recent posts from Bluesky ===
    @Override
    public List<String> fetchPosts() throws InterruptedException {
        // === Build the request ===
        URI uri = URI.create(FEED_URL + "?actor=" + URLEncoder.encode(handle, StandardCharsets.UTF_8)
                + "&limit=20&filter=posts_no_replies");
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(20)).build();
        System.out.println("Fetching posts from " + uri);

        // === Send the request ===
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new AppException("Bluesky returned " + response.statusCode() + ": " + response.body()
                        + "\nCheck BLUESKY_HANDLE (for example, name.bsky.social with no @).");
            }
            return parsePosts(response.body(), handle);
        } catch (JsonProcessingException e) {
            throw new AppException("Bluesky sent a response that is not valid JSON. Try again later.");
        } catch (IOException e) {
            throw new AppException("Could not reach Bluesky. Check your internet connection."
                    + "\nDetails: " + e);
        }
    }

    // === Keep the text of each original post ===
    static List<String> parsePosts(String json, String handle) throws JsonProcessingException {
        List<String> posts = new ArrayList<>();
        for (JsonNode item : new ObjectMapper().readTree(json).path("feed")) {
            if (item.has("reason")) {
                continue; // skip reposts of other accounts
            }
            String text = item.path("post").path("record").path("text").asText().replaceAll("\\p{Cntrl}", " ");
            if (!text.isBlank()) {
                posts.add("@" + handle + ": " + text);
            }
        }
        return posts;
    }
}
