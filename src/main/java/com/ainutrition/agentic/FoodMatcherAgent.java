package com.ainutrition.agentic;

import com.ainutrition.domain.ConfirmedFoodItem;
import com.ainutrition.domain.FoodItem;
import com.ainutrition.domain.ParsedMealItem;
import com.ainutrition.llm.JsonSchemaValidator;
import com.ainutrition.llm.StructuredSchemas;
import com.ainutrition.llm.ZaiOpenAiCompatibleFactory;
import com.ainutrition.nutrition.FoodSearchService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.chat.ChatModel;

import java.util.ArrayList;
import java.util.List;

public class FoodMatcherAgent {

    private final FoodSearchService foodSearchService;
    private final ChatModel model;
    private final ObjectMapper mapper;
    private final JsonSchemaValidator schemaValidator;

    public FoodMatcherAgent(FoodSearchService foodSearchService) {
        this(foodSearchService, ZaiOpenAiCompatibleFactory.createFromEnv(), new ObjectMapper(), new JsonSchemaValidator());
    }

    public FoodMatcherAgent(FoodSearchService foodSearchService,
                            ChatModel model,
                            ObjectMapper mapper,
                            JsonSchemaValidator schemaValidator) {
        this.foodSearchService = foodSearchService;
        this.model = model;
        this.mapper = mapper;
        this.schemaValidator = schemaValidator;
    }

    public List<ConfirmedFoodItem> match(List<ParsedMealItem> parsedMeal) {
        if (model == null) {
            return deterministicMatch(parsedMeal);
        }

        String catalog = foodSearchService.catalogAsPrompt();
        String prompt = """
                Choose best food matches from catalog and return JSON only.
                Schema:
                %s
                Catalog:
                %s
                Parsed items:
                %s
                """.formatted(StructuredSchemas.MATCHED_SCHEMA, catalog, parsedMeal);
        String response = model.chat(prompt);
        try {
            schemaValidator.validate(StructuredSchemas.MATCHED_SCHEMA, response);
            List<ConfirmedFoodItem> llmItems = mapper.readValue(response, new TypeReference<>() {
            });
            if (!llmItems.isEmpty()) {
                return llmItems;
            }
        } catch (Exception ignored) {
        }
        return deterministicMatch(parsedMeal);
    }

    private List<ConfirmedFoodItem> deterministicMatch(List<ParsedMealItem> parsedMeal) {
        List<ConfirmedFoodItem> items = new ArrayList<>();
        for (ParsedMealItem parsed : parsedMeal) {
            List<FoodItem> candidates = foodSearchService.search(parsed.normalizedName());
            if (!candidates.isEmpty()) {
                FoodItem best = candidates.getFirst();
                String assumption = parsed.normalizedName() + ": " + parsed.estimatedGrams() + "g";
                items.add(new ConfirmedFoodItem(best.id(), best.name(), parsed.estimatedGrams(), assumption));
            }
        }
        return items;
    }
}
