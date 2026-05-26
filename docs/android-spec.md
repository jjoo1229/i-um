# Android Compose 스펙

프로젝트 경로: `frontend/android-app/`

## Stack

- Kotlin
- Jetpack Compose + Material 3
- Navigation Compose
- Coil (이미지)
- Retrofit/OkHttp — Backend 연동 시 Repository 레이어에 추가 예정

## Navigation

`Screen.kt` 기준 라우트:

| Route | Parameters | Purpose |
| --- | --- | --- |
| `splash` | none | 스플래시 |
| `home` | none | 현재 전시, 추천 작품 (하단 탭: 전시) |
| `nfc-guide` | none | NFC 스캔 안내 (하단 탭: NFC 태그) |
| `artwork/{artworkId}` | artwork id | 작품 상세 허브 |
| `audio/{artworkId}` | artwork id | 음성 도슨트 플레이어 |
| `chat/{artworkId}` | artwork id | AI Q&A |
| `goods` | none | 추천 굿즈 (하단 탭: 굿즈) |
| `goods/{goodsId}` | goods id | 굿즈 상세 |
| `cart` | none | 장바구니 |
| `my` | none | 마이 (하단 탭) |
| `login` | none | 로그인 유도 |
| `history` | none | 관람 기록 |
| `liked-goods` | none | 찜한 굿즈 |
| `artwork-note/{artworkId}` | artwork id | 감상 메모 |
| `checkout` | none | 구매 예약/결제 |

하단 탭: `전시` · `NFC 태그` · `굿즈` · `마이` (`Screen.bottomTabs`)

## NFC Handling

태그 URL 형식:

```text
https://ium.app/artworks/{artworkId}
```

로컬 테스트용 custom scheme:

```text
ium://artworks/water-lilies
```

Android 처리 (구현 예정):

- `NfcAdapter.ACTION_NDEF_DISCOVERED` 지원
- 첫 URI record에서 `artworkId` 추출
- `artwork/{artworkId}`로 네비게이션
- App Links로 동일 URL 형식 지원

## UI Rules

- 하단 탭 4개: `전시`, `NFC 태그`, `굿즈`, `마이`
- 전시·NFC·작품 상세·AI 해설·굿즈는 로그인 없이 이용 가능
- 관람 기록 동기화, 계정 찜, 장바구니 저장, 결제/예약 시 로그인 유도

## Repository 경계

- 현재: `DemoIumRepository` — mock 데이터
- 목표: `IumRepository` 인터페이스 + Retrofit 구현체
- Screen Composable은 Repository만 의존하도록 유지해 API 교체 시 UI 변경 최소화

## 디자인 토큰

컬러·타이포는 코드가 source of truth입니다.

- `frontend/android-app/app/src/main/java/com/ium/app/theme/Color.kt`
- `frontend/android-app/app/src/main/java/com/ium/app/theme/Type.kt`
- `frontend/android-app/app/src/main/java/com/ium/app/theme/Theme.kt`

## 빌드

```bash
cd frontend/android-app
./gradlew :app:assembleDebug
```

Android Studio: **`frontend/android-app`** 폴더를 Open 합니다.
