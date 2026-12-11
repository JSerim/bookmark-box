# Bookmark Box Backend

링크를 저장하고 조회하는 북마크 서비스의 백엔드 API 서버입니다.

## 기술 스택

- Java 25, Spring Boot 4.2.0, Gradle
- Spring Data JPA, Flyway (DB 마이그레이션)
- MySQL 8.4 (Docker로 실행)
- springdoc-openapi (Swagger UI)

## 사전 준비

- JDK 25
- Docker Desktop (실행 중이어야 합니다)
- IntelliJ IDEA

## 실행 방법

### 1. 환경 변수 파일 만들기

`.env`는 비밀번호가 들어가서 Git에 올라가지 않습니다. 양식을 복사해서 만드세요.

```bash
cp .env.example .env
```

복사한 `.env`의 `change-me` 값을 원하는 비밀번호로 바꿉니다.

### 2. MySQL 실행

```bash
docker compose up -d
docker compose ps
```

`bookmarkbox-mysql`의 상태가 `Up`이면 정상입니다.
내 컴퓨터의 **3307번 포트**가 컨테이너의 3306번 포트에 연결됩니다.

### 3. 서버 실행

IntelliJ에서 `BackendApplication`을 실행합니다.
서버가 시작되면 Flyway가 `bookmark` 테이블을 자동으로 만듭니다.

### 4. 동작 확인

Swagger UI: http://localhost:8080/swagger-ui/index.html

## 환경 변수

| 이름 | 설명 |
|---|---|
| `MYSQL_ROOT_PASSWORD` | MySQL 관리자 비밀번호 |
| `MYSQL_DATABASE` | 사용할 DB 이름 |
| `MYSQL_USER` | 애플리케이션이 접속할 계정 |
| `MYSQL_PASSWORD` | 위 계정의 비밀번호 |

## 테스트

```bash
./gradlew test
```
- `BookmarkControllerTest`: 컨트롤러 계층만 검사합니다. DB 없이 실행됩니다.
- `BackendApplicationTests`: 애플리케이션 전체를 띄우므로 MySQL이 실행 중이어야 합니다. (`docker compose up -d`)
- 특정 테스트만 실행: `./gradlew test --tests "*BookmarkControllerTest"`

## API

| 메서드 | 주소 | 설명 |
|---|---|---|
| POST | `/api/bookmarks` | 북마크 등록 |
| GET | `/api/bookmarks` | 북마크 목록 조회 |
| GET | `/api/bookmarks/{id}` | 북마크 1개 조회 (없으면 404) |
| DELETE | `/api/bookmarks/{id}` | 북마크 삭제 (성공 204, 없으면 404) |

### 에러 응답 형식

```json
{
  "code": "VALIDATION_ERROR",
  "message": "입력값이 올바르지 않습니다.",
  "errors": [
    { "field": "title", "message": "제목은 필수입니다." }
  ]
}
```
| code | HTTP 상태 | 의미 |
|---|---|---|
| `VALIDATION_ERROR` | 400 | 입력값 검증 실패 (`errors`에 필드별 사유) |
| `INVALID_REQUEST_BODY` | 400 | JSON 형식 오류 |
| `NOT_FOUND` | 404 | 요청한 리소스가 없음 |
| `INVALID_PARAMETER` | 400 | 주소 값의 형식이 올바르지 않음 (`errors`에 해당 파라미터 이름) |

## 참고

- 3307번 포트를 이미 쓰고 있다면 `docker-compose.yml`의 `ports` 앞 숫자와
  `application.properties`의 DB 주소 포트를 함께 바꿔야 합니다.
- MySQL 컨테이너를 끄려면 `docker compose down`을 실행합니다. 데이터는 유지됩니다.