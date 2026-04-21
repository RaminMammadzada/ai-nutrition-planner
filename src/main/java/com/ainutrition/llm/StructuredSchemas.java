package com.ainutrition.llm;

public final class StructuredSchemas {

    private StructuredSchemas() {
    }

    public static final String PARSED_MEAL_SCHEMA = """
            {
              "$schema": "https://json-schema.org/draft/2020-12/schema",
              "type": "array",
              "items": {
                "type": "object",
                "additionalProperties": false,
                "required": ["rawText", "normalizedName", "estimatedGrams", "requiresClarification", "confidence"],
                "properties": {
                  "rawText": {"type": "string"},
                  "normalizedName": {"type": "string"},
                  "estimatedGrams": {"type": "number", "minimum": 0},
                  "requiresClarification": {"type": "boolean"},
                  "confidence": {"type": "number", "minimum": 0, "maximum": 1}
                }
              }
            }
            """;

    public static final String MATCHED_SCHEMA = """
            {
              "$schema": "https://json-schema.org/draft/2020-12/schema",
              "type": "array",
              "items": {
                "type": "object",
                "additionalProperties": false,
                "required": ["foodId", "foodName", "grams", "assumption"],
                "properties": {
                  "foodId": {"type": "string"},
                  "foodName": {"type": "string"},
                  "grams": {"type": "number", "minimum": 0},
                  "assumption": {"type": "string"}
                }
              }
            }
            """;
}
