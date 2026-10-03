---
name: pr-review
description: Use when creating an omnibus-api pull request, writing its body, reviewing a PR, or checking merge readiness — "PR 만들어", "pull request", "리뷰 요청".
---

# pr-review

## 언제 사용하나
PR 생성, PR 설명 작성, 코드 리뷰 요청, PR 체크리스트 확인 시 적용한다.
"PR 만들어", "pull request", "PR 설명", "리뷰 요청" 키워드에 반응한다.

## PR 전 리뷰
PR 을 만들기 전에 `omnibus-code-reviewer` 에이전트로 `git diff main...HEAD` 를 리뷰한다. Issue 기획 때 쓴 planning.json 이 있으면 함께 넘겨 FR · 인수 기준 · ADR 대응을 확인한다. Critical 이 남아 있으면 PR 을 만들지 않는다.

## 완료 게이트 (ship gate)
PR 전 리뷰가 끝나면 `harness/templates/completion.json` 을 OS 임시 디렉터리에 복사해 채운다.
- `planning` · `contract_id`: plan gate 를 통과한 planning.json 과 그 결과의 contract_id
- `head`: `git rev-parse HEAD`
- `adr.path`: ADR 이 필요했으면 `docs/adr/<번호>-<slug>.md`, 아니면 빈 문자열
- `review`: `omnibus-code-reviewer` 가 반환한 completion 블록 그대로
- `issue_number`: 이미 게시한 Issue 번호. 아직 없으면 `0` 이다. 이때 ship gate 가 플랜의 생성 허가를 확인하고 Issue 를 먼저 만든다.
- `publish.pr`: 사용자가 **이번 요청에서** PR 생성을 말했을 때만 `true` 로 둔다. 그 밖에는 `false` 다.

`python harness/scripts/ship_gate.py <completion.json> --publish --pretty` 를 실행한다. build 를 했다는 기록은 completion 에 적지 않는다. 실제 test 실행만 증거로 인정한다.
- `incomplete` 이면 `missing` 을 해결하고 다시 돌린다.
- `complete` 이면 `.claude/state/ship-gate.json` 영수증만 남기고 끝낸다. 여기서는 아무것도 게시하지 않는다.
- Claude 가 응답을 마칠 때 **Stop 훅**이 영수증을 확인하고 `spotlessCheck → test` 를 실제로 돌린다. 통과하고 `--publish` 였다면 그때 Issue(없을 때만) → push → draft PR 순서로 게시한다. PR 제목·본문·라벨은 `omnibus-github-conventions` 와 PR 템플릿을 따르고, 같은 브랜치에 열린 PR 이 있으면 재사용한다.
- 훅이 막으면(포맷 미적용, 테스트 실패, 게시 실패) 원인을 고치거나 보고한다. 코드를 고쳤다면 커밋하고 ship gate 부터 다시 돌린다.

## PR 형식

제목·본문·이슈 연결·라벨 규칙은 **REQUIRED:** `omnibus-github-conventions` 를 따른다 (본문은 `.github/PULL_REQUEST_TEMPLATE.md`). 손으로 만들 때만 아래 명령을 쓰고, 보통은 ship gate `--publish` 가 같은 규칙으로 만든다.

```bash
gh pr create --base main --draft --title "<omnibus-github-conventions 의 PR 제목>" --body-file <PR 템플릿을 채운 임시파일>
```

## PR 리뷰 기준 (리뷰어 관점)

### 반드시 확인
- 계층 위반 없음 (Controller → Facade → UseCase → Port → Adapter, 판정은 `architecture-review`)
- `@Transactional` 범위 적절
- N+1 쿼리 없음
- 예외 처리 — `BusinessException` + `ErrorCode` 패턴
- 보안 — 본인 소유 리소스 검증

### 권장 확인
- AC 항목마다 대응 테스트 존재 (`test-quality`)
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
# 1. 최신 main 와 충돌 없음
git fetch origin && git rebase origin/main

# 2. 테스트 통과
./gradlew test

# 3. 빌드 성공
./gradlew clean build

# 4. PR 상태 확인
gh pr status
gh pr checks
```
