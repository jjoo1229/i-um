# 구현 로드맵

## Phase 1: Portfolio MVP

| # | 작업 | 상태 |
| --- | --- | --- |
| 1 | Compose 화면 구현 | ✅ UI 완료 (mock) |
| 2 | Mock repository (`DemoIumRepository`) | ✅ |
| 3 | Spring Boot read/write API + 시드 데이터 | ✅ |
| 4 | Android ↔ Backend API 연동 | ⬜ |
| 5 | 장바구니 mutation 연동 | ⬜ (API는 구현됨) |
| 6 | NFC intent handling | ⬜ |
| 7 | NFC 진입 시 관람 기록 저장 | ⬜ (API는 구현됨) |
| 8 | Spring AI Gemini 해설·채팅 | ✅ (API 키 필요) |

## Phase 2: Product Depth

1. 계정 로그인 (OAuth/JWT)
2. 로그인 후 로컬 관람 기록 동기화
3. 찜한 굿즈 서버 저장 (`liked_goods`)
4. TTS 스크립트 생성 + Android TTS 재생
5. 관리자 작품/NFC/굿즈 등록

## Phase 3: Differentiation

1. 개인 관람 리포트
2. 이전 질문·관람 작품을 참조하는 AI 동반자
3. 친구/가족 공유 관람 세션
4. 연령·언어·미술 친숙도 기반 해설 개인화

## 우선 작업 제안

Phase 1 잔여 항목 중 아래 순서를 권장합니다.

1. **Retrofit + Repository** — Android를 Backend에 연결
2. **NFC intent** — `artwork/{artworkId}` 딥링크
3. **관람 기록** — NFC 진입 시 `POST /artworks/{id}/view`
4. **Redis 캐시** — 작품 상세·AI 해설 hot path

관련 문서:

- [android-spec.md](./android-spec.md)
- [api-spec.md](./api-spec.md)
- [erd.md](./erd.md)
