package com.ssafy.domain.judgment.client;

import com.ssafy.domain.judgment.client.dto.JudgmentResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 실제 OpenAI(GMS) API를 호출하는 테스트.
 * - backend/.env 의 OPENAI_API_KEY, OPENAI_MODEL, OPENAI_BASE_URL 이 필요하다.
 * - IntelliJ 실행 구성의 Working directory 를 $PROJECT_DIR$/backend 로 맞춰야 .env 를 읽는다.
 * - @SpringBootTest 라 전체 컨텍스트가 뜨므로 MySQL 도 켜져 있어야 한다.
 */
@SpringBootTest
class JudgmentAiClientTest {

    @Autowired
    private JudgmentAiClient judgmentAiClient;

    @Test
    void ping_간단한_메시지에_응답한다() {
        String answer = judgmentAiClient.ping("자기소개 한 줄 해줘");

        System.out.println("===== AI 응답 =====");
        System.out.println(answer);

        assertThat(answer).isNotBlank();
    }
    @Test
    void judge_토론을_주면_항목별_점수를_record로_받는다() {
        String debate = """
            [주제] 평생 한 계절만 살아야 한다면?
            [A의 선택지] 평생 여름
            [B의 선택지] 평생 겨울

            [1단계: 핵심 근거]
            [A-OPENING] A: 여름은 해가 길어 활동할 시간이 많고 즐길 거리도 많다.
            [B-OPENING] B: 추위는 껴입으면 막지만 더위는 벗는 데 한계가 있다.

            [2단계: 자유토론]
            [101] A: 더위는 에어컨으로 해결되지만 빙판길 사고는 막기 어렵다.
            [102] B: 에어컨은 실내에서만 통한다. 야외 활동이 많다는 네 장점과 모순이다.
            [103] A: 야외에서는 물놀이나 그늘로 더위를 피할 수 있다.

            [3단계: 최후 변론]
            [A-CLOSING] A: 활동할 수 있는 시간이 긴 여름이 삶을 더 풍부하게 한다.
            [B-CLOSING] B: 스스로 체온을 조절할 수 있는 겨울이 더 쾌적하다.
            """;

        JudgmentResult result = judgmentAiClient.judge(debate);
        System.out.println(result);

        assertThat(result.status()).isEqualTo(JudgmentResult.Status.SUCCESS);
        assertThat(result.playerA().scores().logic().score()).isBetween(0, 20);
        assertThat(result.playerB().scores().logic().score()).isBetween(0, 20);
    }

//    @Test
//    void ping_토론_내용을_주면_승자와_점수를_답한다() {
//        String debate = """
//                [주제] 평생 여름만 vs 평생 겨울만
//                [A측: 평생 여름]
//                1단계 변론: 여름은 해가 길어서 활동할 시간이 많고, 바다·계곡 같은 즐길 거리가 많다.
//                2단계 토론: 겨울은 난방비가 많이 들고 빙판길 사고도 잦다. 여름 더위는 에어컨으로 해결된다.
//                3단계 변론: 결국 삶의 활력과 즐거움은 여름이 더 크다.
//                [B측: 평생 겨울]
//                1단계 변론: 겨울은 껴입으면 추위를 막을 수 있지만 여름 더위는 벗어도 한계가 있다.
//                2단계 토론: 에어컨도 전기료가 들고, 여름엔 모기와 습기 때문에 잠도 설친다.
//                3단계 변론: 쾌적함과 건강을 생각하면 겨울이 낫다.
//                """;
//
//        String answer = judgmentAiClient.ping(debate);
//
//        System.out.println("===== AI 판정 =====");
//        System.out.println(answer);
//
//        assertThat(answer).isNotBlank();
//    }
}
