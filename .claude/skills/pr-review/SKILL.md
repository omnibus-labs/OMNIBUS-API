# pr-review

## 언제 사용하나
PR 생성, PR 설명 작성, 코드 리뷰 요청, PR 체크리스트 확인 시 적용한다.
"PR 만들어", "pull request", "PR 설명", "리뷰 요청" 키워드에 반응한다.

## PR 제목 형식

커밋 메시지와 동일한 Conventional Commits 형식을 따른다.

```
{타입}({스코프}): {한국어 또는 영어 설명} — 70자 이하
```

예시:
```
feat(door): 문 검색 필터 조건 추가
fix(user): 본인 소유가 아닌 리소스 접근 허용 버그 수정
refactor(service): DoorFacade N+1 쿼리 제거
```

## PR 본문 템플릿

```markdown
## 변경 요약
<!-- 이 PR이 해결하는 문제와 변경 내용을 2-4줄로 요약 -->

## 변경 유형
- [ ] feat: 새 기능
- [ ] fix: 버그 수정
- [ ] refactor: 리팩토링
- [ ] perf: 성능 개선
- [ ] test: 테스트 추가/수정
- [ ] docs: 문서 변경
- [ ] ci: CI/CD 변경

## 주요 변경 파일
<!-- 리뷰어가 집중해야 할 파일을 나열 -->
- `omnibus-api/.../DoorController.java` — 엔드포인트 추가
- `omnibus-service/.../DoorService.java` — 비즈니스 로직

## 스크린샷 / API 응답 예시
<!-- UI 변경이나 API 응답이 있으면 첨부 -->

## 테스트 방법
<!-- 로컬에서 이 PR을 검증하는 방법 -->
1. `docker compose up -d` 로 로컬 환경 실행
2. `./gradlew test` 로 테스트 실행
3. Swagger UI (`/swagger`) 에서 엔드포인트 확인

## 체크리스트
- [ ] 테스트 추가 또는 기존 테스트 통과 확인
- [ ] `@MockBean` → `@MockitoBean` 교체 확인 (Spring Boot 3.4+)
- [ ] N+1 쿼리 발생 없음 확인
- [ ] API 응답이 `ApiEntity<T>` 로 감싸져 있음
- [ ] Breaking change 가 있으면 팀에 사전 공유

## 관련 이슈
<!-- Closes #이슈번호 -->
```

## gh CLI 로 PR 생성

```bash
gh pr create \
  --title "feat(door): 문 검색 필터 조건 추가" \
  --body "$(cat <<'EOF'
## 변경 요약
Door 목록 조회 시 이름, 소유자로 필터링할 수 있는 검색 조건을 추가합니다.

## 변경 유형
- [x] feat: 새 기능

## 주요 변경 파일
- `DoorController.java` — 검색 파라미터 추가
- `DoorRepository.java` — QueryDSL 동적 조건 구현

## 테스트 방법
1. `GET /api/door?name=테스트` 요청
2. 응답에 필터링된 결과 확인

## 체크리스트
- [x] 테스트 추가 완료
- [x] N+1 쿼리 없음 확인
EOF
)" \
  --base master \
  --draft
```

## PR 리뷰 기준 (리뷰어 관점)

### 반드시 확인
- 계층 위반 없음 (Controller → Facade → Service → Repository)
- `@Transactional` 범위 적절
- N+1 쿼리 없음
- 예외 처리 — `BusinessException` + `ErrorCode` 패턴
- 보안 — 본인 소유 리소스 검증

### 권장 확인
- 테스트 커버리지 (Service 80% 이상)
- QueryDSL Projection 사용 여부
- DTO `static of()` 팩터리 존재

### 코드 리뷰 코멘트 형식
```
[질문] 이 로직이 Y인 이유가 있나요?
[제안] X 대신 Y를 사용하면 더 명확할 것 같습니다.
[필수] Z는 보안 취약점입니다. 수정 필요합니다.
[nit] 들여쓰기 정리 부탁드립니다.
```

## PR 크기 원칙

| 변경 규모 | 기준 | 권장 행동 |
|---|---|---|
| Small | 파일 5개 이하, 라인 200 이하 | 단일 PR |
| Medium | 파일 10개 이하, 라인 500 이하 | 단일 PR + 상세 설명 |
| Large | 그 이상 | 기능 단위로 분리 PR 고려 |

- 리팩토링과 기능 변경은 별도 PR로 분리
- 대규모 변경은 Draft PR → 단계적 리뷰

## 머지 전 체크리스트

```bash
# 1. 최신 master 와 충돌 없음
git fetch origin && git rebase origin/master

# 2. 테스트 통과
./gradlew test

# 3. 빌드 성공
./gradlew clean build

# 4. PR 상태 확인
gh pr status
gh pr checks
```
