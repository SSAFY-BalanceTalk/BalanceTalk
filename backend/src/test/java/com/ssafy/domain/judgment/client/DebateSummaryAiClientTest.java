package com.ssafy.domain.judgment.client;

import com.ssafy.domain.judgment.client.dto.DebateSummary;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/** 실제 AI를 호출하는 테스트. 실행 조건은 JudgmentAiClientTest와 같다. */
@SpringBootTest
class DebateSummaryAiClientTest {

    @Autowired
    private DebateSummaryAiClient debateSummaryAiClient;

    @Test
    void 자유토론을_참가자별_한_줄로_요약한다() {
        String debate = """
                [주제] 평생 한 계절만 살아야 한다면?
                [전제 조건] (없음)
                [A의 선택지] 평생 여름
                [B의 선택지] 평생 겨울

                [2단계: 자유토론]
                [101] A: 더위는 에어컨으로 해결되지만 빙판길 사고는 막기 어렵다.
                [102] B: 에어컨은 실내에서만 통한다. 야외 활동이 많다는 네 장점과 모순이다.
                [103] A: 야외에서는 물놀이나 그늘로 더위를 피할 수 있다.
                """;

        DebateSummary summary = debateSummaryAiClient.summarize(debate);
        System.out.println("A: " + summary.summaryA());
        System.out.println("B: " + summary.summaryB());

        assertThat(summary.summaryA()).isNotBlank();
        assertThat(summary.summaryB()).isNotBlank();
    }
}
