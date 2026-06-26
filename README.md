<img width="100%" alt="Image" src="https://github.com/user-attachments/assets/0a236d1c-7aa7-4529-b2db-138c7c2bec1f" />
<p align="center">
  <a href="./260626_15기_구미_5반_관통PJT_백주영_이효주_ppt.pdf" target="_blank">📄 PDF 보러가기 (클릭)</a>
</p>

# i-um

전시 관람 경험을 돕는 AI 도슨트 플랫폼입니다.  
Spring Boot API 서버와 Android 클라이언트로 구성되며, PostgreSQL·Redis는 Docker Compose로 로컬에서 실행합니다.

## 프로젝트 구조

```
i-um/
├── backend/                 # Spring Boot REST API
├── frontend/
│   └── android-app/         # Android 앱 (Jetpack Compose)
├── docker-compose.yml       # PostgreSQL, Redis
├── docs/                    # 개발·운영 문서
├── .env.example             # Backend 환경 변수 예시
└── README.md
```

`backend`와 `frontend/android-app`은 **각각 독립 Gradle 프로젝트**입니다.

## 기술 스택


| 영역       | 기술                                                               |
| -------- | ---------------------------------------------------------------- |
| Backend  | Java 21, Spring Boot 3.4, Spring AI (Gemini), JPA, Flyway, Redis |
| Frontend | Kotlin, Jetpack Compose, Navigation Compose                      |
| Infra    | PostgreSQL 16, Redis 7, Docker Compose                           |


## 사전 요구 사항

- JDK 21 (Backend)
- Android Studio / Android SDK 35 (Frontend)
- Docker Desktop (PostgreSQL, Redis)

## 빠른 시작

### 1. 인프라 실행

프로젝트 루트에서 PostgreSQL과 Redis를 실행합니다.

```bash
docker compose up -d
```


| 서비스        | 포트   | 계정                                     |
| ---------- | ---- | -------------------------------------- |
| PostgreSQL | 5432 | DB `ium` / USER `ium` / PASSWORD `ium` |
| Redis      | 6379 | -                                      |


### 2. 환경 변수 설정

`.env.example`을 참고해 Backend 실행 환경에 변수를 설정합니다.

```bash
cp .env.example backend/.env
```

Windows PowerShell 예시:

```powershell
Copy-Item .env.example backend\.env
```

Spring Boot는 `.env` 파일을 자동으로 읽지 않으므로, IDE 실행 설정이나 터미널에서 환경 변수를 주입해야 합니다.


| 변수                           | 설명                  | 기본값                                    |
| ---------------------------- | ------------------- | -------------------------------------- |
| `SPRING_DATASOURCE_URL`      | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/ium` |
| `SPRING_DATASOURCE_USERNAME` | DB 사용자              | `ium`                                  |
| `SPRING_DATASOURCE_PASSWORD` | DB 비밀번호             | `ium`                                  |
| `SPRING_REDIS_HOST`          | Redis 호스트           | `localhost`                            |
| `SPRING_REDIS_PORT`          | Redis 포트            | `6379`                                 |
| `GEMINI_API_KEY`             | Google Gemini API 키 | (필수, AI 기능 사용 시)                       |
| `SERVER_PORT`                | API 서버 포트           | `8080`                                 |
| `OPENAI_API_KEY`             | OpenAI API 키        | (선택)                                   |
| `KCISA_SERVICE_KEY`          | 문화공공데이터광장 API 키  | (국립중앙박물관 소장품 import 시 필수)             |
| `CORS_ALLOWED_ORIGINS`       | CORS 허용 Origin      | `http://localhost:3000,...`            |


### 3. Backend 실행

```bash
cd backend
./gradlew bootRun
```

Windows:

```powershell
cd backend
.\gradlew.bat bootRun
```

API 서버: `http://localhost:8080`

Swagger UI: `http://localhost:8080/swagger-ui/index.html`

JAR 빌드:

```bash
cd backend
./gradlew bootJar
```

### 4. Android 앱 실행

Android Studio에서 `frontend/android-app` 디렉터리를 열거나, CLI로 빌드합니다.

```bash
cd frontend/android-app
./gradlew :app:assembleDebug
```

Windows:

```powershell
cd frontend/android-app
.\gradlew.bat :app:assembleDebug
```

현재 Android 앱은 데모 데이터(`DemoIumRepository`)를 사용하며, Backend API 연동은 추후 진행 예정입니다.

## Backend Docker 이미지

```bash
docker build -t ium-api ./backend
docker run --rm -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/ium \
  -e SPRING_DATASOURCE_USERNAME=ium \
  -e SPRING_DATASOURCE_PASSWORD=ium \
  -e SPRING_REDIS_HOST=host.docker.internal \
  -e GEMINI_API_KEY=your-key \
  ium-api
```

## API 개요

모든 API는 `/api` prefix를 사용합니다.  
상세 스펙·인증 헤더·요청 예시는 [docs/api-spec.md](docs/api-spec.md)를 참고하세요.


| Method | Path                                                 | 설명       |
| ------ | ---------------------------------------------------- | -------- |
| GET    | `/api/exhibitions/current`                           | 현재 전시 조회 |
| GET    | `/api/exhibitions/{id}`                              | 전시 상세    |
| GET    | `/api/artworks/{id}`                                 | 작품 상세    |
| POST   | `/api/artworks/{id}/view`                            | 관람 기록    |
| GET    | `/api/goods`                                         | 굿즈 목록    |
| GET    | `/api/goods/{id}`                                    | 굿즈 상세    |
| GET    | `/api/artworks/{artworkId}/goods`                    | 작품 연관 굿즈 |
| GET    | `/api/cart`                                          | 장바구니 조회  |
| POST   | `/api/cart/items`                                    | 장바구니 담기  |
| PATCH  | `/api/cart/items/{itemId}`                           | 수량 변경    |
| DELETE | `/api/cart/items/{itemId}`                           | 장바구니 삭제  |
| GET    | `/api/users/me`                                      | 내 정보     |
| GET    | `/api/users/me/viewing-history`                      | 관람 이력    |
| POST   | `/api/ai/artworks/{artworkId}/explanations`          | AI 작품 해설 |
| POST   | `/api/ai/artworks/{artworkId}/chat`                  | AI 채팅    |
| POST   | `/api/ai/artworks/{artworkId}/goods-recommendations` | AI 굿즈 추천 |
| POST   | `/api/museum/kcisa/collections/import`               | 국립중앙박물관 소장품 import |


## 개발 팁

- DB 스키마는 Flyway 마이그레이션(`backend/src/main/resources/db/migration/`)으로 관리됩니다.
- Backend를 처음 실행할 때 PostgreSQL 컨테이너가 healthy 상태인지 확인하세요.
- AI 기능을 사용하려면 `GEMINI_API_KEY` 설정이 필요합니다.
- 국립중앙박물관 소장품을 가져오려면 `KCISA_SERVICE_KEY` 설정 후 `POST /api/museum/kcisa/collections/import?pageNo=1&numOfRows=10`을 호출하세요.

## 문서

| 문서 | 설명 |
| --- | --- |
| [docs/README.md](docs/README.md) | 문서 목록 |
| [product-brief.md](docs/product-brief.md) | 제품 개요·MVP 범위 |
| [architecture.md](docs/architecture.md) | 시스템 아키텍처 |
| [android-spec.md](docs/android-spec.md) | Android 네비·NFC |
| [api-spec.md](docs/api-spec.md) | REST API 상세 |
| [data-ai-nfc.md](docs/data-ai-nfc.md) | DB·AI·NFC·Redis |
| [roadmap.md](docs/roadmap.md) | 구현 로드맵 |
| [erd.md](docs/erd.md) | PostgreSQL ERD |
