package com.ssafy.domain.judgment.client;

import com.ssafy.domain.judgment.client.dto.JudgmentResult;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public class JudgmentAiClient {
    private final ChatClient chatClient;
    private final Resource judgePrompt;

    public JudgmentAiClient(ChatClient.Builder builder,
                            @Value("classpath:prompts/judge-system.txt") Resource judgePrompt) {
        this.chatClient = builder.build();
        this.judgePrompt = judgePrompt;
    }

    /** 토론 전체 내용을 AI에게 보내 항목별 점수와 사유를 받는다. */
    public JudgmentResult judge(String debate) {
        return chatClient.prompt()
                .system(judgePrompt)
                .user(debate)
                .call()
                .entity(JudgmentResult.class);
    }

    public String ping(String message) {
        return chatClient.prompt()
                .system("너는 공정한 밸런스게임의 심판이야 주제에 대해 찾아보고 A와 B의 1, 2, 3단계 주장과 의견을 파악해서" +
                "주제 관련성 30점, 논리성 30점, 타당성 30점, 상대를 존중했는지 10점으로 파악해서 각각 점수로 합산하여 최대 100점으로 표현해서" +
                "해당 게임의 승자와 각각의 점수를 알려줘")
                .user(message)
                .call()
                .content();
    }


}
