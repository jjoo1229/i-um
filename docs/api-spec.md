# Backend API 스펙

Base URL: `http://localhost:8080`  
Base path: `/api`
Swagger UI: `http://localhost:8080/swagger-ui/index.html`

상세 실행 방법은 [README](../README.md)를 참고하세요.

## 인증 (MVP)

포트폴리오/MVP 개발용으로 `X-Demo-User-Id` 헤더를 사용합니다.

```http
X-Demo-User-Id: demo-user
```

- 기본값: `demo-user` (헤더 생략 시)
- 적용 API: `/users/me`, `/users/me/viewing-history`, `/cart/**`, `POST /artworks/{id}/view`
- 추후 OAuth/JWT로 교체 예정

## Exhibitions

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/exhibitions/current` | 홈용 현재 전시 |
| `GET` | `/exhibitions/{id}` | 전시 상세 |

## Artworks

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/artworks/{id}` | 작품 상세 |
| `GET` | `/artworks/{artworkId}/goods` | 작품 연관 굿즈 |
| `POST` | `/artworks/{id}/view` | 관람 기록 저장 |

`POST /artworks/{id}/view` 요청 예시:

```json
{
  "source": "NFC"
}
```

## AI

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/ai/artworks/{artworkId}/explanations` | AI 해설 생성/조회 |
| `POST` | `/ai/artworks/{artworkId}/chat` | 작품 Q&A |
| `POST` | `/ai/artworks/{artworkId}/goods-recommendations` | 굿즈 추천 rationale |

해설 요청 예시:

```json
{
  "mode": "EASY"
}
```

해설 모드: `EASY`, `EXPERT`, `KIDS`, `FOREIGN` (Android `ExplanationMode`와 동일)

채팅 요청 예시:

```json
{
  "question": "왜 하늘이 보이지 않나요?"
}
```

AI 기능 사용 시 `GEMINI_API_KEY` 환경 변수 필요.

## Museum Imports

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/museum/kcisa/collections/import` | 국립중앙박물관 소장품을 외부 API에서 가져와 `artwork`/`artist`에 저장 |

요청 파라미터:

| Name | Default | Description |
| --- | --- | --- |
| `pageNo` | `1` | 가져올 페이지 |
| `numOfRows` | `10` | 가져올 개수. 최대 100 |

호출 예시:

```bash
curl -X POST "http://localhost:8080/api/museum/kcisa/collections/import?pageNo=1&numOfRows=10"
```

사용 시 `KCISA_SERVICE_KEY` 환경 변수 필요.

## Goods and Cart

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/goods` | 굿즈 목록 |
| `GET` | `/goods/{id}` | 굿즈 상세 |
| `GET` | `/cart` | 장바구니 조회 |
| `POST` | `/cart/items` | 장바구니 담기 |
| `PATCH` | `/cart/items/{itemId}` | 수량 변경 |
| `DELETE` | `/cart/items/{itemId}` | 항목 삭제 |

장바구니 담기 예시:

```json
{
  "goodsId": "monet-scarf",
  "quantity": 1
}
```

## Users and History

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/users/me` | 현재 사용자 요약 |
| `GET` | `/users/me/viewing-history` | 관람 이력 |

## 에러 응답

공통 에러는 `ApiErrorHandler`에서 JSON 형태로 반환합니다.  
Validation 실패 시 HTTP 400, 리소스 없음 시 404.

## CORS

웹 클라이언트용 CORS는 `app.cors.allowed-origins`로 설정합니다.  
Android 네이티브 앱은 CORS 대상이 아닙니다.
