package com.heima.agent.llm;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.core.http.StreamResponse;
import com.openai.models.chat.completions.ChatCompletionCreateParams;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class HelloAgentsLLM {

    private final String model;
    private final OpenAIClient client;

    public HelloAgentsLLM() {
        this.model = getConfig("LLM_MODEL_ID");
        String apiKey = getConfig("LLM_API_KEY");
        String baseUrl = getConfig("LLM_BASE_URL");
        String timeoutValue = getConfig("LLM_TIMEOUT");

        if (baseUrl.isBlank()) {
            baseUrl = "https://api.deepseek.com";
        }
        if (timeoutValue.isBlank()) {
            timeoutValue = "60";
        }

        int timeout = Integer.parseInt(timeoutValue);

        this.client = OpenAIOkHttpClient.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .timeout(Duration.ofSeconds(timeout))
                .build();
    }

    private String getConfig(String name) {
        String value = System.getenv(name);
        if (value != null && !value.isBlank()) {
            return value;
        }
        //int dadh = 6;
        Path envPath = Path.of(".env");
        if (Files.exists(envPath)) {
            try {
                for (String line : Files.readAllLines(envPath)) {
                    String trimmed = line.trim();
                    if (trimmed.startsWith(name + "=")) {
                        return trimmed.substring(name.length() + 1).trim();
                    }
                }
            } catch (IOException e) {
                throw new IllegalStateException("读取 .env 文件失败", e);
            }
        }

        return "";
    }

    public String think(List<Map<String, String>> messages) {
        return think(messages, 0.0);
    }

    public String think(List<Map<String, String>> messages, double temperature) {
        System.out.println("正在调用 " + this.model + " 模型...");

        try {
            ChatCompletionCreateParams.Builder builder = ChatCompletionCreateParams.builder()
                    .model(this.model)
                    .temperature(temperature);

            for (Map<String, String> message : messages) {
                String role = message.get("role");
                String content = message.get("content");

                if (role == null || content == null) {
                    continue;
                }

                switch (role) {
                    case "system" -> builder.addSystemMessage(content);
                    case "user" -> builder.addUserMessage(content);
                    case "assistant" -> builder.addAssistantMessage(content);
                    default -> throw new IllegalArgumentException("不支持的 role: " + role);
                }
            }

            StringBuilder result = new StringBuilder();

            try (var streamResponse =
                         client.chat().completions().createStreaming(builder.build())) {

                System.out.println("大语言模型响应成功:");

                streamResponse.stream().forEach(chunk -> {
                    String content = chunk.choices()
                            .getFirst()
                            .delta()
                            .content()
                            .orElse("");

                    System.out.print(content);
                    System.out.flush();

                    result.append(content);
                });
            }

            System.out.println();
            return result.toString();

        } catch (Exception e) {
            System.err.println("调用 LLM API 时发生错误: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
