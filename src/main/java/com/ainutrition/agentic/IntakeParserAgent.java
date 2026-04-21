package com.ainutrition.agentic;

import com.ainutrition.domain.ParsedMealItem;
import com.ainutrition.llm.JsonSchemaValidator;
import com.ainutrition.llm.StructuredSchemas;
import com.ainutrition.llm.ZaiOpenAiCompatibleFactory;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.chat.ChatModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class IntakeParserAgent {

    private final ChatModel model;
    private final ObjectMapper mapper;
    private final JsonSchemaValidator schemaValidator;

    public IntakeParserAgent() {
        this(ZaiOpenAiCompatibleFactory.createFromEnv(), new ObjectMapper(), new JsonSchemaValidator());
    }

    public IntakeParserAgent(ChatModel model, ObjectMapper mapper, JsonSchemaValidator schemaValidator) {
        this.model = model;
        this.mapper = mapper;
        this.schemaValidator = schemaValidator;
    }

    public List<ParsedMealItem> parse(String message) {
        if (model == null) {
            return heuristicParse(message);
        }

        String prompt = """
                Extract food items from the user text as JSON array only.
                JSON schema:
                %s
                User input: %s
                """.formatted(StructuredSchemas.PARSED_MEAL_SCHEMA, message);

        String response = model.chat(prompt);
        try {
            schemaValidator.validate(StructuredSchemas.PARSED_MEAL_SCHEMA, response);
            return mapper.readValue(response, new TypeReference<>() {
            });
        } catch (Exception e) {
            return heuristicParse(message);
        }
    }

    private List<ParsedMealItem> heuristicParse(String message) {
        String normalized = message.toLowerCase(Locale.ROOT);
        String[] pieces = normalized.split(",| and ");
        List<ParsedMealItem> parsed = new ArrayList<>();

        for (String piece : pieces) {
            String token = piece.trim();
            if (token.isBlank()) {
                continue;
            }
            double grams = defaultGrams(token);
            boolean needsClarification = token.contains("bowl") || token.contains("some") || token.contains("a ");
            double confidence = needsClarification ? 0.62 : 0.82;
            parsed.add(new ParsedMealItem(token, normalizeFoodName(token), grams, needsClarification, confidence));
        }
        return parsed;
    }

    private String normalizeFoodName(String raw) {
        if (raw.contains("chicken")) return "chicken breast cooked";
        if (raw.contains("rice")) return "white rice cooked";
        if (raw.contains("avocado")) return "avocado raw";
        if (raw.contains("coke") || raw.contains("cola")) return "coca cola";
        if (raw.contains("egg")) return "egg whole cooked";
        if (raw.contains("toast")) return "toast white bread";
        return raw;
    }

    private double defaultGrams(String token) {
        if (token.contains("coke") || token.contains("cola")) return 330;
        if (token.contains("rice")) return 158;
        if (token.contains("avocado")) return 70;
        if (token.contains("chicken")) return 120;
        if (token.contains("egg")) return 100;
        if (token.contains("toast")) return 35;
        return 100;
    }
}
