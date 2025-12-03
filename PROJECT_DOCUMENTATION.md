# CICD 프로젝트 문서

## 📋 프로젝트 개요

Spring Boot + Kotlin 기반의 게시판 REST API 프로젝트

- **프로젝트명**: cicd
- **언어**: Kotlin
- **프레임워크**: Spring Boot 3.5.8
- **데이터베이스**: H2 (File-based with AUTO_SERVER mode)
- **빌드 도구**: Gradle
- **Java 버전**: 17

---

## 🛠 기술 스택

### Backend
- Spring Boot 3.5.8
- Kotlin 1.9.25
- Spring Data JPA
- H2 Database 2.3.232

### Dependencies
```gradle
- spring-boot-starter-data-jpa
- spring-boot-starter-web
- jackson-module-kotlin
- kotlin-reflect
- h2database
```

---

## 📁 프로젝트 구조

```
src/main/kotlin/com/board/cicd/
├── CicdApplication.kt        # 메인 애플리케이션
├── BoardEntity.kt            # JPA Entity
├── BoardDTO.kt               # Data Transfer Object
├── BoardRepository.kt        # JPA Repository
├── BoardService.kt           # 비즈니스 로직
└── BoardController.kt        # REST API Controller

src/main/resources/
└── application.yml           # 애플리케이션 설정
```

---

## 🚀 애플리케이션 실행

### 1. 빌드
```bash
./gradlew clean build
```

### 2. 실행
```bash
./gradlew bootRun
```

### 3. 접속 정보
- **API Base URL**: http://localhost:8081
- **H2 Console**: http://localhost:8081/h2-console

---

## ⚙️ 설정 파일 (application.yml)

```yaml
# Server port configuration
server:
  port: 8081

spring:
  # H2 Database 설정
  datasource:
    driver-class-name: org.h2.Driver
    url: 'jdbc:h2:~/test;AUTO_SERVER=TRUE'    # 파일 기반 + 다중 접속 허용
    username: user
    password: 12345678

  # H2 Console 설정
  h2:
    console:
      enabled: true
      path: /h2-console

  # JPA 설정
  jpa:
    database-platform: org.hibernate.dialect.H2Dialect
    hibernate:
      ddl-auto: create        # 애플리케이션 시작 시 테이블 생성
    properties:
      hibernate:
        dialect: org.hibernate.dialect.H2Dialect
        format_sql: true      # SQL 포맷팅
        show_sql: true        # SQL 로그 출력
```

---

## 📊 데이터베이스 스키마

### BoardEntity 테이블

| 컬럼명 | 타입 | 설명 | 제약조건 |
|--------|------|------|---------|
| id | BIGINT | 게시글 ID | PRIMARY KEY, AUTO_INCREMENT |
| title | VARCHAR(255) | 제목 | NOT NULL |
| content | VARCHAR(255) | 내용 | NOT NULL |
| name | VARCHAR(255) | 작성자 | NOT NULL |
| created_at | TIMESTAMP | 생성 시간 | NOT NULL |

---

## 🔌 API 엔드포인트

### Base URL
```
http://localhost:8081/api/v1/board
```

### 1. 게시글 생성 (POST)

**요청:**
```http
POST /api/v1/board
Content-Type: application/json

{
  "title": "게시글 제목",
  "content": "게시글 내용",
  "name": "작성자"
}
```

**응답:**
```http
HTTP/1.1 201 Created

"Board created successfully"
```

---

### 2. 전체 게시글 조회 (GET)

**요청:**
```http
GET /api/v1/board
```

**응답:**
```json
[
  {
    "id": 1,
    "title": "게시글 제목",
    "content": "게시글 내용",
    "name": "작성자",
    "createdAt": "2025-12-03T15:39:58.681399"
  }
]
```

---

### 3. 특정 게시글 조회 (GET)

**요청:**
```http
GET /api/v1/board/{id}
```

**응답 (성공):**
```json
{
  "id": 1,
  "title": "게시글 제목",
  "content": "게시글 내용",
  "name": "작성자",
  "createdAt": "2025-12-03T15:39:58.681399"
}
```

**응답 (실패):**
```http
HTTP/1.1 404 Not Found
```

---

### 4. 게시글 수정 (PATCH)

**요청:**
```http
PATCH /api/v1/board/{id}
Content-Type: application/json

{
  "title": "수정된 제목",
  "content": "수정된 내용",
  "name": "작성자"
}
```

**응답:**
```json
{
  "id": 1,
  "title": "수정된 제목",
  "content": "수정된 내용",
  "name": "작성자",
  "createdAt": "2025-12-03T15:39:58.681399"
}
```

---

### 5. 게시글 삭제 (DELETE)

**요청:**
```http
DELETE /api/v1/board/{id}
```

**응답:**
```http
HTTP/1.1 200 OK

"Board deleted successfully"
```

---

## 🗄️ H2 Console 접속

### 접속 정보

**URL**: http://localhost:8081/h2-console

**설정 값:**
```
Driver Class: org.h2.Driver
JDBC URL: jdbc:h2:~/test;AUTO_SERVER=TRUE
User Name: user
Password: 12345678
```

### 유용한 SQL 쿼리

```sql
-- 전체 조회
SELECT * FROM BOARD_ENTITY;

-- 특정 ID 조회
SELECT * FROM BOARD_ENTITY WHERE ID = 1;

-- 데이터 삽입
INSERT INTO BOARD_ENTITY (TITLE, CONTENT, NAME, CREATED_AT)
VALUES ('테스트', '내용', '홍길동', CURRENT_TIMESTAMP);

-- 데이터 수정
UPDATE BOARD_ENTITY
SET TITLE = '수정된 제목'
WHERE ID = 1;

-- 데이터 삭제
DELETE FROM BOARD_ENTITY WHERE ID = 1;
```

---

## 🐛 트러블슈팅

### 1. 포트 8080 충돌 오류

**오류:**
```
Port 8080 was already in use
```

**해결:**
- application.yml에서 포트를 8081로 변경함
- 또는 8080 포트 사용 중인 프로세스 종료

---

### 2. YAML 중복 키 오류

**오류:**
```
DuplicateKeyException: found duplicate key hibernate
```

**원인:**
- application.yml 파일의 들여쓰기 오류
- 같은 키가 여러 번 선언됨

**해결:**
- YAML 들여쓰기를 2칸으로 통일
- 중복 키 제거

---

### 3. H2 데이터베이스 잠금 오류

**오류:**
```
Database may be already in use: C:/Users/user/test.mv.db
```

**원인:**
- 파일 기반 H2 DB는 기본적으로 한 연결만 허용
- 애플리케이션과 H2 Console 동시 접속 불가

**해결:**
- JDBC URL에 `;AUTO_SERVER=TRUE` 파라미터 추가
- 여러 연결 동시 허용

---

### 4. Postman 404 오류

**오류:**
```json
{
  "status": 404,
  "error": "Not Found",
  "path": "/api/v1/board/"
}
```

**원인 1: 잘못된 포트**
- URL에 8080 포트 사용 (애플리케이션은 8081에서 실행)

**원인 2: 끝에 슬래시**
- `/api/v1/board/` (잘못됨)
- `/api/v1/board` (올바름)

**해결:**
- 포트를 8081로 변경
- URL 끝의 슬래시 제거

---

## 📝 Kotlin 문법 주의사항

### 1. 변수 선언과 할당

```kotlin
// ✅ 올바른 방법
val entity = BoardEntity(...)

// ❌ 잘못된 방법 (등호 누락)
val entity BoardEntity(...)
```

### 2. data class 문법

```kotlin
// ✅ Primary Constructor (올바름)
data class BoardDTO(
    val id: Long? = null,
    val title: String = ""
)

// ❌ Class Body + 쉼표 (잘못됨)
data class BoardDTO {
    val id: Long? = null,
    val title: String = ""
}
```

### 3. 문장 구분

```kotlin
// ✅ 줄바꿈으로 구분
this.title = boardDTO.title
this.content = boardDTO.content

// ❌ 쉼표로 구분 (오류!)
this.title = boardDTO.title,
this.content = boardDTO.content
```

### 4. val vs var

```kotlin
val x = 1  // 불변 (읽기 전용)
x = 2      // ❌ 컴파일 에러

var y = 1  // 가변 (수정 가능)
y = 2      // ✅ OK
```

**JPA Entity는 var 사용:**
- Entity 필드는 수정 가능해야 함
- `val`을 사용하면 update 불가능

---

## 🎓 코드 설명

### BoardEntity.kt

```kotlin
@Entity
data class BoardEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var title: String = "",
    var content: String = "",
    var name: String = "",
    var createdAt: LocalDateTime = LocalDateTime.now()
) {
    // Entity 업데이트 메서드
    fun update(boardDTO: BoardDTO) {
        this.title = boardDTO.title
        this.content = boardDTO.content
        this.name = boardDTO.name
    }
}
```

**주요 특징:**
- `@Entity`: JPA Entity 클래스
- `data class`: equals, hashCode, toString 자동 생성
- `var`: 필드 수정 가능 (JPA 요구사항)
- `update()`: 비즈니스 로직 캡슐화

---

### BoardDTO.kt

```kotlin
data class BoardDTO(
    val id: Long? = null,
    val title: String = "",
    val content: String = "",
    val name: String = "",
    val createdAt: LocalDateTime? = null
)
```

**용도:**
- 클라이언트와 서버 간 데이터 전송
- Entity를 직접 노출하지 않음 (보안)
- API 응답 형식 제어

---

### BoardRepository.kt

```kotlin
@Repository
interface BoardRepository : JpaRepository<BoardEntity, Long>
```

**기능:**
- Spring Data JPA가 자동으로 구현체 생성
- 기본 CRUD 메서드 제공 (save, findById, findAll, delete 등)
- 커스텀 쿼리 메서드 추가 가능

---

### BoardService.kt

```kotlin
@Service
class BoardService(
    private val boardRepository: BoardRepository
) {
    fun create(boardDTO: BoardDTO) { ... }
    fun findAll(): List<BoardEntity> { ... }
    fun findById(id: Long): BoardEntity? { ... }
    fun update(id: Long, boardDTO: BoardDTO): BoardEntity? { ... }
    fun delete(id: Long) { ... }
}
```

**역할:**
- 비즈니스 로직 처리
- Repository와 Controller 사이의 중간 계층
- 트랜잭션 관리

---

### BoardController.kt

```kotlin
@RestController
@RequestMapping("/api/v1/board")
class BoardController(
    private val boardService: BoardService
) {
    @PostMapping
    fun create(@RequestBody boardDTO: BoardDTO): ResponseEntity<String>

    @GetMapping
    fun getAll(): List<BoardDTO>

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): ResponseEntity<BoardDTO>

    @PatchMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody boardDTO: BoardDTO): ResponseEntity<BoardDTO>

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<String>
}
```

**역할:**
- HTTP 요청 처리
- JSON 직렬화/역직렬화
- HTTP 상태 코드 관리

---

## 🔐 보안 고려사항

### Entity vs DTO

**❌ Entity 직접 노출:**
```kotlin
@GetMapping
fun getAll(): List<BoardEntity> {
    return boardService.findAll()  // 위험!
}
```

**문제점:**
- 데이터베이스 구조 노출
- 민감 정보 노출 가능
- Lazy Loading으로 인한 N+1 문제
- 순환 참조 문제

**✅ DTO 사용:**
```kotlin
@GetMapping
fun getAll(): List<BoardDTO> {
    return boardService.findAll().map { it.toDTO() }  // 안전
}
```

**장점:**
- 필요한 데이터만 선택적 전달
- API 응답 형식 제어
- 보안 강화
- Entity 변경 시 API 영향 최소화

---

## 📈 향후 개선 사항

### 1. 예외 처리
```kotlin
@ControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(EntityNotFoundException::class)
    fun handleNotFound(e: Exception): ResponseEntity<ErrorResponse> {
        // 전역 예외 처리
    }
}
```

### 2. 페이징
```kotlin
@GetMapping
fun getAll(pageable: Pageable): Page<BoardDTO> {
    return boardService.findAll(pageable)
}
```

### 3. 검색 기능
```kotlin
@GetMapping("/search")
fun search(@RequestParam keyword: String): List<BoardDTO> {
    return boardService.searchByKeyword(keyword)
}
```

### 4. Validation
```kotlin
data class BoardDTO(
    @field:NotBlank(message = "제목은 필수입니다")
    @field:Size(max = 100, message = "제목은 100자 이하여야 합니다")
    val title: String = "",

    @field:NotBlank(message = "내용은 필수입니다")
    val content: String = ""
)
```

### 5. 인증/권한
```kotlin
@Configuration
@EnableWebSecurity
class SecurityConfig {
    // Spring Security 설정
}
```

---

## 📚 참고 자료

### 공식 문서
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/)
- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [H2 Database](https://www.h2database.com/html/main.html)

### Kotlin + Spring Boot
- [Spring Boot with Kotlin](https://spring.io/guides/tutorials/spring-boot-kotlin/)
- [Kotlin for Spring Developers](https://www.baeldung.com/kotlin/spring-boot-kotlin)

---

## 👥 작성자 및 날짜

- **작성일**: 2025-12-03
- **프로젝트**: CICD Board API
- **프레임워크**: Spring Boot 3.5.8
- **언어**: Kotlin 1.9.25

---

## 📄 라이센스

이 프로젝트는 학습 목적으로 작성되었습니다.
