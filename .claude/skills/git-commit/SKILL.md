---
name: git-commit
description: Use when committing omnibus-api changes or writing a commit message — "커밋", "commit", "커밋 메시지".
---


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
| `ci` | CI/CD 파이프라인 변경 (GitHub Actions, Docker 등) |
| `style` | 코드 포맷팅, 세미콜론 등 동작 변경 없는 스타일 수정 |
| `revert` | 이전 커밋 되돌리기 |
| `chore` | 기타 (설정, 스크립트 등) |

## 스코프 (이 프로젝트 기준)

모듈 이름 또는 도메인 이름을 스코프로 사용한다.

- 도메인 (우선): `{feature}` 패키지 이름 — `door`, `room`, `postit`, `relation`, `asset`, `ad`, `place`, `doodle`, `knock`, `notification`, `auth`, `user` 등
- 모듈 (여러 도메인에 걸친 변경): `api`, `service`, `data`, `core`, `client`, `event`, `worker`, `bootstrap`, `security`
- 스키마: `db` (Flyway 마이그레이션)
- 설정: `config`, `project`, `ci`, `docker`

## 형식

```
{타입}({스코프}): {한국어 또는 영어 설명}

[선택: 본문 — 왜 변경했는지, 어떤 문제를 해결했는지]

[선택: BREAKING CHANGE: 설명]
[선택: Closes #이슈번호]
```

## 체크리스트

- [ ] 커밋 전에 `./gradlew spotlessApply` 를 돌리고, 바뀐 포맷까지 함께 스테이징 (리뷰·ship gate 뒤에 포맷이 바뀌면 리뷰부터 다시 해야 한다)
- [ ] `git diff --staged` 로 변경 내용 확인
- [ ] 타입이 변경 목적과 일치하는가
- [ ] 스코프가 실제 변경된 모듈/도메인인가
- [ ] 제목은 명령형, 50자 이하
- [ ] 여러 관심사가 섞여 있으면 분리 커밋 제안
- [ ] Breaking change 가 있으면 `!` 표기 또는 footer 에 명시

## 예시

```
feat(door): 문 검색 필터 조건 추가
fix(user): UUID 검증 실패 시 400 반환 누락 수정
refactor(service): DoorFacade 에서 중복 조회 제거
test(domain): Door 엔티티 관계 설정 단위 테스트 추가
perf(data): Door 목록 조회에 cursor 기반 페이지네이션 적용
build(project): QueryDSL Jakarta 버전 5.1.0 으로 업그레이드
ci(docker): GHCR 멀티 플랫폼 빌드 설정 추가
style(api): 컨트롤러 import 정렬 및 빈 줄 정리
revert(auth): "feat(auth): 토큰 갱신 정책 변경" 롤백

feat(auth)!: 세션 토큰 저장 방식 변경 (Redis → JWT)

BREAKING CHANGE: 기존 Redis 세션은 무효화됩니다.
클라이언트에서 재로그인이 필요합니다.
Closes #142
```

## 커밋 단위 원칙

- 하나의 커밋 = 하나의 논리적 변경
- 리뷰어가 커밋 단위로 이해할 수 있어야 함
- `WIP` 커밋은 PR 머지 전 `squash` 또는 `rebase` 로 정리
