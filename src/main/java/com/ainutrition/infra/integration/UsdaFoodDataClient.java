package com.ainutrition.infra.integration;

import com.ainutrition.domain.FoodItem;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class UsdaFoodDataClient {

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public List<FoodItem> search(String query) {
        String apiKey = System.getenv("USDA_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            return List.of();
        }

        try {
            String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8);
            URI uri = URI.create("https://api.nal.usda.gov/fdc/v1/foods/search?query=" + encoded + "&pageSize=3&api_key=" + apiKey);
            HttpRequest request = HttpRequest.newBuilder(uri).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                return List.of();
            }

            JsonNode root = mapper.readTree(response.body());
            List<FoodItem> results = new ArrayList<>();
            for (JsonNode food : root.path("foods")) {
                String id = "usda_" + food.path("fdcId").asText();
                String name = food.path("description").asText(query);
                results.add(new FoodItem(id, name, 0, 0, 0, 0, 0, 0, Set.of(), "USDA_FDC"));
            }
            return results;
        } catch (Exception e) {
            return List.of();
        }
    }
}
