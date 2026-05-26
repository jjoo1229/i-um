# 데이터 · AI · NFC

## 현재 DB 테이블 (Flyway V1)

마이그레이션: `backend/src/main/resources/db/migration/V1__init.sql`

| 테이블 | 목적 |
| --- | --- |
| `users` | 방문자 계정 |
| `artist` | 작가 메타데이터 |
| `exhibition` | 전시 메타데이터 |
| `artwork` | 작품 메타데이터 |
| `goods` | 작품 연관 굿즈 (`artwork_id` FK) |
| `cart_item` | 사용자별 장바구니 라인 |
| `viewing_history` | NFC/작품 진입 관람 기록 |
| `ai_explanation` | AI 해설 캐시 |

> ERD 문서의 복수형 표기(`exhibitions`, `cart_items` 등)는 개념 모델 기준이며, 실제 DDL은 위 단수형 테이블명을 사용합니다. 자세한 내용은 [erd.md](./erd.md).

## 확장 예정 테이블

| 테이블 | 목적 |
| --- | --- |
| `artwork_notes` | 감상 메모 (로컬 저장 → 로그인 후 동기화) |
| `liked_goods` | 찜한 굿즈 |
| `purchase_reservations` | 픽업/배송 예약 헤더 |
| `purchase_reservation_items` | 예약 상품 라인 |

## AI 모드

| Mode | 설명 |
| --- | --- |
| `EASY` | 쉬운 해설 |
| `EXPERT` | 전문 해설 |
| `KIDS` | 어린이 해설 |
| `FOREIGN` | 외국어 해설 |

## AI Use Cases

- 작품 해설 생성 (`POST /ai/artworks/{id}/explanations`)
- 작품 Q&A (`POST /ai/artworks/{id}/chat`)
- 굿즈 추천 rationale (`POST /ai/artworks/{id}/goods-recommendations`)
- 도슨트 스크립트 → Android TTS 재생 (추후)

## Spring AI / Gemini

- API 키와 프롬프트는 **Backend만** 보관
- Android 앱에 API 키·프롬프트 템플릿을 넣지 않음

환경 변수:

```text
GEMINI_API_KEY=your-key
```

`.env.example` 및 [README](../README.md) 참고.

## NFC Tag Content

운영 URL:

```text
https://ium.app/artworks/{artworkId}
```

로컬 테스트:

```text
ium://artworks/water-lilies
```

장점:

- 기본 NFC 동작과 호환
- App Links 지원 가능
- 앱 미설치 시 웹 fallback 가능

## Redis 캐시 키 (권장)

| 키 패턴 | 값 | TTL |
| --- | --- | --- |
| `artwork:detail:{artworkId}` | 작품 상세 DTO | 10–30분 |
| `user:{userId}:recent-artworks` | 최근 본 작품 ID | 1–7일 |
| `ai:explanation:{artworkId}:{mode}` | AI 해설 텍스트 | 1–30일 |
| `goods:artwork:{artworkId}` | 작품 연관 굿즈 목록 | 10–30분 |

## 로컬 인프라

```bash
docker compose up -d
```

| 서비스 | 포트 | 계정 |
| --- | --- | --- |
| PostgreSQL | 5432 | `ium` / `ium` / DB `ium` |
| Redis | 6379 | - |

Backend JDBC/Redis 설정은 `.env.example`과 `application.yml` 기본값이 docker-compose와 일치합니다.
