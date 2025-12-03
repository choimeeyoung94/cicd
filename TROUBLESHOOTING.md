# 트러블슈팅 가이드

이 문서는 프로젝트 개발 중 발생한 모든 오류와 해결 방법을 기록합니다.

---

## 📋 목차

1. [YAML 설정 오류](#1-yaml-설정-오류)
2. [포트 충돌 오류](#2-포트-충돌-오류)
3. [Kotlin 문법 오류](#3-kotlin-문법-오류)
4. [H2 데이터베이스 오류](#4-h2-데이터베이스-오류)
5. [Postman 404 오류](#5-postman-404-오류)
6. [Docker 빌드 오류](#6-docker-빌드-오류)

---

## 1. YAML 설정 오류

### 🔴 오류: Duplicate Key Exception

**에러 메시지:**
```
org.yaml.snakeyaml.constructor.DuplicateKeyException:
found duplicate key hibernate
```

**원인:**
application.yml에서 `hibernate` 키가 중복 선언됨

**잘못된 코드:**
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: create
    properties:
      hibernate:  # ← 중복!
        dialect: org.hibernate.dialect.H2Dialect
```

**해결 방법:**
- YAML 들여쓰기를 올바르게 수정
- 2칸 들여쓰기 규칙 준수

**올바른 코드:**
```yaml
spring:
  jpa:
    database-platform: org.hibernate.dialect.H2Dialect
    hibernate:
      ddl-auto: create
    properties:
      hibernate:
        dialect: org.hibernate.dialect.H2Dialect
        format_sql: true
        show_sql: true
```

---

## 2. 포트 충돌 오류

### 🔴 오류: Port already in use

**에러 메시지:**
```
Web server failed to start. Port 8080 was already in use.
```

**원인:**
- 이미 다른 프로세스가 8080 포트 사용 중

**해결 방법 1: 포트 변경**
```yaml
# application.yml
server:
  port: 8081
```

**해결 방법 2: 기존 프로세스 종료**
```bash
# 1. 포트 사용 프로세스 확인
netstat -ano | findstr :8080

# 2. 프로세스 종료
taskkill /PID [프로세스ID] /F
```

**적용 결과:**
- 애플리케이션이 8081 포트에서 실행됨

---

## 3. Kotlin 문법 오류

### 3-1. 🔴 파일 확장자 오류

**문제:**
- Kotlin 코드를 `.java` 파일에 작성

**에러:**
- `var`, `val` 키워드 인식 불가
- Kotlin 문법 오류

**해결:**
```
BoardEntity.java  → BoardEntity.kt
BoardDTO.java     → BoardDTO.kt
BoardRepository.java → BoardRepository.kt
BoardService.java → BoardService.kt
BoardController.java → BoardController.kt
```

---

### 3-2. 🔴 data class 문법 오류

**잘못된 코드:**
```kotlin
data class BoardDTO {        // ← 중괄호
    val id: Long? = null,      // ← 쉼표
    val title: String = "",    // ← 쉼표
    val name: String = ""
}
```

**문제:**
- Class Body 문법(중괄호)과 Constructor 문법(쉼표)을 혼용

**올바른 코드:**
```kotlin
data class BoardDTO(         // ← 소괄호
    val id: Long? = null,      // ← 쉼표
    val title: String = "",    // ← 쉼표
    val name: String = ""
)
```

**핵심:**
- `data class`는 Primary Constructor 방식 사용
- 소괄호 `()` 사용
- 파라미터는 쉼표로 구분

---

### 3-3. 🔴 변수 할당 오류

**잘못된 코드:**
```kotlin
val boardEntity BoardEntity(...)
               ↑ 등호 없음!
```

**에러:**
```
Expecting '='
```

**올바른 코드:**
```kotlin
val boardEntity = BoardEntity(...)
               ↑ 등호 필수!
```

**규칙:**
```kotlin
val 변수명: 타입 = 값
         ↑     ↑
       콜론   등호
```

---

### 3-4. 🔴 문장 구분 오류

**잘못된 코드:**
```kotlin
fun update(boardDTO: BoardDTO) {
    this.title = boardDTO.title,    // ← 쉼표!
    this.content = boardDTO.content
}
```

**에러:**
```
Unexpected token ','
```

**올바른 코드:**
```kotlin
fun update(boardDTO: BoardDTO) {
    this.title = boardDTO.title     // ← 쉼표 제거
    this.content = boardDTO.content
}
```

**규칙:**
- Kotlin에서 문장은 **줄바꿈** 또는 **세미콜론**으로 구분
- **쉼표는 사용하지 않음**

---

### 3-5. 🔴 val vs var 오류

**문제:**
```kotlin
data class BoardEntity(
    val name: String = "",  // ← val (불변)
)

// Service에서
entity.name = dto.name  // ❌ 오류! val은 재할당 불가
```

**해결:**
```kotlin
data class BoardEntity(
    var name: String = "",  // ← var (가변)
)

// Service에서
entity.name = dto.name  // ✅ OK!
```

**규칙:**
- **JPA Entity는 `var` 사용**
- `val`은 읽기 전용 (재할당 불가)
- `var`는 수정 가능

---

### 3-6. 🔴 함수 반환 타입 불일치

**잘못된 코드:**
```kotlin
fun getById(): ResponseEntity<BoardEntity> {  // ← Entity 반환 선언
    val dto = BoardDTO(...)
    return dto  // ❌ DTO 반환!
}
```

**올바른 코드:**
```kotlin
fun getById(): ResponseEntity<BoardDTO> {  // ← DTO 반환 선언
    val dto = BoardDTO(...)
    return ResponseEntity.ok(dto)  // ✅ ResponseEntity로 감싸기
}
```

---

## 4. H2 데이터베이스 오류

### 4-1. 🔴 데이터베이스 파일 잠금 오류

**에러 메시지:**
```
org.h2.jdbc.JdbcSQLNonTransientConnectionException:
Database may be already in use: "C:/Users/user/test.mv.db"
```

**원인:**
- 파일 기반 H2 DB는 기본적으로 **단일 연결만** 허용
- 애플리케이션과 H2 Console이 동시 접속 시도

**해결 방법 1: AUTO_SERVER 모드 (권장)**
```yaml
# application.yml
datasource:
  url: 'jdbc:h2:~/test;AUTO_SERVER=TRUE'
         ↑ 여러 연결 허용
```

**해결 방법 2: 인메모리 모드로 변경**
```yaml
datasource:
  url: 'jdbc:h2:mem:test'
```

**해결 방법 3: 기존 연결 종료**
```bash
# 모든 Java 프로세스 종료
taskkill /IM java.exe /F
```

---

### 4-2. 🔴 H2 Console 연결 오류

**문제:**
```
User: user
Password: 12345678
JDBC URL: jdbc:h2:~/test  ← 잘못된 URL
```

**연결 실패 원인:**
- application.yml과 다른 URL 사용

**해결:**
```
JDBC URL: jdbc:h2:~/test;AUTO_SERVER=TRUE
         ↑ application.yml과 동일한 URL 사용
```

---

## 5. Postman 404 오류

### 5-1. 🔴 잘못된 포트 번호

**문제:**
```
URL: http://localhost:8080/api/v1/board
                      ↑ 8080 (틀림!)
```

**에러:**
```json
{
  "status": 404,
  "error": "Not Found"
}
```

**원인:**
- 애플리케이션은 8081 포트에서 실행 중
- 요청은 8080 포트로 전송

**해결:**
```
URL: http://localhost:8081/api/v1/board
                      ↑ 8081 (올바름)
```

---

### 5-2. 🔴 URL 끝의 슬래시

**문제:**
```
POST http://localhost:8081/api/v1/board/
                                      ↑ 슬래시!
```

**에러:**
```json
{
  "status": 404,
  "error": "Not Found",
  "path": "/api/v1/board/"
}
```

**원인:**
- Spring Boot는 `/board`와 `/board/`를 다르게 인식
- Controller는 `/board`에만 매핑됨

**해결:**
```
POST http://localhost:8081/api/v1/board
                                     ↑ 슬래시 제거
```

**예외:**
- 특정 리소스는 슬래시 필요: `/board/1` ✅

---

### 5-3. 🔴 Content-Type 헤더 누락

**문제:**
```
POST /api/v1/board
(Headers 없음)

Body:
{
  "title": "test"
}
```

**에러:**
```
400 Bad Request
```

**해결:**
```
Headers:
Content-Type: application/json

Body:
{
  "title": "test"
}
```

---

## 🎯 체크리스트

### 애플리케이션 시작 전

- [ ] 8081 포트가 사용 가능한가?
- [ ] application.yml 문법이 올바른가?
- [ ] Java 17이 설치되어 있는가?

### API 테스트 전 (Postman)

- [ ] URL이 `http://localhost:8081`인가?
- [ ] URL 끝에 슬래시가 없는가?
- [ ] POST/PATCH 요청 시 `Content-Type: application/json` 헤더가 있는가?
- [ ] Body가 `raw` + `JSON` 형식인가?

### H2 Console 접속 전

- [ ] JDBC URL이 `jdbc:h2:~/test;AUTO_SERVER=TRUE`인가?
- [ ] Username이 `user`인가?
- [ ] Password가 `12345678`인가?
- [ ] 애플리케이션이 실행 중인가?

---

## 6. Docker 빌드 오류

### 6-1. 🔴 OpenJDK 베이스 이미지를 찾을 수 없음

**에러 메시지:**
```
ERROR: failed to build: failed to solve: openjdk:17-jdk-slim:
failed to resolve source metadata for docker.io/library/openjdk:17-jdk-slim:
docker.io/library/openjdk:17-jdk-slim: not found
```

**발생 시점:**
```bash
PS C:\dev\cicd\cicd> docker build -t nginx-app .
```

**원인:**
- Oracle은 2021년부터 공식 OpenJDK Docker 이미지 제공을 중단
- `openjdk:17-jdk-slim` 이미지가 더 이상 Docker Hub에 존재하지 않음
- 해당 이미지는 deprecated 상태

**기존 Dockerfile (문제):**
```dockerfile
# 1. 베이스 이미지 선택 (Java 17 사용)
FROM openjdk:17-jdk-slim  # ← 더 이상 사용 불가!

# 2. 웹 JAR 파일 복사
COPY build/libs/*.jar app.jar

# 3. 컨테이너 실행 명령
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

**해결 방법: Eclipse Temurin 사용**

Eclipse Temurin은 OpenJDK의 공식 후속 배포판으로, Adoptium Working Group에서 관리합니다.

**수정된 Dockerfile (해결):**
```dockerfile
# 1. 베이스 이미지 선택 (Java 17 사용)
FROM eclipse-temurin:17-jdk-alpine  # ← Eclipse Temurin 사용

# 2. 웹 JAR 파일 복사
COPY build/libs/*.jar app.jar

# 3. 컨테이너 실행 명령
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

**이미지 선택 이유:**
- `eclipse-temurin:17-jdk-alpine`
  - ✅ 공식적으로 지원되는 OpenJDK 배포판
  - ✅ Alpine Linux 기반으로 이미지 크기가 작음 (~180MB)
  - ✅ 보안 업데이트 정기적으로 제공
  - ✅ 장기 지원 (LTS)

**다른 대안 이미지:**
```dockerfile
# 1. Eclipse Temurin (권장)
FROM eclipse-temurin:17-jdk-alpine

# 2. Amazon Corretto
FROM amazoncorretto:17-alpine

# 3. Microsoft OpenJDK
FROM mcr.microsoft.com/openjdk/jdk:17-ubuntu

# 4. Eclipse Temurin (Ubuntu 기반)
FROM eclipse-temurin:17-jdk-jammy
```

**빌드 테스트:**
```bash
# 1. Docker 이미지 빌드
docker build -t nginx-app .

# 2. 빌드 성공 확인
# [+] Building 완료 메시지 확인

# 3. 이미지 확인
docker images | findstr nginx-app
```

**결과:**
- ✅ Docker 빌드 성공
- ✅ 이미지 크기 최적화 (Alpine 사용)
- ✅ 향후 보안 업데이트 보장

**참고 자료:**
- Eclipse Temurin 공식 사이트: https://adoptium.net/
- Docker Hub: https://hub.docker.com/_/eclipse-temurin
- Migration Guide: https://blog.adoptium.net/2021/08/adoptium-celebrates-first-release/

---

## 📞 추가 지원

더 많은 정보는 다음 문서를 참조하세요:
- [PROJECT_DOCUMENTATION.md](./PROJECT_DOCUMENTATION.md) - 전체 프로젝트 문서
- [QUICK_REFERENCE.md](./QUICK_REFERENCE.md) - 빠른 참조 가이드
