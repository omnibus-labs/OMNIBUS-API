
# git-commit

## 언제 사용하나
"커밋", "commit", "커밋 메시지", "변경사항 커밋" 키워드가 나올 때 이 스킬을 적용한다.

## 커밋 타입

| 타입 | 용도 |
|---|---|
| `feat` | 새 기능 추가 |
| `fix` | 버그 수정 |
| `refactor` | 동작 변경 없는 코드 개선 |
| `test` | 테스트 추가/수정 |
| `docs` | 문서 변경 |
| `perf` | 성능 개선 |
| `build` | 빌드 시스템, 의존성 변경 |
| `chore` | 기타 (설정, 스크립트 등) |

## 스코프 (이 프로젝트 기준)

모듈 이름 또는 도메인 이름을 스코프로 사용한다.

- 모듈: `api`, `service`, `domain`, `data`, `core`, `security`, `worker`, `event`
- 도메인: `door`, `user`, `asset`, `interior`, `postit`, `doodle`, `account`, `auth`
- 설정: `config`, `project`

## 형식

```
{타입}({스코프}): {한국어 또는 영어 설명}

[선택: 본문 — 왜 변경했는지]

[선택: BREAKING CHANGE: 설명]
```

## 체크리스트

- [ ] `git diff --staged` 로 변경 내용 확인
- [ ] 타입이 변경 목적과 일치하는가
- [ ] 스코프가 실제 변경된 모듈/도메인인가
- [ ] 제목은 명령형, 50자 이하
- [ ] 여러 관심사가 섞여 있으면 분리 커밋 제안

## 예시

```
feat(door): 문 검색 필터 조건 추가
fix(user): UUID 검증 실패 시 400 반환 누락 수정
refactor(service): DoorFacade 에서 중복 조회 제거
test(domain): Door 엔티티 관계 설정 단위 테스트 추가
build(project): QueryDSL Jakarta 버전 5.1.0 으로 업그레이드
```
