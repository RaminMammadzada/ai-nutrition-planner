package com.ainutrition.integration.llm;

import com.ainutrition.agentic.FoodMatcherAgent;
import com.ainutrition.agentic.IntakeParserAgent;
import com.ainutrition.domain.ParsedMealItem;
import com.ainutrition.llm.JsonSchemaValidator;
import com.ainutrition.nutrition.FoodSearchService;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.chat.ChatModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Integration: Structured output enforcement")
class StructuredOutputFallbackIT {

    private static final ChatModel INVALID_JSON_MODEL = new ChatModel() {
        @Override
        public String chat(String userMessage) {
            return "{invalid-json";
        }
    };

    @Test
    @DisplayName("falls back to deterministic parsing when model output violates schema")
    void parserFallsBackWhenSchemaFails() {
        IntakeParserAgent parser = new IntakeParserAgent(
                INVALID_JSON_MODEL,
                new ObjectMapper(),
                new JsonSchemaValidator()
        );

        List<ParsedMealItem> parsed = parser.parse("2 eggs and toast");

        assertFalse(parsed.isEmpty());
        assertTrue(parsed.stream().anyMatch(i -> i.normalizedName().contains("egg")));
    }

    @Test
    @DisplayName("falls back to deterministic matching when model output is invalid")
    void matcherFallsBackWhenSchemaFails() {
        FoodSearchService searchService = new FoodSearchService();
        FoodMatcherAgent matcher = new FoodMatcherAgent(
                searchService,
                INVALID_JSON_MODEL,
                new ObjectMapper(),
                new JsonSchemaValidator()
        );

        List<ParsedMealItem> parsedItems = List.of(new ParsedMealItem("eggs", "egg whole cooked", 100, false, 0.9));
        var matched = matcher.match(parsedItems);

        assertFalse(matched.isEmpty());
        assertEquals("fdc_egg", matched.getFirst().foodId());
    }
}
