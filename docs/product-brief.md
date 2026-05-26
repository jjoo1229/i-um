# 제품 개요

## Concept

i-um(이음)은 NFC 태깅을 중심으로 한 Android 미술관 동반 앱입니다.  
관람객이 작품 옆 NFC 태그를 스캔하면 작품 상세 화면으로 이동하고, AI 해설·질의응답·음성 도슨트·연관 굿즈를 이어서 경험합니다.

## 핵심 사용자 흐름

1. 앱 실행 → 현재 전시 홈
2. 작품 옆 NFC 태그 스캔
3. 작품 상세 화면 진입
4. AI 해설, 음성 도슨트, AI Q&A, 관련 굿즈 확인
5. 관람 기록 저장 (로컬 우선, 로그인 후 동기화 예정)
6. 굿즈 찜·장바구니 담기
7. 마이 탭에서 로그인, 장바구니, 찜, 관람 기록 확인

## 로그인 정책 (MVP)

- 전시 탐색, NFC 안내, 작품 상세, AI 해설, 굿즈 둘러보기는 **비회원 허용**
- 마이 탭, 관람 기록 동기화, 장바구니 저장, 구매 예약 등 **개인 데이터 저장** 시점에 로그인 유도

## Compose 화면 매핑

| 화면 | Route (`Screen.kt`) |
| --- | --- |
| 스플래시 | `splash` |
| 홈/전시 | `home` |
| NFC 안내 | `nfc-guide` |
| 작품 상세 | `artwork/{artworkId}` |
| 음성 도슨트 | `audio/{artworkId}` |
| AI Q&A | `chat/{artworkId}` |
| 굿즈 | `goods` |
| 찜한 굿즈 | `liked-goods` |
| 장바구니 | `cart` |
| 마이 | `my` |
| 로그인 | `login` |
| 관람 기록 | `history` |

## MVP 범위

- Android Compose UI: 홈, NFC 안내, 작품 상세, AI 채팅, 음성 도슨트, 굿즈, 장바구니, 마이
- Spring Boot API: 전시, 작품, 굿즈, 장바구니, 관람 기록, AI
- PostgreSQL: 도메인 데이터 저장
- Redis: 작품 상세·AI 해설 등 캐시 (구현 진행 중)
- Spring AI + Gemini: 해설, Q&A, 굿즈 추천 문구 생성
- Android NFC intent: artwork URL 기반 딥링크 (연동 예정)

## 현재 구현 상태

| 영역 | 상태 |
| --- | --- |
| Android UI | Compose 화면 구현, `DemoIumRepository` mock 데이터 사용 |
| Backend API | REST API 및 Flyway 시드 데이터 구현 |
| Android ↔ Backend | API 연동 예정 |
| NFC | 스펙 정의됨, 앱 연동 예정 |
