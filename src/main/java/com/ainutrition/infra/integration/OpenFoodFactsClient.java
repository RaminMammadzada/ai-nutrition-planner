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

public class OpenFoodFactsClient {

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public List<FoodItem> search(String query) {
        try {
            String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8);
            URI uri = URI.create("https://world.openfoodfacts.org/cgi/search.pl?search_terms=" + encoded + "&search_simple=1&action=process&json=1&page_size=3");
            HttpRequest request = HttpRequest.newBuilder(uri).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                return List.of();
            }
            JsonNode root = mapper.readTree(response.body());
            List<FoodItem> results = new ArrayList<>();
            for (JsonNode product : root.path("products")) {
                String code = product.path("code").asText();
                if (code == null || code.isBlank()) continue;
                String name = product.path("product_name").asText(query);
                double kcal = product.path("nutriments").path("energy-kcal_100g").asDouble(0);
                double protein = product.path("nutriments").path("proteins_100g").asDouble(0);
                double carbs = product.path("nutriments").path("carbohydrates_100g").asDouble(0);
                double fat = product.path("nutriments").path("fat_100g").asDouble(0);
                double fiber = product.path("nutriments").path("fiber_100g").asDouble(0);
                double sodium = product.path("nutriments").path("sodium_100g").asDouble(0) * 1000;
                results.add(new FoodItem("off_" + code, name, kcal, protein, carbs, fat, fiber, sodium, Set.of(), "OPEN_FOOD_FACTS"));
            }
            return results;
        } catch (Exception e) {
            return List.of();
        }
    }
}
