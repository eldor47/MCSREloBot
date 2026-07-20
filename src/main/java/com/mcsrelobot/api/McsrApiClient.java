package com.mcsrelobot.api;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.mcsrelobot.api.model.MatchInfo;
import com.mcsrelobot.api.model.UserDetails;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Async client for the public MCSR Ranked REST API (https://docs.mcsrranked.com/).
 * No authentication required; rate limit is 500 requests / 10 minutes.
 */
public class McsrApiClient {

    private static final String BASE_URL = "https://api.mcsrranked.com";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private final Gson gson = new Gson();

    /** Fetches a user profile by nickname or UUID. */
    public CompletableFuture<UserDetails> getUser(String identifier) {
        String url = BASE_URL + "/users/" + encode(identifier);
        return get(url, identifier).thenApply(data -> gson.fromJson(data, UserDetails.class));
    }

    /** Fetches the user's most recent ranked matches (decay matches excluded), newest first. */
    public CompletableFuture<List<MatchInfo>> getRecentRankedMatches(String identifier, int count) {
        String url = BASE_URL + "/users/" + encode(identifier)
                + "/matches?type=" + MatchInfo.TYPE_RANKED
                + "&excludedecay=true&count=" + count;
        return get(url, identifier).thenApply(data ->
                gson.fromJson(data, new TypeToken<List<MatchInfo>>() { }.getType()));
    }

    private CompletableFuture<String> get(String url, String identifier) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("User-Agent", "MCSREloBot")
                .GET()
                .build();
        return http.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> extractData(response, identifier));
    }

    private String extractData(HttpResponse<String> response, String identifier) {
        int code = response.statusCode();
        if (code == 404 || code == 400) {
            throw new PlayerNotFoundException(identifier);
        }
        if (code != 200) {
            throw new IllegalStateException("MCSR Ranked API returned HTTP " + code);
        }
        JsonObject body = gson.fromJson(response.body(), JsonObject.class);
        if (body == null || !"success".equals(body.get("status").getAsString())) {
            throw new IllegalStateException("MCSR Ranked API returned an error response");
        }
        return gson.toJson(body.get("data"));
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
