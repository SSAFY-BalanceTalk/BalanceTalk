# BALANCE GAME · 1대1 논리 배틀

Vue 3와 Vite로 만든 프런트엔드입니다. 로그인, 대전방, 채팅, AI 판정, 카드도감은 백엔드 API와 WebSocket으로 동작합니다.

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
| `src/router/index.js` | 화면 주소: `/` 로비, `/room/:id` 배틀룸, `/me` 내 정보, `/topics/suggest` 주제 제안(로그인 필요), `/admin/topics` 주제 조회·추가·변경·삭제와 제안 검토(관리자만) |
| `src/views/` | 대전 로비, 배틀룸, 내 정보·카드도감, 주제 제안, 주제 관리 |
| `src/components/` | 상단 메뉴, 로그인·방 생성·판정·카드 모달, 토스트, 카드 아트(`ClaimArt`) |
| `src/stores/` | Pinia 스토어: `auth` 로그인, `lobby` 카테고리·주제·방, `battle` 배틀 진행, `cards` 카드도감, `ui` 모달·토스트 |
| `src/utils/claimArt.js` | 주장 문장으로 카드 그림을 정하는 로직 |
| `src/utils/cardStack.js` | 같은 카드를 묶고, 모은 장수로 등급(1장 NORMAL, 3장 RARE, 5장 LEGEND)을 정하는 로직 |
| `src/assets/main.css` | Tailwind 진입점, 공통 컴포넌트 클래스(`btn`, `field`, `badge`, `modal-*` 등), 전환 효과 |
| `src/assets/notebook.css` | 모눈 공책 디자인: 연필 테두리(`sketch`), 마스킹 테이프(`tape`), 크레용 버튼, 손글씨 제목 |
| `src/components/decor/` | 로비 낙서, 풀밭, 크레용 제목, 연필·크레용 질감 필터 |
| `tailwind.config.js` | 색상 토큰(beige·olive·forest·tide·clay), 글꼴(sans·hand·crayon·logo), 그림자, 애니메이션 |

## 디자인 규칙

- 기본 톤은 크림색 모눈 공책에 파란 연필과 크레용입니다. 나는 항상 오른쪽 `tide`(네이비), 상대는 왼쪽 `beige-100`(아이보리)입니다. 색 이름은 예전 그대로 두고 값만 바꿔서 `beige-600` 이상은 파란 계열이고 `olive`는 초록입니다.
- 상자에 연필 테두리를 두르려면 `sketch`를 붙입니다.
- 버튼은 `btn` + 크기(`btn-sm`/`btn-md`/`btn-lg`) + 종류(`btn-primary`/`btn-dark`/`btn-soft`/`btn-outline`/`btn-ghost`)로 조합합니다.
- 입력창은 `field`, 라벨은 `field-label`, 작은 표식은 `badge`, 모달은 `modal-backdrop` + `modal-panel`을 씁니다.

## 대전 로비 화면

![밸런스 게임 대전 로비](docs/screenshots/lobby.png)
