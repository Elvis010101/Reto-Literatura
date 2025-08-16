package com.gutendex.catalog.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gutendex.catalog.dto.GutendexResponse;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class GutendexClient {

    public static final String BASE_URL = "https://gutendex.com/books/";
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public GutendexClient(ObjectMapper objectMapper) {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = objectMapper;
    }

    public GutendexResponse searchByTitle(String title) throws IOException, InterruptedException {
        String query = "search=" + URLEncoder.encode(title, StandardCharsets.UTF_8);
        URI uri = URI.create(BASE_URL + "?" + query);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        int status = response.statusCode();
        if (status >= 200 && status < 300) {
            String body = response.body();
            return objectMapper.readValue(body, GutendexResponse.class);
        } else {
            throw new IOException("HTTP " + status + " al consultar Gutendex");
        }
    }
}
