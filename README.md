# BalanceTalk

**AI 기반 실시간 밸런스 게임 토론 서비스**

SSAFY 16기 1학기 관통 프로젝트

## 1. 프로젝트 소개

BalanceTalk는 두 사용자가 하나의 밸런스 게임 주제에 대해 서로 다른 입장에서 의견을 제시하고, 실시간 토론을 진행한 후 AI의 판정을 받는 웹 서비스입니다.

단순히 두 가지 선택지 중 하나를 고르는 기존 밸런스 게임에서 벗어나, 자신의 주장을 논리적으로 표현하고 상대방의 주장에 반박하며 토론을 즐길 수 있는 서비스를 목표로 합니다.

## 2. 프로젝트 개발 목표

- AI를 활용한 새로운 형태의 밸런스 게임 제공
- WebSocket을 활용한 실시간 양방향 통신 구현
- 단계별 제한시간과 게임 상태 관리
- 게임 중 연결 종료 및 중도 퇴장 시 경기 무효 처리
- 도메인 중심의 확장 및 유지보수가 용이한 백엔드 설계

## 3. 주요 기능

| 구분 | 주요 기능 |
|---|---|
| 회원 관리 | Google 소셜 로그인, 닉네임 설정 및 변경 |
| 대기방 | 공개방 및 비공개방 생성, 입장, 퇴장 |
| 매칭 | 최대 2인 참여, 준비 상태 관리 |
| 주제 관리 | 카테고리 및 밸런스 게임 주제 관리 |
| 게임 진행 | 주제 및 역할 배정, 단계별 토론, 제한시간 관리 |
| 실시간 통신 | 대기방 상태, 게임 상태, 변론 및 채팅 동기화 |
| AI 판정 | 토론 내용을 기반으로 평가 및 결과 제공 |
| 경기 무효 처리 | 게임 중 연결 종료 또는 중도 퇴장 시 승자 없이 경기 종료 |
| 카드 | 카드 수집 및 도감 관리 |
| 재대결 | 동일한 대기방에서 새로운 게임 진행 |

## 4. 게임 진행 방식

### 4.1 대기방 입장

- 사용자는 공개방 또는 비공개방을 생성할 수 있습니다.
- 비공개방도 로비 목록에 표시되며, 목록·초대 코드·초대 링크 모두 입장 시 비밀번호가 필요합니다.
- 하나의 대기방에는 최대 2명의 사용자가 참여할 수 있습니다.
- 사용자는 동시에 하나의 대기방에만 참여할 수 있습니다.
- 두 사용자가 모두 준비하면 방장이 게임을 시작할 수 있습니다.

### 4.2 게임 진행

```text
대기방 생성 및 입장
        ↓
두 사용자 준비 완료
        ↓
방장 게임 시작
        ↓
밸런스 게임 주제 및 A/B 역할 배정
        ↓
1단계 변론 (60초)
        ↓
2단계 토론 (180초)
        ↓
3단계 변론 (60초)
        ↓
AI 판정
        ↓
게임 결과 공개
        ↓
재대결 또는 대기방 퇴장
```

- 게임 시작 시 주제와 A/B 역할을 동시에 공개합니다.
- 변론은 해당 단계가 종료된 후 동시에 공개합니다.
- 모든 참가자가 변론을 제출하면 다음 단계로 즉시 전환할 수 있습니다.
- 제한시간 내에 변론을 제출하지 않아도 게임은 진행됩니다.

### 4.3 경기 무효 처리

- 게임 도중 참가자 중 한 명이라도 연결이 끊기거나 퇴장하면 해당 경기를 무효 처리합니다.
- 게임 타이머와 단계 진행을 중단하고 승자를 지정하지 않습니다.
- 이미 확정된 경기 결과는 변경하지 않습니다.

### 4.4 재대결

- 두 사용자가 모두 재대결에 동의한 경우 방장이 새로운 게임을 시작할 수 있습니다.
- 기존 대기방을 유지하고 새로운 게임을 생성합니다.
- 밸런스 게임 주제와 A/B 역할을 다시 배정합니다.

### 4.5 운영 정책

| 항목 | 정책 |
|---|---|
| 닉네임 | 2~12자 |
| 닉네임 중복 | 허용 |
| 닉네임 변경 | 허용 |
| 방 제목 | 2~30자 |
| 최대 방 인원 | 2명 |
| 변론 최대 길이 | 500자 |
| 채팅 최대 길이 | 300자 |
| 게임 중 연결 종료 및 퇴장 | 경기 무효 처리 |
| 방장 퇴장 | 남은 참가자에게 방장 권한 이전 |
| 모든 참가자 퇴장 | 대기방 CLOSED 처리 |

## 5. 기술 스택

### Backend

| 기술 | 사용 목적 |
|---|---|
| Java | 백엔드 애플리케이션 개발 |
| Spring Boot | 웹 애플리케이션 및 REST API 구현 |
| Maven | 프로젝트 빌드 및 의존성 관리 |
| MyBatis | SQL 매핑 및 데이터베이스 접근 |
| Spring Security | 인증 및 인가 |
| Google OAuth 2.0 / OIDC | Google 소셜 로그인 |
| JWT | 사용자 인증 및 토큰 기반 접근 관리 |
| WebSocket | 실시간 양방향 통신 |
| STOMP | 실시간 메시지 송수신 |
| Spring Simple Broker | 메시지 구독 및 전달 |

### Frontend

| 기술 | 사용 목적 |
|---|---|
| Vue.js | 사용자 인터페이스 구현 |
| HTML | 웹 페이지 구조 구성 |
| CSS | 웹 페이지 스타일링 |
| JavaScript | 사용자 이벤트 및 서비스 로직 처리 |

기존 Vue 프론트엔드 프로젝트를 기반으로 백엔드 API 및 실시간 통신을 연동합니다.

### Database

| 기술 | 사용 목적 |
|---|---|
| MySQL | 사용자, 대기방, 게임, 변론 및 판정 데이터 관리 |

### AI

- 사용자 토론 내용 분석
- AI 기반 토론 평가 및 결과 제공
- JudgmentClient 인터페이스를 통한 AI 연동 구조 분리

AI 모델, 평가 기준 및 세부 판정 정책은 추후 확정할 예정입니다.

### Collaboration

- Git
- GitHub
- Notion
- Figma

## 6. 시스템 아키텍처

```mermaid
flowchart TD
    U[User] --> F[Vue.js Frontend]

    F <-->|REST API| C[Spring Boot Controller]
    F <-->|WebSocket / STOMP| W[WebSocket Controller]

    C --> S[Service]
    W --> S

    S --> M[MyBatis Mapper]
    M <--> DB[(MySQL)]

    S --> J[JudgmentClient]
    J <--> AI[AI Service]

    F <-->|OAuth 2.0 / OIDC| G[Google]
```

### 아키텍처 설계 방향

- 도메인 중심 패키지 구조를 적용합니다.
- 각 도메인 내부는 계층형 구조로 구성합니다.
- Controller, Service, Mapper의 책임을 분리합니다.
- 생성자 주입을 통해 객체 간 의존성을 관리합니다.
- REST API와 WebSocket의 역할을 분리합니다.
- AI 연동 로직을 인터페이스로 분리하여 모델 변경에 대응할 수 있도록 설계합니다.

## 7. 프로젝트 디렉토리 구조

### 전체 프로젝트 구조

```text
BalanceTalk/
├── .github/
│   └── PULL_REQUEST_TEMPLATE.md
├── backend/
├── frontend/
├── .gitignore
├── CONTRIBUTING.md
└── README.md
```

### Backend 설계 구조

```text
backend/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── ssafy/
│       │           ├── domain/
│       │           │   ├── auth/
│       │           │   ├── user/
│       │           │   ├── topic/
│       │           │   ├── room/
│       │           │   ├── game/
│       │           │   ├── argument/
│       │           │   ├── chat/
│       │           │   └── judgment/
│       │           └── global/
│       │               ├── config/
│       │               ├── security/
│       │               ├── jwt/
│       │               ├── oauth/
│       │               ├── websocket/
│       │               ├── exception/
│       │               └── response/
│       └── resources/
│           ├── mappers/
│           └── application.properties
├── pom.xml
├── mvnw
└── mvnw.cmd
```

### 도메인별 역할

| 도메인 | 역할 |
|---|---|
| auth | 소셜 로그인 및 인증 |
| user | 회원 정보 및 닉네임 관리 |
| topic | 카테고리 및 밸런스 게임 주제 관리 |
| room | 대기방 생성, 입장, 퇴장 및 준비 상태 관리 |
| game | 게임 시작, 단계 전환, 종료 및 재대결 관리 |
| argument | 사용자 변론 제출 및 조회 |
| chat | 실시간 채팅 및 메시지 관리 |
| judgment | AI 판정 및 게임 결과 관리 |
| global | 공통 설정, 보안, 예외 처리 및 응답 관리 |

### 계층별 역할

```text
Controller
    ↓
Service (Interface)
    ↓
ServiceImpl
    ↓
Mapper
    ↓
MyBatis XML
    ↓
MySQL
```

| 계층 | 역할 |
|---|---|
| Controller | 클라이언트 요청 처리 및 응답 반환 |
| Service | 비즈니스 로직 인터페이스 정의 |
| ServiceImpl | 비즈니스 로직 구현 |
| Mapper | 데이터베이스 접근 인터페이스 |
| Mapper XML | SQL 쿼리 정의 |
| DTO | 계층 간 요청 및 응답 데이터 전달 |
| Model | 도메인 데이터 표현 |

## 8. 데이터베이스 설계

| 테이블 | 설명 |
|---|---|
| users | 사용자 정보 |
| categories | 밸런스 게임 카테고리 |
| topics | 밸런스 게임 주제 |
| topic_suggestions | 사용자가 제안한 주제와 검토 상태 |
| rooms | 대기방 정보 |
| room_members | 대기방 참가자 및 준비 상태 |
| games | 게임 진행 정보 |
| game_players | 게임 참가자 및 역할 정보 |
| arguments | 단계별 사용자 변론 |
| chat_messages | 채팅 메시지 |
| judgments | AI 판정 및 게임 결과 |

### 추가 확장 검토 테이블

| 테이블 | 설명 |
|---|---|
| judgment_scores | AI 판정 항목별 점수 |
| collected_cards | 사용자 수집 카드 정보 |

## 9. 개발 환경 실행

### Repository Clone

```bash
git clone https://github.com/SSAFY-BalanceTalk/BalanceTalk.git
cd BalanceTalk
```

### Backend 실행

Windows

```bash
cd backend
mvnw.cmd spring-boot:run
```

macOS / Linux

```bash
cd backend
./mvnw spring-boot:run
```

데이터베이스 및 외부 서비스 연동에 필요한 환경변수는 별도로 설정해야 합니다.

실제 비밀번호, JWT Secret, OAuth Client Secret, AI API Key 등 민감한 정보는 GitHub에 등록하지 않습니다.

## 10. 브랜치 전략

| 브랜치 | 역할 |
|---|---|
| main | 검증된 안정적인 코드 관리 |
| develop | 개발 코드 통합 및 테스트 |
| feat/* | 새로운 기능 개발 |
| fix/* | 버그 수정 |
| refactor/* | 코드 구조 개선 |
| docs/* | 문서 작업 |
| chore/* | 환경 설정 및 기타 작업 |

```mermaid
flowchart TD
    M[main] --> D[develop]
    D --> F1[feat/user]
    D --> F2[feat/room]
    D --> F3[feat/game]
    F1 -->|Pull Request| D
    F2 -->|Pull Request| D
    F3 -->|Pull Request| D
    D -->|통합 테스트 및 Pull Request| M
```

### 협업 규칙

- develop 브랜치를 기준으로 작업 브랜치를 생성합니다.
- main 및 develop 브랜치에 직접 Push하지 않습니다.
- Pull Request를 통해 코드를 병합합니다.
- 최소 1명의 팀원 승인을 받아야 합니다.
- 충돌 해결 및 테스트를 완료한 후 병합합니다.
- 병합이 완료된 작업 브랜치는 삭제합니다.

자세한 협업 규칙은 [CONTRIBUTING.md](./CONTRIBUTING.md)를 참고해주세요.

## 11. Commit Convention

```text
타입: 작업 내용
```

| 타입 | 설명 |
|---|---|
| feat | 새로운 기능 추가 |
| fix | 버그 수정 |
| refactor | 코드 리팩토링 |
| docs | 문서 작성 및 수정 |
| style | 코드 서식 변경 |
| design | UI 및 디자인 변경 |
| test | 테스트 코드 작성 |
| chore | 기타 환경 설정 |
| build | 빌드 및 의존성 변경 |
| ci | CI/CD 설정 |
| rename | 파일 및 폴더 이름 변경 |
| remove | 파일 및 코드 삭제 |
| perf | 성능 개선 |

```text
feat: Google 소셜 로그인 구현
feat: 대기방 생성 API 구현
fix: 경기 무효 처리 오류 수정
refactor: RoomService 구조 개선
docs: README 작성
```

## 12. 프로젝트 설계 문서

- 프로젝트 설명서
- 요구사항 정의서 v1.2
- 기술 스택 정의서
- 시스템 아키텍처
- 디렉토리 구조 설계
- 기능 및 비즈니스 로직 명세서
- 게임 운영 정책
- 도메인 관계 설계
- ERD
- 클래스 및 메서드 상세 설계
- REST API 명세서
- WebSocket API 명세서
- 게임 상태 전이 설계
- Room 트랜잭션 설계
- 예외 처리 설계

## 13. 팀원 및 담당 역할

| 팀원 | 담당 기능 |
|---|---|
| 우식 | 대기방, 매칭, 게임 진행, 실시간 채팅 통신, 재대결 |
| 순일 | 회원 관리, 카드, 주제 관리, AI 판정 |
