---
name: omnibus-github-conventions
description: Use when writing or checking an omnibus-api GitHub Issue title/body/label/assignee, a branch name, or a PR title/body/link — any time Issue or PR format must match the repository's conventions.
---

# Omnibus GitHub Conventions

omnibus-api 의 Issue · 브랜치 · PR **형식 규약**만 담는다. 무엇을 쓸지(내용)는 다른 SKILL 의 책임이다.
원천은 저장소 파일이며 이 문서와 다르면 **저장소 파일이 우선**한다.

| 규약 | 원천 |
|---|---|
| Issue 템플릿 | `.github/ISSUE_TEMPLATE/*.md` |
| PR 템플릿 | `.github/PULL_REQUEST_TEMPLATE.md` |
| 라벨·담당자 후보 | `gh label list`, `gh api repos/aunai-dev/OMNIBUS-API/assignees` |

- 저장소: `aunai-dev/OMNIBUS-API`, 기준 브랜치: `main`

## Issue

| 유형 | 제목 접두어 | 라벨 | 첫 섹션 |
|---|---|---|---|
| feature | `[Feature] ` | `⭐ feature ⭐` | 어떤 기능인가요? |
| bug | `[Bug] ` | `🐛 bug 🐛`, `🤔 test 🤔` | 어떤 버그인가요? → 어떤 상황에서 발생한 버그인가요? → 예상 결과 |
| fix | `[Fix] ` | `🔧 fix 🔧` | 어떤 부분을 수정하시나요? |
| refactor | `[Refactor] ` | `♻️ refactor ♻️` | 어떤 기능을 리팩터링 하시나요? |
| test | `[Test] ` | `🤔 test 🤔` | 어떤 기능을 테스트 하시나요? |
| chore | `[Chore] ` | `🛠 chore 🛠` | 어떤 작업을 하나요? |

- **제목**: `[유형] 핵심 결과 — 부연` 한 줄. 예: `[Feature] 포스트잇 일일 작성 한도 — 1문 1일 1회 무료 + 유료 추가`
- **공통 하단 섹션** (모든 템플릿): `## 주요 작업 범위` · `## 완료 기준(AC)` · `## 참고/메모`. feature·test 는 `## 작업 상세 내용` 체크박스 TODO 를 포함한다.
- 템플릿에 없는 헤딩을 추가하지 않는다. 추가 정보는 `참고/메모` 하위에 둔다.
- **담당자**: 요청에 명시된 사람만. 추정 금지. 후보에 없는 계정이면 Hold.
- **라벨**: 위 표의 기존 라벨만 사용, 새 라벨을 만들지 않는다.

## 브랜치

`{유형}/{kebab-short-name}` — 유형: `feature` · `fix` · `hotfix`(운영 긴급) · `refactor` · `docs` · `test` · `chore`.
예: `feature/postit-daily-attach-quota`, `fix/mydoor-exclude-archived-postits`

## PR

- **제목**: Conventional Commits `{타입}({스코프}): {설명}` (타입·스코프는 `git-commit` 스킬). 70자 이내.
  - 여러 도메인을 묶는 대형 기능은 `[feature] 요약 — 부연` 관례도 쓰인다.
- **본문**: `.github/PULL_REQUEST_TEMPLATE.md` 의 섹션(연관된 이슈 / 작업 내용 / 리뷰 요구사항 / 체크리스트)을 그대로 채운다. 해당 없는 체크 항목은 `N/A`.
- **이슈 연결**: `## #️⃣연관된 이슈` 에 `Closes #번호`. 이슈 AC 를 작업 내용에서 항목별로 대응시킨다.
- **라벨**: 연결 이슈와 같은 유형 라벨 (fix PR 은 `🐛 bug 🐛` + `🔧 fix 🔧` 관례).
- 엔티티 변경이 있으면 Flyway 체크 항목을 `N/A` 로 두지 않는다.

## 검증 결과 형식
이 SKILL 을 검사기로 쓸 때는 위반만 반환한다:
```
- [Issue|Branch|PR] <항목>: <현재 값> → <규약 값>
```
위반이 없으면 `규약 위반 없음`.
