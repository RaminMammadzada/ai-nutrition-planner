package com.ainutrition.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.InputFormat;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.util.Set;

public class JsonSchemaValidator {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);

    public void validate(String schemaJson, String payloadJson) {
        try {
            JsonSchema schema = factory.getSchema(schemaJson, InputFormat.JSON);
            JsonNode payload = objectMapper.readTree(payloadJson);
            Set<ValidationMessage> errors = schema.validate(payload);
            if (!errors.isEmpty()) {
                throw new IllegalArgumentException("Structured output schema validation failed: " + errors);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Unable to validate structured output", e);
        }
    }
}
