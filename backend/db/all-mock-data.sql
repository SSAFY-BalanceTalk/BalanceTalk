-- BalanceTalk 목데이터
-- all-create.sql로 만든 빈 DB에 한 번 실행합니다. id를 직접 지정하므로 데이터가 이미 있으면 1062 오류가 납니다.
-- 이미지 파일은 backend/src/main/resources/images/cards/에 있습니다.
-- 회원, 방, 경기는 화면 확인용 가짜 데이터입니다. 목 회원으로는 로그인할 수 없습니다.

SET NAMES utf8mb4;
START TRANSACTION;

-- ===== 1. 카테고리 6개 =====
INSERT INTO categories (id, name, display_order) VALUES
    (1, '연애', 1),
    (2, '일상', 2),
    (3, 'if', 3),
    (4, '직장/학교', 4),
    (5, '음식', 5),
    (6, '매운맛', 6);

-- ===== 2. 주제 61개 (연애 11개, 나머지 10개씩, 카드 이미지 경로 포함) =====
-- 연애
INSERT INTO topics (id, category_id, question, assumptions, side_a_label, side_b_label, side_a_image_url, side_b_image_url) VALUES
    (1, 1, '어떤 애인이 좋을까?', NULL, '하루 종일 연락하는 애인', '하루 한 번만 연락하는 애인', '/cards/love-1-a.webp', '/cards/love-1-b.webp'),
    (2, 1, '연애에서 어느 쪽이 더 행복할까?', NULL, '나를 더 좋아하는 사람', '내가 더 좋아하는 사람', '/cards/love-2-a.webp', '/cards/love-2-b.webp'),
    (3, 1, '애인과 싸웠을 때 어떻게 풀까?', NULL, '싸우면 그날 바로 풀기', '하루 지나고 차분히 풀기', '/cards/love-3-a.webp', '/cards/love-3-b.webp'),
    (4, 1, '어떤 애인이 더 좋을까?', '둘 다 잘하는 애인은 없다', '기념일을 꼭 챙기는 애인', '평소에 잘해 주는 애인', '/cards/love-4-a.webp', '/cards/love-4-b.webp'),
    (5, 1, '누구와 연애할까?', '둘 다 나에게 호감이 있다', '첫눈에 반한 사람', '10년 지기 친구', '/cards/love-5-a.webp', '/cards/love-5-b.webp'),
    (6, 1, '나와 잘 맞는 애인은 누구일까?', NULL, '성격이 똑같은 애인', '성격이 정반대인 애인', '/cards/love-6-a.webp', '/cards/love-6-b.webp'),
    (7, 1, '애인과 휴대폰을 어디까지 공유할까?', '한번 정하면 바꿀 수 없다', '휴대폰 비밀번호 공유하기', '서로 휴대폰 절대 안 보기', '/cards/love-7-a.webp', '/cards/love-7-b.webp'),
    (8, 1, '어떤 거리의 연애가 나을까?', '만나는 횟수는 바꿀 수 없다', '매일 보는 동네 연애', '한 달에 한 번 보는 장거리 연애', '/cards/love-8-a.webp', '/cards/love-8-b.webp'),
    (9, 1, '어떤 말을 하는 애인이 좋을까?', NULL, '거짓말 못 하는 직설적인 애인', '선의의 거짓말을 하는 다정한 애인', '/cards/love-9-a.webp', '/cards/love-9-b.webp'),
    (10, 1, '어떤 연애를 하고 싶어?', NULL, '친구 같은 편한 연애', '늘 설레지만 불안한 연애', '/cards/love-10-a.webp', '/cards/love-10-b.webp'),
    (61, 1, '뭐가 더 화나나??', '더 화나는 쪽을 고른다', '내 애인이 애인의 전 애인(X)과 밤새 술자리', '내 애인이 애인의 이성친구와 1박2일 여행', '/cards/love-11-a.webp', '/cards/love-11-b.webp');

-- 일상
INSERT INTO topics (id, category_id, question, assumptions, side_a_label, side_b_label, side_a_image_url, side_b_image_url) VALUES
    (11, 2, '어떤 자취방을 고를까?', '월세와 방 크기는 같다', '초역세권 구식 자취방', '걸어서 15분 신축 자취방', '/cards/daily-1-a.webp', '/cards/daily-1-b.webp'),
    (12, 2, '어떤 생활 리듬이 더 좋을까?', '하루 수면 시간은 같다', '아침형 인간으로 살기', '저녁형 인간으로 살기', '/cards/daily-2-a.webp', '/cards/daily-2-b.webp'),
    (13, 2, '평생 한 계절만 살아야 한다면?', '다른 계절인 나라로 여행도 갈 수 없다', '평생 여름', '평생 겨울', '/cards/daily-3-a.webp', '/cards/daily-3-b.webp'),
    (14, 2, '여행은 어떻게 떠날까?', '여행지와 예산은 같다', '분 단위 계획 여행', '무계획 여행', '/cards/daily-4-a.webp', '/cards/daily-4-b.webp'),
    (15, 2, '평생 하나를 포기해야 한다면?', '한국에서 살아야 한다', '평생 에어컨 없이 살기', '평생 난방 없이 살기', '/cards/daily-5-a.webp', '/cards/daily-5-b.webp'),
    (16, 2, '주말을 어떻게 보낼까?', NULL, '집에서 쉬는 주말', '밖에서 노는 주말', '/cards/daily-6-a.webp', '/cards/daily-6-b.webp'),
    (17, 2, '어떤 친구 관계가 더 좋을까?', '다른 친구는 더 사귈 수 없다', '친한 친구 1명', '적당히 친한 친구 30명', '/cards/daily-7-a.webp', '/cards/daily-7-b.webp'),
    (18, 2, '평생 어디에서 살까?', '소득은 같고 이사할 수 없다', '도시에서 살기', '시골에서 살기', '/cards/daily-8-a.webp', '/cards/daily-8-b.webp'),
    (19, 2, '한 달 동안 무엇을 참을까?', '친구와 연락하는 것은 가능하다', '한 달간 스마트폰 없이 살기', '한 달간 친구 안 만나기', '/cards/daily-9-a.webp', '/cards/daily-9-b.webp'),
    (20, 2, '어떤 집에서 살까?', '내가 내는 월세는 같다', '룸메이트와 넓은 집', '혼자 좁은 원룸', '/cards/daily-10-a.webp', '/cards/daily-10-b.webp');

-- if
INSERT INTO topics (id, category_id, question, assumptions, side_a_label, side_b_label, side_a_image_url, side_b_image_url) VALUES
    (21, 3, '정복전쟁에서 누가 이길까?', '같은 병력과 시대 조건', '아서왕', '칭기즈칸', '/cards/if-1-a.webp', '/cards/if-1-b.webp'),
    (22, 3, '맨몸으로 싸우면 누가 이길까?', '무기 없이 평지에서 싸운다', '성인 100명', '고릴라 1마리', '/cards/if-2-a.webp', '/cards/if-2-b.webp'),
    (23, 3, '어떤 초능력을 가질까?', '원할 때 켜고 끌 수 있다', '투명인간 되기', '하늘 날기', '/cards/if-3-a.webp', '/cards/if-3-b.webp'),
    (24, 3, '인생을 바꿀 기회가 온다면?', '한 번만 고를 수 있다', '기억을 가지고 10년 전으로 돌아가기', '지금 현금 10억 받기', '/cards/if-4-a.webp', '/cards/if-4-b.webp'),
    (25, 3, '어떤 언어 능력을 가질까?', NULL, '동물과 대화하는 능력', '모든 언어를 하는 능력', '/cards/if-5-a.webp', '/cards/if-5-b.webp'),
    (26, 3, '무인도에 하나만 데려간다면?', '한 달 뒤에 구조되고, 스마트폰은 충전할 수 있다', '인터넷 되는 스마트폰', '제일 친한 친구', '/cards/if-6-a.webp', '/cards/if-6-b.webp'),
    (27, 3, '시간 여행을 한 번 한다면?', '한 번만 다녀올 수 있다', '과거로 돌아가기', '미래 미리 보고 오기', '/cards/if-7-a.webp', '/cards/if-7-b.webp'),
    (28, 3, '어떤 몸을 가질까?', '건강에는 문제가 없다', '잠을 안 자도 되는 몸', '안 먹어도 되는 몸', '/cards/if-8-a.webp', '/cards/if-8-b.webp'),
    (29, 3, '어떤 능력이 더 쓸모 있을까?', '하루에 세 번까지 쓸 수 있다', '순간이동 능력', '시간을 멈추는 능력', '/cards/if-9-a.webp', '/cards/if-9-b.webp'),
    (30, 3, '좀비 사태가 터지면 어디로 갈까?', '구조가 언제 올지 모른다', '대형마트에 숨기', '외딴섬으로 도망가기', '/cards/if-10-a.webp', '/cards/if-10-b.webp');

-- 직장/학교
INSERT INTO topics (id, category_id, question, assumptions, side_a_label, side_b_label, side_a_image_url, side_b_image_url) VALUES
    (31, 4, '어떤 직장을 고를까?', '연봉 외 조건은 같다', '재택근무 연봉 4천', '매일 출근 연봉 5천', '/cards/work-1-a.webp', '/cards/work-1-b.webp'),
    (32, 4, '평생 어떻게 살까?', '평생 바꿀 수 없고, 금액은 물가에 맞춰 오른다', '월 200 백수', '월 600 주 6일 야근', '/cards/work-2-a.webp', '/cards/work-2-b.webp'),
    (33, 4, '어떤 직장이 더 버틸 만할까?', '연봉은 같다', '좋은 상사, 나쁜 회사', '나쁜 상사, 좋은 회사', '/cards/work-3-a.webp', '/cards/work-3-b.webp'),
    (34, 4, '어떤 근무 방식이 나을까?', '연봉과 주 40시간 근무는 같다', '주 4일 10시간 근무', '주 5일 8시간 근무', '/cards/work-4-a.webp', '/cards/work-4-b.webp'),
    (35, 4, '첫 직장으로 어디를 고를까?', '연봉은 같고, 계약직은 2년이다', '대기업 계약직', '스타트업 정규직', '/cards/work-5-a.webp', '/cards/work-5-b.webp'),
    (36, 4, '어떤 일을 할까?', '근무 시간은 같다', '좋아하는 일 연봉 3천', '싫어하는 일 연봉 1억', '/cards/work-6-a.webp', '/cards/work-6-b.webp'),
    (37, 4, '개발자에게 더 괴로운 일은?', '더 괴로운 쪽을 고른다', '레거시 코드 유지보수', '매주 바뀌는 요구사항', '/cards/work-7-a.webp', '/cards/work-7-b.webp'),
    (38, 4, '누구와 팀플을 할까?', '팀을 바꿀 수 없다', '무임승차 팀원과 팀플', '모든 걸 통제하는 팀장과 팀플', '/cards/work-8-a.webp', '/cards/work-8-b.webp'),
    (39, 4, '어떤 과목을 수강할까?', '배우는 내용과 학점은 같다', '시험 100% 과목', '과제 100% 과목', '/cards/work-9-a.webp', '/cards/work-9-b.webp'),
    (40, 4, '어떤 동료와 일할까?', '매일 함께 일해야 한다', '일 잘하는데 무례한 동료', '일 못하는데 착한 동료', '/cards/work-10-a.webp', '/cards/work-10-b.webp');

-- 음식
INSERT INTO topics (id, category_id, question, assumptions, side_a_label, side_b_label, side_a_image_url, side_b_image_url) VALUES
    (41, 5, '탕수육, 어떻게 먹어야 할까?', NULL, '부먹', '찍먹', '/cards/food-1-a.webp', '/cards/food-1-b.webp'),
    (42, 5, '냉면은 무엇을 시킬까?', NULL, '물냉면', '비빔냉면', '/cards/food-2-a.webp', '/cards/food-2-b.webp'),
    (43, 5, '평생 하나를 끊어야 한다면?', NULL, '평생 탄산음료 금지', '평생 라면 금지', '/cards/food-3-a.webp', '/cards/food-3-b.webp'),
    (44, 5, '평생 한 가지 배달 음식만 먹는다면?', '메뉴의 종류는 자유롭게 고를 수 있다', '평생 치킨만 먹기', '평생 피자만 먹기', '/cards/food-4-a.webp', '/cards/food-4-b.webp'),
    (45, 5, '밥과 면 중 무엇을 포기할까?', NULL, '평생 밥 없이 살기', '평생 면 없이 살기', '/cards/food-5-a.webp', '/cards/food-5-b.webp'),
    (46, 5, '어떤 맛을 포기할까?', NULL, '평생 매운 음식 금지', '평생 단 음식 금지', '/cards/food-6-a.webp', '/cards/food-6-b.webp'),
    (47, 5, '민트초코의 정체는?', NULL, '민트초코는 디저트다', '민트초코는 치약이다', '/cards/food-7-a.webp', '/cards/food-7-b.webp'),
    (48, 5, '피자에 파인애플을 올려도 될까?', NULL, '파인애플 피자 찬성', '파인애플 피자 반대', '/cards/food-8-a.webp', '/cards/food-8-b.webp'),
    (49, 5, '평생 하나를 먹을 수 없다면?', '대체육과 글루텐프리 제품도 먹을 수 없다', '평생 고기 금지', '평생 밀가루 금지', '/cards/food-9-a.webp', '/cards/food-9-b.webp'),
    (50, 5, '어떤 식사가 더 행복할까?', '내가 내는 돈은 없다', '혼자 먹는 최고급 코스 요리', '친구들과 먹는 분식', '/cards/food-10-a.webp', '/cards/food-10-b.webp');

-- 매운맛
INSERT INTO topics (id, category_id, question, assumptions, side_a_label, side_b_label, side_a_image_url, side_b_image_url) VALUES
    (51, 6, '생각이 들린다면 어느 쪽이 나을까?', '끄거나 조절할 수 없다', '남의 생각이 다 들리기', '내 생각이 남에게 다 들리기', '/cards/spicy-1-a.webp', '/cards/spicy-1-b.webp'),
    (52, 6, '하나를 공개해야 한다면?', '가족과 친구도 모두 볼 수 있다', '내 검색 기록 전체 공개', '내 카톡 대화 전체 공개', '/cards/spicy-2-a.webp', '/cards/spicy-2-b.webp'),
    (53, 6, '꼭 하나를 먹어야 한다면?', '한 그릇을 다 먹어야 하고, 건강에는 문제가 없다', '똥맛 카레', '카레맛 똥', '/cards/spicy-3-a.webp', '/cards/spicy-3-b.webp'),
    (54, 6, '평생 하나를 못 한다면?', '가글과 물티슈 같은 대체품도 쓸 수 없다', '평생 양치 안 하기', '평생 샤워 안 하기', '/cards/spicy-4-a.webp', '/cards/spicy-4-b.webp'),
    (55, 6, '더 견딜 만한 창피함은?', '영상은 삭제할 수 없다', '흑역사 영상 유튜브 공개', '평생 랩으로만 말하기', '/cards/spicy-5-a.webp', '/cards/spicy-5-b.webp'),
    (56, 6, '누구와 같은 팀에서 일할까?', '1년 동안 팀을 바꿀 수 없다', '전 애인과 같은 팀', '전 애인의 새 애인과 같은 팀', '/cards/spicy-6-a.webp', '/cards/spicy-6-b.webp'),
    (57, 6, '머리 위에 숫자가 뜬다면?', '모든 사람에게 보이고 가릴 수 없다', '내 통장 잔고 표시', '내 연애 횟수 표시', '/cards/spicy-7-a.webp', '/cards/spicy-7-b.webp'),
    (58, 6, '어떤 메시지 실수가 더 나을까?', '상대가 이미 읽어서 삭제할 수 없다', '단톡방에 뒷담화 잘못 보내기', '부모님께 애인용 카톡 잘못 보내기', '/cards/spicy-8-a.webp', '/cards/spicy-8-b.webp'),
    (59, 6, '거짓말과 관련된 저주에 걸린다면?', '평생 풀리지 않는다', '평생 거짓말 못 하기', '평생 남의 거짓말에 무조건 속기', '/cards/spicy-9-a.webp', '/cards/spicy-9-b.webp'),
    (60, 6, '내 죽음에 대해 하나를 안다면?', '알아도 바꿀 수 없다', '내가 죽는 날짜 알기', '내가 죽는 이유 알기', '/cards/spicy-10-a.webp', '/cards/spicy-10-b.webp');

-- ===== 3. 목 회원 4명 =====
INSERT INTO users (id, provider, provider_id, email, nickname) VALUES
    (1, 'GOOGLE', 'mock-google-1', 'mock1@example.com', '부먹장인'),
    (2, 'GOOGLE', 'mock-google-2', 'mock2@example.com', '밸런스왕'),
    (3, 'GOOGLE', 'mock-google-3', 'mock3@example.com', '토론초보'),
    (4, 'GOOGLE', 'mock-google-4', 'mock4@example.com', '반박요정');

-- ===== 4. 방: 대기 중 2개(로비 확인용), 끝난 방 3개 =====
INSERT INTO rooms (id, category_id, selected_topic_id, title, visibility, status, opening_seconds, debate_seconds, closing_seconds) VALUES
    (1, 5, 42, '냉면 토론 한 판 하실 분', 'PUBLIC', 'WAITING', 60, 180, 60),
    (2, 3, NULL, 'if 랜덤 주제로 붙어요', 'PUBLIC', 'WAITING', 60, 180, 60);

INSERT INTO rooms (id, category_id, selected_topic_id, title, visibility, status, opening_seconds, debate_seconds, closing_seconds, created_at, closed_at) VALUES
    (3, 5, 41, '탕수육 결판내자', 'PUBLIC', 'CLOSED', 60, 180, 60, '2026-12-19 20:00:00', '2026-12-19 20:06:00'),
    (4, 3, 21, '아서왕 대 칭기즈칸', 'PUBLIC', 'CLOSED', 60, 180, 60, '2026-12-20 21:00:00', '2026-12-20 21:06:00'),
    (5, 1, 8, '장거리 연애 가능?', 'PUBLIC', 'CLOSED', 60, 180, 60, '2026-12-21 19:30:00', '2026-12-21 19:36:00');

INSERT INTO room_members (room_id, user_id, seat_no, is_host, is_ready) VALUES
    (1, 1, 1, 1, 0),
    (2, 2, 1, 1, 0);

-- ===== 5. 끝난 경기 3개 =====
INSERT INTO games (id, room_id, category_id, topic_id, question, assumptions, side_a_label, side_b_label, opening_seconds, debate_seconds, closing_seconds, status, stage, started_at, stage_ends_at) VALUES
    (1, 3, 5, 41, '탕수육, 어떻게 먹어야 할까?', NULL, '부먹', '찍먹', 60, 180, 60, 'FINISHED', 'CLOSING', '2026-12-19 20:00:00', '2026-12-19 20:05:00'),
    (2, 4, 3, 21, '정복전쟁에서 누가 이길까?', '같은 병력과 시대 조건', '아서왕', '칭기즈칸', 60, 180, 60, 'FINISHED', 'CLOSING', '2026-12-20 21:00:00', '2026-12-20 21:05:00'),
    (3, 5, 1, 8, '어떤 거리의 연애가 나을까?', '만나는 횟수는 바꿀 수 없다', '매일 보는 동네 연애', '한 달에 한 번 보는 장거리 연애', 60, 180, 60, 'FINISHED', 'CLOSING', '2026-12-21 19:30:00', '2026-12-21 19:35:00');

INSERT INTO game_players (game_id, user_id, side) VALUES
    (1, 1, 'A'),
    (1, 2, 'B'),
    (2, 3, 'A'),
    (2, 2, 'B'),
    (3, 4, 'A'),
    (3, 1, 'B');

INSERT INTO arguments (game_id, user_id, stage, content, submitted_at) VALUES
    (1, 1, 'OPENING', '소스가 튀김에 배어야 탕수육이라는 요리가 완성됩니다. 부먹은 고기, 튀김옷, 소스의 맛을 한입에 고르게 즐길 수 있습니다.', '2026-12-19 20:00:40'),
    (1, 2, 'OPENING', '탕수육의 핵심은 바삭함입니다. 찍먹은 마지막 한 조각까지 바삭하고, 소스 양도 각자 조절할 수 있습니다.', '2026-12-19 20:00:45'),
    (1, 1, 'CLOSING', '바삭함만 원한다면 튀김을 먹으면 됩니다. 소스와 하나가 되는 부먹이 탕수육다운 방법입니다.', '2026-12-19 20:04:40'),
    (1, 2, 'CLOSING', '찍먹은 모두의 취향을 지켜 줍니다. 부으면 되돌릴 수 없지만 찍으면 언제든 조절할 수 있습니다.', '2026-12-19 20:04:50'),
    (2, 3, 'OPENING', '아서왕은 원탁의 기사라는 정예 지휘관을 두었습니다. 같은 병력이라면 지휘관의 질과 충성심이 승패를 가릅니다.', '2026-12-20 21:00:40'),
    (2, 2, 'OPENING', '칭기즈칸은 실제로 대륙을 정복한 지휘관입니다. 기동력과 정보전, 유인 전술이 여러 전쟁에서 증명되었습니다.', '2026-12-20 21:00:45'),
    (2, 3, 'CLOSING', '기사들의 결속은 어떤 전술에도 쉽게 무너지지 않습니다. 끝까지 버티는 쪽은 아서왕의 군대입니다.', '2026-12-20 21:04:40'),
    (2, 2, 'CLOSING', '정복전쟁은 버티기가 아니라 넓은 땅을 빠르게 차지하는 싸움입니다. 이 조건에서는 칭기즈칸이 앞섭니다.', '2026-12-20 21:04:50'),
    (3, 4, 'OPENING', '연애는 함께 보내는 시간이 쌓여 깊어집니다. 동네 연애는 힘든 날 바로 만나 위로해 줄 수 있습니다.', '2026-12-21 19:30:40'),
    (3, 1, 'OPENING', '한 달에 한 번 만나면 매번 설렙니다. 각자의 생활을 지키면서 만남에 집중할 수 있습니다.', '2026-12-21 19:30:45'),
    (3, 4, 'CLOSING', '설렘은 만나는 횟수가 아니라 서로의 노력에서 나옵니다. 필요할 때 곁에 있는 연애가 오래갑니다.', '2026-12-21 19:34:40'),
    (3, 1, 'CLOSING', '가까이 있다고 더 사랑하는 것은 아닙니다. 떨어져 있어도 믿는 관계가 더 단단합니다.', '2026-12-21 19:34:50');

INSERT INTO chat_messages (id, game_id, user_id, client_message_id, content, created_at) VALUES
    (1, 1, 2, '00000000-0000-0000-0000-000000000001', '부으면 5분만 지나도 눅눅해지지 않나요?', '2026-12-19 20:01:20'),
    (2, 1, 1, '00000000-0000-0000-0000-000000000002', '갓 부었을 때는 겉은 촉촉하고 속은 바삭합니다. 원래 소스에 볶아 내던 요리이기도 하고요.', '2026-12-19 20:01:50'),
    (3, 1, 2, '00000000-0000-0000-0000-000000000003', '배달로 먹을 때는 그 바삭함이 남아 있지 않습니다.', '2026-12-19 20:02:20'),
    (4, 1, 1, '00000000-0000-0000-0000-000000000004', '배달이면 이미 식어서 따뜻한 소스를 부어야 더 맛있습니다.', '2026-12-19 20:02:50'),
    (5, 2, 3, '00000000-0000-0000-0000-000000000005', '성에서 방어하면 기마병은 힘을 못 씁니다.', '2026-12-20 21:01:20'),
    (6, 2, 2, '00000000-0000-0000-0000-000000000006', '몽골군은 공성 기술자를 받아들여 큰 성도 함락했습니다. 게다가 주제는 방어전이 아니라 정복전쟁입니다.', '2026-12-20 21:01:50'),
    (7, 2, 3, '00000000-0000-0000-0000-000000000007', '그래도 원탁의 기사는 배신이 없습니다.', '2026-12-20 21:02:20'),
    (8, 2, 2, '00000000-0000-0000-0000-000000000008', '전설에서도 원탁은 내부 갈등으로 무너졌습니다.', '2026-12-20 21:02:50'),
    (9, 3, 1, '00000000-0000-0000-0000-000000000009', '매일 보면 금방 질리지 않나요?', '2026-12-21 19:31:20'),
    (10, 3, 4, '00000000-0000-0000-0000-00000000000a', '매일 볼 수 있어도 할 일은 각자 할 수 있습니다. 반대로 장거리는 보고 싶어도 못 봅니다.', '2026-12-21 19:31:50'),
    (11, 3, 1, '00000000-0000-0000-0000-00000000000b', '대신 영상 통화로 매일 연락할 수 있습니다.', '2026-12-21 19:32:20'),
    (12, 3, 4, '00000000-0000-0000-0000-00000000000c', '아플 때 영상 통화로 죽을 끓여 줄 수는 없습니다.', '2026-12-21 19:32:50');

-- ===== 6. AI 요약, 판정, 승리 카드 =====
INSERT INTO game_stage_summaries (game_id, stage, summary_a, summary_b) VALUES
    (1, 'FREE_DEBATE', '소스가 배어야 요리가 완성되며, 배달이라면 따뜻한 소스를 붓는 편이 더 맛있다고 주장했다.', '부으면 금방 눅눅해지고, 배달에서는 바삭함을 지키기 어렵다고 주장했다.'),
    (2, 'FREE_DEBATE', '성에서 방어하면 기마병을 막을 수 있고, 기사들의 충성심이 강점이라고 주장했다.', '몽골군의 공성 능력과 정복전쟁이라는 조건을 들어 칭기즈칸이 유리하다고 주장했다.'),
    (3, 'FREE_DEBATE', '가까우면 필요할 때 바로 만날 수 있고, 영상 통화로는 곁을 대신할 수 없다고 주장했다.', '매일 보면 질릴 수 있고, 떨어져 있어도 영상 통화로 이어질 수 있다고 주장했다.');

INSERT INTO judgments (game_id, status, winner_side, winner_user_id, score_a, score_b, summary, detail) VALUES
    (1, 'COMPLETED', 'A', 1, 87, 77, 'A는 배달 상황에 대한 반론을 따뜻한 소스의 장점으로 되받았습니다. B는 바삭함과 선택권을 일관되게 내세웠지만 A의 재반박에는 답하지 못했습니다.', '{"status": "SUCCESS", "errorReason": null, "playerA": {"scores": {"logic": {"reason": "주장과 이유의 연결을 평가했습니다.", "score": 17, "evidenceMessageIds": ["A-OPENING"]}, "evidence": {"reason": "근거의 구체성을 평가했습니다.", "score": 12, "evidenceMessageIds": ["A-OPENING"]}, "rebuttal": {"reason": "상대 주장에 답한 정도를 평가했습니다.", "score": 18, "evidenceMessageIds": ["2", "4"]}, "defense": {"reason": "반론을 막아 낸 정도를 평가했습니다.", "score": 13, "evidenceMessageIds": ["2", "4"]}, "consistency": {"reason": "입장을 유지한 정도를 평가했습니다.", "score": 9, "evidenceMessageIds": ["A-CLOSING"]}, "persuasion": {"reason": "표현의 설득력을 평가했습니다.", "score": 9, "evidenceMessageIds": ["A-CLOSING"]}, "creativity": {"reason": "새로운 관점을 평가했습니다.", "score": 4, "evidenceMessageIds": []}, "attitude": {"reason": "상대를 존중하는 태도를 평가했습니다.", "score": 5, "evidenceMessageIds": []}}, "strength": "핵심 주장을 끝까지 일관되게 유지했습니다.", "improvement": "주장을 뒷받침할 구체적인 사례를 더하면 좋겠습니다.", "bestMessageId": "4"}, "playerB": {"scores": {"logic": {"reason": "주장과 이유의 연결을 평가했습니다.", "score": 16, "evidenceMessageIds": ["B-OPENING"]}, "evidence": {"reason": "근거의 구체성을 평가했습니다.", "score": 11, "evidenceMessageIds": ["B-OPENING"]}, "rebuttal": {"reason": "상대 주장에 답한 정도를 평가했습니다.", "score": 14, "evidenceMessageIds": ["1", "3"]}, "defense": {"reason": "반론을 막아 낸 정도를 평가했습니다.", "score": 11, "evidenceMessageIds": ["1", "3"]}, "consistency": {"reason": "입장을 유지한 정도를 평가했습니다.", "score": 9, "evidenceMessageIds": ["B-CLOSING"]}, "persuasion": {"reason": "표현의 설득력을 평가했습니다.", "score": 8, "evidenceMessageIds": ["B-CLOSING"]}, "creativity": {"reason": "새로운 관점을 평가했습니다.", "score": 3, "evidenceMessageIds": []}, "attitude": {"reason": "상대를 존중하는 태도를 평가했습니다.", "score": 5, "evidenceMessageIds": []}}, "strength": "핵심 주장을 끝까지 일관되게 유지했습니다.", "improvement": "주장을 뒷받침할 구체적인 사례를 더하면 좋겠습니다.", "bestMessageId": "3"}, "keyMoment": {"speaker": "A", "messageId": "4"}, "judgmentSummary": "A는 배달 상황에 대한 반론을 따뜻한 소스의 장점으로 되받았습니다. B는 바삭함과 선택권을 일관되게 내세웠지만 A의 재반박에는 답하지 못했습니다."}'),
    (2, 'COMPLETED', 'B', 2, 66, 94, 'A는 충성심과 방어전의 이점을 내세웠습니다. B는 공성 기술과 원탁의 내부 갈등을 들어 두 논점에 모두 직접 답했고, 주제의 조건도 잘 활용했습니다.', '{"status": "SUCCESS", "errorReason": null, "playerA": {"scores": {"logic": {"reason": "주장과 이유의 연결을 평가했습니다.", "score": 13, "evidenceMessageIds": ["A-OPENING"]}, "evidence": {"reason": "근거의 구체성을 평가했습니다.", "score": 9, "evidenceMessageIds": ["A-OPENING"]}, "rebuttal": {"reason": "상대 주장에 답한 정도를 평가했습니다.", "score": 11, "evidenceMessageIds": ["5", "7"]}, "defense": {"reason": "반론을 막아 낸 정도를 평가했습니다.", "score": 9, "evidenceMessageIds": ["5", "7"]}, "consistency": {"reason": "입장을 유지한 정도를 평가했습니다.", "score": 8, "evidenceMessageIds": ["A-CLOSING"]}, "persuasion": {"reason": "표현의 설득력을 평가했습니다.", "score": 7, "evidenceMessageIds": ["A-CLOSING"]}, "creativity": {"reason": "새로운 관점을 평가했습니다.", "score": 4, "evidenceMessageIds": []}, "attitude": {"reason": "상대를 존중하는 태도를 평가했습니다.", "score": 5, "evidenceMessageIds": []}}, "strength": "핵심 주장을 끝까지 일관되게 유지했습니다.", "improvement": "주장을 뒷받침할 구체적인 사례를 더하면 좋겠습니다.", "bestMessageId": "7"}, "playerB": {"scores": {"logic": {"reason": "주장과 이유의 연결을 평가했습니다.", "score": 19, "evidenceMessageIds": ["B-OPENING"]}, "evidence": {"reason": "근거의 구체성을 평가했습니다.", "score": 14, "evidenceMessageIds": ["B-OPENING"]}, "rebuttal": {"reason": "상대 주장에 답한 정도를 평가했습니다.", "score": 19, "evidenceMessageIds": ["6", "8"]}, "defense": {"reason": "반론을 막아 낸 정도를 평가했습니다.", "score": 14, "evidenceMessageIds": ["6", "8"]}, "consistency": {"reason": "입장을 유지한 정도를 평가했습니다.", "score": 10, "evidenceMessageIds": ["B-CLOSING"]}, "persuasion": {"reason": "표현의 설득력을 평가했습니다.", "score": 9, "evidenceMessageIds": ["B-CLOSING"]}, "creativity": {"reason": "새로운 관점을 평가했습니다.", "score": 4, "evidenceMessageIds": []}, "attitude": {"reason": "상대를 존중하는 태도를 평가했습니다.", "score": 5, "evidenceMessageIds": []}}, "strength": "핵심 주장을 끝까지 일관되게 유지했습니다.", "improvement": "주장을 뒷받침할 구체적인 사례를 더하면 좋겠습니다.", "bestMessageId": "8"}, "keyMoment": {"speaker": "B", "messageId": "8"}, "judgmentSummary": "A는 충성심과 방어전의 이점을 내세웠습니다. B는 공성 기술과 원탁의 내부 갈등을 들어 두 논점에 모두 직접 답했고, 주제의 조건도 잘 활용했습니다."}'),
    (3, 'COMPLETED', 'A', 4, 93, 75, 'A는 아플 때의 예시로 직접 만나는 것의 가치를 구체적으로 보여 주었습니다. B는 신뢰와 설렘을 강조했지만 영상 통화의 한계에 대한 지적에는 답하지 못했습니다.', '{"status": "SUCCESS", "errorReason": null, "playerA": {"scores": {"logic": {"reason": "주장과 이유의 연결을 평가했습니다.", "score": 18, "evidenceMessageIds": ["A-OPENING"]}, "evidence": {"reason": "근거의 구체성을 평가했습니다.", "score": 13, "evidenceMessageIds": ["A-OPENING"]}, "rebuttal": {"reason": "상대 주장에 답한 정도를 평가했습니다.", "score": 19, "evidenceMessageIds": ["10", "12"]}, "defense": {"reason": "반론을 막아 낸 정도를 평가했습니다.", "score": 14, "evidenceMessageIds": ["10", "12"]}, "consistency": {"reason": "입장을 유지한 정도를 평가했습니다.", "score": 9, "evidenceMessageIds": ["A-CLOSING"]}, "persuasion": {"reason": "표현의 설득력을 평가했습니다.", "score": 10, "evidenceMessageIds": ["A-CLOSING"]}, "creativity": {"reason": "새로운 관점을 평가했습니다.", "score": 5, "evidenceMessageIds": []}, "attitude": {"reason": "상대를 존중하는 태도를 평가했습니다.", "score": 5, "evidenceMessageIds": []}}, "strength": "핵심 주장을 끝까지 일관되게 유지했습니다.", "improvement": "주장을 뒷받침할 구체적인 사례를 더하면 좋겠습니다.", "bestMessageId": "12"}, "playerB": {"scores": {"logic": {"reason": "주장과 이유의 연결을 평가했습니다.", "score": 15, "evidenceMessageIds": ["B-OPENING"]}, "evidence": {"reason": "근거의 구체성을 평가했습니다.", "score": 10, "evidenceMessageIds": ["B-OPENING"]}, "rebuttal": {"reason": "상대 주장에 답한 정도를 평가했습니다.", "score": 13, "evidenceMessageIds": ["9", "11"]}, "defense": {"reason": "반론을 막아 낸 정도를 평가했습니다.", "score": 11, "evidenceMessageIds": ["9", "11"]}, "consistency": {"reason": "입장을 유지한 정도를 평가했습니다.", "score": 9, "evidenceMessageIds": ["B-CLOSING"]}, "persuasion": {"reason": "표현의 설득력을 평가했습니다.", "score": 8, "evidenceMessageIds": ["B-CLOSING"]}, "creativity": {"reason": "새로운 관점을 평가했습니다.", "score": 4, "evidenceMessageIds": []}, "attitude": {"reason": "상대를 존중하는 태도를 평가했습니다.", "score": 5, "evidenceMessageIds": []}}, "strength": "핵심 주장을 끝까지 일관되게 유지했습니다.", "improvement": "주장을 뒷받침할 구체적인 사례를 더하면 좋겠습니다.", "bestMessageId": "11"}, "keyMoment": {"speaker": "A", "messageId": "12"}, "judgmentSummary": "A는 아플 때의 예시로 직접 만나는 것의 가치를 구체적으로 보여 주었습니다. B는 신뢰와 설렘을 강조했지만 영상 통화의 한계에 대한 지적에는 답하지 못했습니다."}');

INSERT INTO collected_cards (user_id, game_id, topic_id, category_name, topic_question, my_claim, my_claim_image_url, opponent_claim, opponent_nickname, score, opening_argument, ai_summary, closing_argument, acquired_at) VALUES
    (1, 1, 41, '음식', '탕수육, 어떻게 먹어야 할까?', '부먹', '/cards/food-1-a.webp', '찍먹', '밸런스왕', 87, '소스가 튀김에 배어야 탕수육이라는 요리가 완성됩니다. 부먹은 고기, 튀김옷, 소스의 맛을 한입에 고르게 즐길 수 있습니다.', '소스가 배어야 요리가 완성되며, 배달이라면 따뜻한 소스를 붓는 편이 더 맛있다고 주장했다.', '바삭함만 원한다면 튀김을 먹으면 됩니다. 소스와 하나가 되는 부먹이 탕수육다운 방법입니다.', '2026-12-19 20:06:00'),
    (2, 2, 21, 'if', '정복전쟁에서 누가 이길까?', '칭기즈칸', '/cards/if-1-b.webp', '아서왕', '토론초보', 94, '칭기즈칸은 실제로 대륙을 정복한 지휘관입니다. 기동력과 정보전, 유인 전술이 여러 전쟁에서 증명되었습니다.', '몽골군의 공성 능력과 정복전쟁이라는 조건을 들어 칭기즈칸이 유리하다고 주장했다.', '정복전쟁은 버티기가 아니라 넓은 땅을 빠르게 차지하는 싸움입니다. 이 조건에서는 칭기즈칸이 앞섭니다.', '2026-12-20 21:06:00'),
    (4, 3, 8, '연애', '어떤 거리의 연애가 나을까?', '매일 보는 동네 연애', '/cards/love-8-a.webp', '한 달에 한 번 보는 장거리 연애', '부먹장인', 93, '연애는 함께 보내는 시간이 쌓여 깊어집니다. 동네 연애는 힘든 날 바로 만나 위로해 줄 수 있습니다.', '가까우면 필요할 때 바로 만날 수 있고, 영상 통화로는 곁을 대신할 수 없다고 주장했다.', '설렘은 만나는 횟수가 아니라 서로의 노력에서 나옵니다. 필요할 때 곁에 있는 연애가 오래갑니다.', '2026-12-21 19:36:00');

COMMIT;

-- [선택] 내 카드도감에서 목 카드를 보려면, 구글로 한 번 로그인한 뒤 이메일을 바꿔서 아래 문장만 실행하세요.
-- UPDATE collected_cards
-- SET user_id = (SELECT id FROM users WHERE email = '내이메일@gmail.com')
-- WHERE game_id IN (1, 2, 3);
