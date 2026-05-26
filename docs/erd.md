# ERD

PostgreSQL 데이터 모델입니다.  
현재 Flyway `V1__init.sql`에 핵심 테이블이 구현되어 있고, 감상 메모·찜·구매 예약 테이블은 확장 예정입니다.

## 이미지

![I-um ERD](./erd.svg)

## Mermaid ERD

```mermaid
erDiagram
    users ||--o{ viewing_history : records
    users ||--o{ cart_item : owns
    users ||--o{ artwork_notes : writes
    users ||--o{ liked_goods : saves
    users ||--o{ purchase_reservations : reserves

    artist ||--o{ artwork : creates
    exhibition ||--o{ artwork : displays
    artwork ||--o{ goods : recommends
    artwork ||--o{ viewing_history : viewed_as
    artwork ||--o{ ai_explanation : explained_by
    artwork ||--o{ artwork_notes : noted_on

    goods ||--o{ cart_item : added_as
    goods ||--o{ liked_goods : liked_as
    goods ||--o{ purchase_reservation_items : reserved_as

    purchase_reservations ||--o{ purchase_reservation_items : contains

    users {
        varchar id PK
        varchar display_name
        varchar email
    }

    artist {
        varchar id PK
        varchar name
        varchar birth_death
    }

    exhibition {
        varchar id PK
        varchar title
        varchar venue
        date starts_on
        date ends_on
        boolean current
    }

    artwork {
        varchar id PK
        varchar title
        varchar year_label
        varchar material
        text image_url
        text summary
        varchar artist_id FK
        varchar exhibition_id FK
    }

    goods {
        varchar id PK
        varchar name
        integer price
        text image_url
        text recommendation_reason
        varchar artwork_id FK
    }

    viewing_history {
        bigint id PK
        varchar user_account_id FK
        varchar artwork_id FK
        timestamptz viewed_at
        varchar source
    }

    ai_explanation {
        bigint id PK
        varchar artwork_id FK
        varchar mode
        text content
        timestamptz generated_at
    }

    cart_item {
        bigint id PK
        varchar user_account_id FK
        varchar goods_id FK
        integer quantity
    }

    artwork_notes {
        bigint id PK
        varchar user_id FK
        varchar artwork_id FK
        text content
        timestamptz created_at
        timestamptz updated_at
        boolean synced
    }

    liked_goods {
        bigint id PK
        varchar user_id FK
        varchar goods_id FK
        timestamptz created_at
    }

    purchase_reservations {
        bigint id PK
        varchar user_id FK
        varchar fulfillment_type
        varchar status
        integer subtotal_amount
        integer delivery_fee
        integer total_amount
        varchar pickup_place
        varchar recipient_name
        varchar recipient_phone
        varchar delivery_address
        varchar payment_method
        timestamptz created_at
    }

    purchase_reservation_items {
        bigint id PK
        bigint reservation_id FK
        varchar goods_id FK
        integer unit_price
        integer quantity
    }
```

## 테이블 설명

| 테이블 | 상태 | 목적 |
| --- | --- | --- |
| `users` | 구현됨 | 데모 사용자. MVP는 `X-Demo-User-Id` 헤더 사용 |
| `artist` | 구현됨 | 작가 메타데이터 |
| `exhibition` | 구현됨 | 현재/과거 전시 |
| `artwork` | 구현됨 | 작품 상세, NFC 진입 대상 |
| `goods` | 구현됨 | 작품 연관 굿즈 (`artwork_id`) |
| `cart_item` | 구현됨 | 사용자별 장바구니. `(user_account_id, goods_id)` unique |
| `viewing_history` | 구현됨 | NFC/작품 진입 관람 기록 |
| `ai_explanation` | 구현됨 | 작품·모드별 AI 해설 캐시 |
| `artwork_notes` | 확장 예정 | 감상 메모 |
| `liked_goods` | 확장 예정 | 찜한 굿즈 |
| `purchase_reservations` | 확장 예정 | 픽업/배송 예약 헤더 |
| `purchase_reservation_items` | 확장 예정 | 예약 상품 라인 |

## 추천 제약 조건

| 대상 | 추천 사항 |
| --- | --- |
| `cart_item` | `(user_account_id, goods_id)` unique — ✅ V1에 적용됨 |
| `viewing_history` | `(user_account_id, viewed_at DESC)` 인덱스 |
| `ai_explanation` | `(artwork_id, mode, generated_at DESC)` 인덱스 |
| `liked_goods` | `(user_id, goods_id)` unique |
| `artwork_notes` | `(user_id, artwork_id)` unique (작품당 1 메모) |
| `purchase_reservation_items` | `unit_price`는 예약 시점 가격 스냅샷 |

## Redis 캐시

캐시 키 패턴은 [data-ai-nfc.md](./data-ai-nfc.md)를 참고합니다.

## 마이그레이션

스키마 변경은 `backend/src/main/resources/db/migration/`에 Flyway SQL로 추가합니다.
