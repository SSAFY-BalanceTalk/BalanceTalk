export const categorySeed = [
    { id: 'all', label: '🌐 전체' },
    { id: 'love', label: '💙 연애' },
    { id: 'daily', label: '📘 일상' },
    { id: 'if', label: '🏠 if (가정)' },
    { id: 'work', label: '🎓 직장/학교' },
    { id: 'food', label: '🍲 음식' },
    { id: 'spicy', label: '🔥 매운맛' }
];

// 카테고리별 주제. 방장이 직접 고르거나, 카테고리 안에서 랜덤으로 정해집니다.
export const topicSeed = {
    love: [
        { id: 'love-1', sideA: '애인의 이성친구와 단둘이 밤새 술 가능', sideB: '애인의 이성친구와 단둘이 술은 절대 불가' },
        { id: 'love-2', sideA: '하루 종일 연락하는 애인', sideB: '하루 한 번만 연락하는 애인' },
        { id: 'love-3', sideA: '첫눈에 반한 사람', sideB: '10년 지기 친구' },
        { id: 'love-4', sideA: '기념일을 꼭 챙기는 애인', sideB: '평소에 잘해 주는 애인' },
        { id: 'love-5', sideA: '싸우면 그날 바로 풀기', sideB: '하루 지나고 차분히 풀기' },
        { id: 'love-6', sideA: '나를 더 좋아하는 사람', sideB: '내가 더 좋아하는 사람' },
        { id: 'love-7', sideA: '데이트 비용 반반', sideB: '데이트 비용 번갈아 내기' },
    ],
    daily: [
        { id: 'daily-1', sideA: '초역세권 구식 자취방', sideB: '걸어서 15분 신축 자취방' },
        { id: 'daily-2', sideA: '아침형 인간으로 살기', sideB: '저녁형 인간으로 살기' },
        { id: 'daily-3', sideA: '평생 여름만 있기', sideB: '평생 겨울만 있기' },
        { id: 'daily-4', sideA: '배달비 5천 원 내고 배달', sideB: '왕복 30분 걸어서 포장' },
        { id: 'daily-5', sideA: '여행 계획 분 단위로 짜기', sideB: '무계획 여행' },
        { id: 'daily-6', sideA: '평생 에어컨 없이 살기', sideB: '평생 난방 없이 살기' },
        { id: 'daily-7', sideA: '집에서 쉬는 주말', sideB: '밖에 나가 노는 주말' },
    ],
    if: [
        { id: 'if-1', sideA: '정복전쟁에서 아서왕', sideB: '정복전쟁에서 칭기즈칸' },
        { id: 'if-2', sideA: '과거로 돌아가기', sideB: '미래 미리 보고 오기' },
        { id: 'if-3', sideA: '투명인간 되기', sideB: '하늘 날기' },
        { id: 'if-4', sideA: '기억 가지고 10년 전으로 돌아가기', sideB: '지금 바로 현금 10억 받기' },
        { id: 'if-5', sideA: '동물과 대화하는 능력', sideB: '세상 모든 언어를 하는 능력' },
        { id: 'if-6', sideA: '무인도에 인터넷 되는 스마트폰', sideB: '무인도에 제일 친한 친구' },
        { id: 'if-7', sideA: '현대에 세종대왕 데려오기', sideB: '현대에 레오나르도 다빈치 데려오기' },
        { id: 'if-8', sideA: '성인 100명', sideB: '고릴라 1마리' },
    ],
    work: [
        { id: 'work-1', sideA: '월 200 백수 (평생 물가 연동)', sideB: '월 600 주 6일 야근' },
        { id: 'work-2', sideA: '재택근무 연봉 4천', sideB: '매일 출근 연봉 5천' },
        { id: 'work-3', sideA: '좋은 상사, 나쁜 회사', sideB: '나쁜 상사, 좋은 회사' },
        { id: 'work-4', sideA: '주 4일 하루 10시간 근무', sideB: '주 5일 하루 8시간 근무' },
        { id: 'work-5', sideA: '대기업 계약직', sideB: '스타트업 정규직' },
        { id: 'work-6', sideA: '좋아하는 일 연봉 3천', sideB: '싫어하는 일 연봉 1억' },
        { id: 'work-7', sideA: '매주 회식하는 회사', sideB: '회식은 없지만 퇴근 후 단톡방 업무 연락' },
        { id: 'work-8', sideA: '레거시 코드 유지보수', sideB: '매주 바뀌는 요구사항' },
    ],
    food: [
        { id: 'food-1', sideA: '평생 탄산음료 안 마시기', sideB: '평생 라면 안 먹기' },
        { id: 'food-2', sideA: '평생 치킨만 먹기', sideB: '평생 피자만 먹기' },
        { id: 'food-3', sideA: '탕수육 부먹', sideB: '탕수육 찍먹' },
        { id: 'food-4', sideA: '평생 밥 없이 살기', sideB: '평생 면 없이 살기' },
        { id: 'food-5', sideA: '평생 매운 음식 금지', sideB: '평생 단 음식 금지' },
        { id: 'food-6', sideA: '평생 삼겹살만', sideB: '평생 치킨만' },
        { id: 'food-7', sideA: '물냉면', sideB: '비빔냉면' },
    ],
    spicy: [
        { id: 'spicy-1', sideA: '평생 양치 안 하기 (가글·치실도 금지)', sideB: '평생 샤워 안 하기 (물티슈·향수도 금지)' },
        { id: 'spicy-2', sideA: '남의 생각이 다 들리기', sideB: '내 생각이 남에게 다 들리기' },
        { id: 'spicy-3', sideA: '똥맛 카레', sideB: '카레맛 똥' },
        { id: 'spicy-4', sideA: '내 검색 기록 전체 공개', sideB: '내 카톡 대화 전체 공개' },
        { id: 'spicy-5', sideA: '흑역사 영상이 유튜브에 공개', sideB: '평생 말할 때마다 랩으로 말하기' },
        { id: 'spicy-6', sideA: '평생 와이파이 없이 살기', sideB: '평생 겨울에도 반팔만 입기' },
    ],
};

export const roomSeed = [
    {
        id: '1043',
        category: 'food',
        status: 'waiting',
        title: '친구끼리만 하는 음식 토론방',
        topicMode: 'random',
        topicId: null,
        host: '먹방러',
        players: 1,
        isPrivate: true,
        // 목업용 비밀번호. 실제로는 서버에만 해시로 저장하고 프론트로 보내지 않습니다.
        password: '1234',
        inviteCode: 'FD7GUM',
        timeLimit: '30초/120초/30초',
        phaseConfig: { step1: 30, step2: 120, step3: 30 }
    },
    {
        id: '1042',
        category: 'spicy',
        status: 'waiting',
        title: '진짜 난제만 모음 / 논리로 찢어드립니다',
        topicMode: 'random',
        topicId: null,
        host: '논리왕김코딩',
        players: 1,
        isPrivate: false,
        password: null,
        inviteCode: 'K7Q2MX',
        timeLimit: '30초/180초/40초',
        phaseConfig: { step1: 30, step2: 180, step3: 40 }
    },
    {
        id: '1041',
        category: 'love',
        status: 'playing',
        title: '연애 가치관 1대1 맞짱 토론',
        topicMode: 'pick',
        topicId: 'love-1',
        host: '연애박사',
        players: 2,
        isPrivate: true,
        password: '0000',
        inviteCode: 'LV4R9P',
        timeLimit: '20초/120초/30초',
        phaseConfig: { step1: 20, step2: 120, step3: 30 }
    },
    {
        id: '1040',
        category: 'work',
        status: 'waiting',
        title: '대학생/직장인 현실 밸런스 ㄱㄱ',
        topicMode: 'random',
        topicId: null,
        host: '칼퇴기원',
        players: 1,
        isPrivate: false,
        password: null,
        inviteCode: 'WRK8TB',
        timeLimit: '20초/100초/30초',
        phaseConfig: { step1: 20, step2: 100, step3: 30 }
    },
    {
        id: '1039',
        category: 'if',
        status: 'playing',
        title: '빠른 진행, AI 판정 깔끔하게 승복할 분만',
        topicMode: 'pick',
        topicId: 'if-1',
        host: '시간여행자',
        players: 2,
        isPrivate: false,
        password: null,
        inviteCode: 'IF3HZN',
        timeLimit: '40초/300초/60초',
        phaseConfig: { step1: 40, step2: 300, step3: 60 }
    }
];

export const cardSeed = [
    {
        id: 1,
        category: 'food',
        claim: '평생 탄산음료 안 마시기',
        opponentClaim: '평생 라면 안 먹기',
        score: 91,
        acquiredAt: '2026.11.24',
        step1Argument: '탄산음료는 탄산수나 주스로 대체가 가능하지만, 라면의 국물과 면발 조화는 대체제가 없습니다.',
        step2AiSummary: '대체 음료의 존재와 건강상의 이점을 근거로 상대방의 논리를 효과적으로 반박함.',
        step3Closing: '결국 삶의 행복도는 대체 불가능한 음식에서 나옵니다. 라면 없는 밤은 상상할 수 없습니다.'
    },
    {
        id: 2,
        category: 'work',
        claim: '월 200 백수 (평생 물가 연동)',
        opponentClaim: '월 600 주 6일 야근',
        score: 85,
        acquiredAt: '2026.11.26',
        step1Argument: '주 6일 야근은 건강과 인간관계를 모두 파괴하여 번 돈을 병원비로 쓰게 만듭니다.',
        step2AiSummary: '시급 환산 가치와 여가 시간을 활용한 자기계발 가능성을 논리적으로 입증함.',
        step3Closing: '돈은 시간을 사기 위한 수단일 뿐입니다. 평생의 자유 시간을 확보한 쪽이 승리자입니다.'
    }
];
