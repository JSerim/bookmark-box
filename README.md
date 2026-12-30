# bookmark-box

북마크를 등록, 검색, 수정, 삭제하는 풀스택 학습 프로젝트입니다.
Spring Boot 백엔드와 Next.js 프론트엔드로 구성되어 있습니다.

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| 백엔드 | Spring Boot, Spring Data JPA, Bean Validation, Gradle |
| 프론트엔드 | Next.js (App Router), React, TypeScript |
| 프론트 라이브러리 | TanStack Query, Axios, Tailwind CSS, shadcn/ui |
| 패키지 매니저 | pnpm (프론트) |

## 프로젝트 구조

```
bookmark-box/
├── backend/    Spring Boot API 서버 (포트 8080), DB용 Docker Compose 설정 포함
└── frontend/   Next.js 웹 화면 (포트 3000)
```

## 실행 방법

### 1. DB 실행

```bash
cd backend
docker compose up -d
```

### 2. 백엔드 실행

IntelliJ에서 `backend` 프로젝트를 열어 실행하거나, 터미널에서 아래 명령을 사용합니다. 기본 주소는 `http://localhost:8080`입니다.

```bash
cd backend
./gradlew bootRun
```

테스트 실행:

```bash
./gradlew test
```

### 3. 프론트엔드 실행

`frontend/.env.local` 파일을 만들고 아래 내용을 넣습니다. (git에 올라가지 않는 로컬 전용 파일입니다)

```
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
```

```bash
cd frontend
pnpm install
pnpm dev
```

`http://localhost:3000`에서 확인합니다. `.env.local`을 수정한 뒤에는 `pnpm dev`를 재시작해야 반영됩니다.

## 환경 설정

| 위치 | 설정 | 설명 |
|---|---|---|
| `frontend/.env.local` | `NEXT_PUBLIC_API_BASE_URL` | 프론트가 호출할 백엔드 주소 |
| `backend/src/main/resources/application.properties` | `app.cors.allowed-origins` | CORS를 허용할 프론트 출처 (쉼표로 여러 개 지정) |

## API

| 메서드 | 경로 | 설명 | 성공 응답 |
|---|---|---|---|
| POST | `/api/bookmarks` | 북마크 등록 | 201 |
| GET | `/api/bookmarks` | 목록 조회 (검색, 페이지) | 200 |
| GET | `/api/bookmarks/{id}` | 단건 조회 | 200 |
| PUT | `/api/bookmarks/{id}` | 북마크 수정 | 200 |
| DELETE | `/api/bookmarks/{id}` | 북마크 삭제 | 204 |

### 목록 조회 파라미터

| 파라미터 | 기본값 | 설명 |
|---|---|---|
| `keyword` | 빈 문자열 | 제목 또는 URL에 포함된 검색어 (대소문자 무시) |
| `page` | 0 | 페이지 번호 (0부터 시작) |
| `size` | 10 | 페이지 크기 (1~100으로 보정) |

응답은 최신 등록순이며 `content`, `page`, `size`, `totalElements`, `totalPages`를 포함합니다.

### 에러 응답

```json
{
  "code": "VALIDATION_ERROR",
  "message": "입력값이 올바르지 않습니다.",
  "errors": [{ "field": "title", "message": "제목은 필수입니다." }]
}
```

| code | 상태 | 의미 |
|---|---|---|
| `VALIDATION_ERROR` | 400 | 입력값 검증 실패 |
| `INVALID_REQUEST_BODY` | 400 | 요청 본문을 읽을 수 없음 |
| `INVALID_PARAMETER` | 400 | 파라미터 형식 오류 (예: id가 숫자가 아님) |
| `NOT_FOUND` | 404 | 해당 id의 북마크가 없음 |