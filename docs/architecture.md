# 아키텍처

## Runtime

```mermaid
flowchart LR
    Android["Android Compose app\nfrontend/android-app"] --> API["Spring Boot API\nbackend"]
    Android --> NFC["NFC tag URL"]
    API --> PG["PostgreSQL"]
    API --> Redis["Redis"]
    API --> AI["Gemini via Spring AI"]
    API --> TTS["Android TTS (MVP)"]
```

## 프로젝트 구조

```
i-um/
├── backend/                 # Spring Boot (독립 Gradle 프로젝트)
├── frontend/android-app/    # Android (독립 Gradle 프로젝트)
├── docker-compose.yml       # PostgreSQL, Redis
└── docs/                    # 개발·운영 문서
```

Android Studio에서는 **`frontend/android-app`** 디렉터리를 엽니다.

## Android 역할

- Compose 기반 미술관 UI 렌더링
- NFC intent 및 deep link 처리
- 로컬 UI 상태 관리
- Repository 레이어를 통한 Backend API 호출
- MVP 음성 도슨트는 Android TTS 사용 (Backend TTS는 추후)

## Backend 역할

- 도메인 데이터 및 비즈니스 규칙 소유
- 작품, 전시, 작가, 굿즈, 장바구니, 관람 기록, AI 해설 저장
- Redis 캐시 (작품 상세, AI 해설 등)
- Spring AI로 해설·Q&A·추천 문구 생성
- AI 프롬프트는 서버에서만 관리

## Backend 패키지 구조

| Package | Purpose |
| --- | --- |
| `artwork` | 작품·작가 상세 API |
| `exhibition` | 전시 목록·현재 전시 |
| `goods` | 굿즈 및 작품 연관 굿즈 API |
| `cart` | 장바구니 CRUD |
| `history` | NFC/작품 진입 기반 관람 기록 |
| `ai` | Spring AI 도슨트 use case |
| `user` | MVP용 경량 사용자 프로필 |
| `common` | 공통 에러 처리 |
| `config` | CORS, AI 설정 |

## Docker 사용 범위

| 대상 | Docker 사용 |
| --- | --- |
| PostgreSQL | `docker compose up -d` |
| Redis | `docker compose up -d` |
| Backend | `docker build -t ium-api ./backend` (선택) |
| Android 개발 | **사용 안 함** — Android Studio, 에뮬레이터/실기기는 호스트에서 실행 |

## 로컬 개발 순서

1. `docker compose up -d` — DB/Redis 기동
2. `backend/` — `./gradlew bootRun`
3. `frontend/android-app/` — Android Studio 또는 `./gradlew :app:assembleDebug`

환경 변수는 [README](../README.md) 및 [data-ai-nfc.md](./data-ai-nfc.md)를 참고합니다.
