package com.ainutrition.rag;

import java.util.List;

public class EvidenceRetriever {

    public List<String> retrieve(String query) {
        return List.of(
                "USDA FoodData Central API Guide",
                "Open Food Facts API Documentation",
                "Internal nutrition safety policy v1"
        );
    }
}
