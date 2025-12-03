# 빠른 참조 가이드 (Quick Reference)

## 🚀 애플리케이션 시작/종료

### 시작
```bash
./gradlew bootRun
```

### 빌드 후 실행
```bash
./gradlew clean build
./gradlew bootRun
```

### 포트 확인
```bash
netstat -ano | findstr :8081
```

### 프로세스 종료
```bash
# Windows
taskkill /PID [프로세스ID] /F

# 또는 PowerShell
powershell -Command "Stop-Process -Id [프로세스ID] -Force"
```

---

## 🔗 주요 URL

| 항목 | URL |
|------|-----|
| API Base | http://localhost:8081/api/v1/board |
| H2 Console | http://localhost:8081/h2-console |

---

## 📋 Postman 설정

### POST - 게시글 생성
```
URL: http://localhost:8081/api/v1/board
Method: POST
Headers: Content-Type: application/json
Body:
{
  "title": "제목",
  "content": "내용",
  "name": "작성자"
}
```

### GET - 전체 조회
```
URL: http://localhost:8081/api/v1/board
Method: GET
```

### GET - ID로 조회
```
URL: http://localhost:8081/api/v1/board/1
Method: GET
```

### PATCH - 수정
```
URL: http://localhost:8081/api/v1/board/1
Method: PATCH
Headers: Content-Type: application/json
Body:
{
  "title": "수정된 제목",
  "content": "수정된 내용",
  "name": "작성자"
}
```

### DELETE - 삭제
```
URL: http://localhost:8081/api/v1/board/1
Method: DELETE
```

---

## 💾 H2 Console 접속

```
URL: http://localhost:8081/h2-console

JDBC URL: jdbc:h2:~/test;AUTO_SERVER=TRUE
User: user
Password: 12345678
```

---

## 🐛 자주 발생하는 오류

### 1. Port already in use
**해결:** 프로세스 종료 후 재시작

### 2. 404 Not Found
**체크리스트:**
- [ ] 포트가 8081인가?
- [ ] URL 끝에 슬래시(/) 없는가?
- [ ] 애플리케이션이 실행 중인가?

### 3. H2 Database in use
**해결:** application.yml에 `;AUTO_SERVER=TRUE` 추가됨

### 4. YAML 문법 오류
**해결:** 들여쓰기 2칸 확인, 중복 키 확인

---

## 📂 주요 파일 위치

```
프로젝트 루트/
├── src/main/
│   ├── kotlin/com/board/cicd/
│   │   ├── CicdApplication.kt
│   │   ├── BoardEntity.kt
│   │   ├── BoardDTO.kt
│   │   ├── BoardRepository.kt
│   │   ├── BoardService.kt
│   │   └── BoardController.kt
│   └── resources/
│       └── application.yml
├── build.gradle
└── PROJECT_DOCUMENTATION.md (상세 문서)
```

---

## ⚡ 자주 사용하는 Gradle 명령어

```bash
# 빌드
./gradlew build

# 클린 빌드
./gradlew clean build

# 실행
./gradlew bootRun

# 테스트
./gradlew test

# 의존성 확인
./gradlew dependencies
```

---

## 🔍 로그 확인

애플리케이션 로그에서 확인할 내용:
```
✅ Started CicdApplicationKt in X seconds
✅ Tomcat started on port 8081
✅ H2 console available at '/h2-console'
```

---

## 📊 데이터베이스 파일 위치

```
Windows: C:\Users\[사용자명]\test.mv.db
```

데이터베이스 파일 삭제 시 모든 데이터 초기화됨
