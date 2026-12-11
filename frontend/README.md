# BALANCE GAME · 1대1 논리 배틀

첨부한 단일 HTML을 Vue 3와 Vite로 실행하는 프런트엔드 프로젝트로 구성했습니다. 로그인, 대전방, 채팅, AI 판정, 카드도감은 원본에 있던 브라우저 내 시뮬레이션으로 동작합니다.

## 실행

Node.js 22 이상 기준입니다.

```sh
npm install
npm run dev
```

프로덕션 빌드는 `npm run build`, 빌드 확인은 `npm run preview`입니다.

## 파일 구조

| 경로 | 역할 |
| --- | --- |
| `src/App.vue` | 헤더, 라우터 화면, 모달 구성 |
| `src/router/index.js` | 화면 주소: `/` 로비, `/room/:id` 배틀룸, `/me` 내 정보(로그인 필요) |
| `src/views/` | 대전 로비, 배틀룸, 내 정보·카드도감 |
| `src/components/` | 상단 메뉴, 로그인·방 생성·판정·카드 모달, 토스트, 카드 아트(`ClaimArt`) |
| `src/stores/` | Pinia 스토어: `auth` 로그인, `lobby` 카테고리·주제·방, `battle` 배틀 진행, `cards` 카드도감, `ui` 모달·토스트 |
| `src/utils/claimArt.js` | 주장 문장으로 카드 그림과 등급을 정하는 로직 |
| `src/data/mockData.js` | 카테고리, 카테고리별 주제, 초기 대전방, 수집 카드 목업 데이터 |
| `src/assets/main.css` | Tailwind 진입점, 공통 컴포넌트 클래스(`btn`, `field`, `badge`, `modal-*` 등), 전환 효과 |
| `tailwind.config.js` | 색상 토큰(beige·olive·forest, A측 `tide`, B측 `clay`), 그림자, 애니메이션 |

## 디자인 규칙

- 기본 톤은 베이지·올리브·포레스트이고, A측(나)은 `tide`(차분한 블루), B측(상대)은 `clay`(테라코타)로 구분합니다.
- 버튼은 `btn` + 크기(`btn-sm`/`btn-md`/`btn-lg`) + 종류(`btn-primary`/`btn-dark`/`btn-soft`/`btn-outline`/`btn-ghost`)로 조합합니다.
- 입력창은 `field`, 라벨은 `field-label`, 작은 표식은 `badge`, 모달은 `modal-backdrop` + `modal-panel`을 씁니다.

## 대전 로비 화면

![밸런스 게임 대전 로비](docs/screenshots/lobby.png)
