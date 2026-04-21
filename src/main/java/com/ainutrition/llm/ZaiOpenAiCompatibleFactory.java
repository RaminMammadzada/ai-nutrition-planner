package com.ainutrition.llm;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

public final class ZaiOpenAiCompatibleFactory {

    private ZaiOpenAiCompatibleFactory() {
    }

    public static ChatModel createFromEnv() {
        String apiKey = System.getenv("ZAI_API_KEY");
        String baseUrl = System.getenv().getOrDefault("ZAI_BASE_URL", "https://api.z.ai/api/paas/v4");
        String model = System.getenv().getOrDefault("ZAI_MODEL", "glm-5.1");

        if (apiKey == null || apiKey.isBlank()) {
            return null;
        }

        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(model)
                .temperature(0.1)
                .build();
    }
}
