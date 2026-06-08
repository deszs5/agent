package com.heima.agent;

import com.heima.agent.llm.HelloAgentsLLM;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;
import java.util.Map;

@SpringBootApplication
public class AgentApplication {

    public static void main(String[] args) {

        SpringApplication.run(AgentApplication.class, args);
        HelloAgentsLLM llm = new HelloAgentsLLM();

        List<Map<String, String>> messages = List.of(
                Map.of(
                        "role", "system",
                        "content", "You are a helpful assistant that writes Java code."
                ),
                Map.of(
                        "role", "user",
                        "content", "请用 Java 写一个 ReAct Agent 的最小实现思路，只要列出核心类和职责。"
                )
        );

        System.out.println("--- 调用 LLM ---");

        String response = llm.think(messages);

        System.out.println("\n--- 完整模型响应 ---");
        System.out.println(response);

    }

}
