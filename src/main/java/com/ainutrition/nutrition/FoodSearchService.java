package com.ainutrition.nutrition;

import com.ainutrition.domain.FoodItem;
import com.ainutrition.infra.integration.OpenFoodFactsClient;
import com.ainutrition.infra.integration.UsdaFoodDataClient;

import java.util.*;

public class FoodSearchService {

    private final Map<String, FoodItem> catalog = new HashMap<>();
    private final UsdaFoodDataClient usdaClient;
    private final OpenFoodFactsClient offClient;

    public FoodSearchService() {
        this(new UsdaFoodDataClient(), new OpenFoodFactsClient());
    }

    public FoodSearchService(UsdaFoodDataClient usdaClient, OpenFoodFactsClient offClient) {
        this.usdaClient = usdaClient;
        this.offClient = offClient;
        seed();
    }

    private void seed() {
        add(new FoodItem("fdc_chicken_breast", "chicken breast cooked", 165, 31, 0, 3.6, 0, 74, Set.of(), "USDA_FDC"));
        add(new FoodItem("fdc_white_rice", "white rice cooked", 130, 2.7, 28, 0.3, 0.4, 1, Set.of(), "USDA_FDC"));
        add(new FoodItem("fdc_avocado", "avocado raw", 160, 2, 9, 15, 7, 7, Set.of(), "USDA_FDC"));
        add(new FoodItem("off_cola", "coca cola", 42, 0, 10.6, 0, 0, 4, Set.of(), "OPEN_FOOD_FACTS"));
        add(new FoodItem("fdc_egg", "egg whole cooked", 155, 13, 1.1, 11, 0, 124, Set.of("egg"), "USDA_FDC"));
        add(new FoodItem("fdc_toast", "toast white bread", 266, 8.8, 49, 3.3, 2.7, 490, Set.of("gluten"), "USDA_FDC"));
    }

    private void add(FoodItem item) {
        catalog.put(item.id(), item);
    }

    public List<FoodItem> search(String query) {
        String q = query.toLowerCase(Locale.ROOT).trim();
        List<FoodItem> localMatches = new ArrayList<>();
        for (FoodItem item : catalog.values()) {
            if (item.name().contains(q) || q.contains(item.name().split(" ")[0])) {
                localMatches.add(item);
            }
        }
        if (!localMatches.isEmpty()) {
            localMatches.sort(Comparator.comparing(FoodItem::name));
            return localMatches;
        }

        List<FoodItem> remote = new ArrayList<>();
        remote.addAll(usdaClient.search(query));
        remote.addAll(offClient.search(query));
        remote.forEach(this::add);
        remote.sort(Comparator.comparing(FoodItem::name));
        return remote;
    }

    public FoodItem byId(String id) {
        return catalog.get(id);
    }

    public String catalogAsPrompt() {
        StringBuilder sb = new StringBuilder();
        for (FoodItem item : catalog.values()) {
            sb.append(item.id()).append(" | ").append(item.name()).append("\n");
        }
        return sb.toString();
    }
}
