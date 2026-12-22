package com.ssafy.domain.judgment.client;

import com.ssafy.domain.judgment.client.dto.DebateSummary;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

/** 2단계 자유토론을 참가자별 한 줄로 요약하는 AI */
@Component
public class DebateSummaryAiClient {
    private final ChatClient chatClient;
    private final Resource summaryPrompt;

    public DebateSummaryAiClient(ChatClient.Builder builder,
                                 @Value("classpath:prompts/summary-system.txt") Resource summaryPrompt) {
        this.chatClient = builder.build();
        this.summaryPrompt = summaryPrompt;
    }

    public DebateSummary summarize(String debate) {
        return chatClient.prompt()
                .system(summaryPrompt)
                .user(debate)
                .call()
                .entity(DebateSummary.class);
    }
}
