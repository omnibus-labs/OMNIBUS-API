---
name: omnibus-issue-intake
description: Use when a new omnibus-api feature, bug, or change request first arrives and must become a GitHub Issue — "이슈 만들어줘", "이슈 초안 잡아줘", "요구사항 정리해줘", "스펙 써줘". Not for implementing an already-confirmed Issue, writing PRs, or plain GitHub lookups.
---

# omnibus-issue-intake — Issue 계약 조립

새 요청을 Spec Kit 의 **Specify → Clarify** 로 정리해 `planning.json` 을 만들고, 하네스 판정기로 검증된 Issue 계약을 낸다. 코드 작성 전의 첫 관문이다.
이 스킬은 **절차와 요구사항 확정**만 맡는다. 조사·도메인 지식·ADR 판단·형식은 협력 스킬이 맡고, plan gate 는 pass/hold 만 판정한다.

## 계약
- **입력**: 요청 원문, 등록 허용 여부, 담당자(있으면)
- **출력**: `planning.json` 과 판정 결과 (`status`, `contract_id`, `requested_action`, `remote_write_authorized`, `issue.body` 또는 `missing`)
- **하지 않음**: 코드 구현, 설계(HOW), branch·commit·PR 생성, ADR 파일 생성

## 0. 위험도 분기 — 먼저 정한다
- **Lightweight**: 유형이 `bug` · `fix` · `chore` 이고, 영향 범위(`spec.scope` 의 실행 단위 + 도메인)가 3개 이하이며, `domain-rdb`(스키마) 변경이 없을 때. `harness/templates/planning.lightweight.json` 을 쓴다. 절차는 1 → 2 → 3 → 6 → 7 이고 interview · clarify · ADR 은 생략한다. `success_criteria` 는 선택이다.
- **Harnessed**: 그 밖의 모든 요청. `harness/templates/planning.json` 을 쓰고 아래 절차 전체를 따른다.
- 조건을 벗어난 Lightweight 는 plan gate 가 hold 한다. 그때는 Harnessed 로 다시 기획한다. 애매하면 Harnessed 로 한다.

## 절차 (.md → skill → skill)
고른 템플릿을 OS 임시 디렉터리에 복사해 채운다. 저장소 안에는 쓰지 않는다. 스킬을 부를 때마다 `chain` 에 `{step, from, skill, purpose}` 를 추가한다. 첫 단계는 `CLAUDE.md → omnibus-issue-intake` 이고, 이후의 `from` 은 앞에서 이미 부른 스킬이어야 한다.

1. **request**: "만들어줘 / 등록해줘" → `create`, "초안 / 검토 / 정리" → `draft`. 둘이 섞이면 `draft` 로 두고 등록 여부를 묻는다. `publish_authorized` 는 사용자가 이번 요청에서 등록을 명시했을 때만 `true`. 담당자가 없으면 "이 이슈의 담당자는 누구인가요?" 를 묻고, 답을 기다리는 동안 조사는 계속한다.
2. **research** → `omnibus-research` (키워드 변환은 그 스킬이 `omnibus-domain-context` 를 부른다). 확인 가능한 사실은 사용자에게 묻지 않는다.
   - `research.decisions` 가 남았거나 맥락·대안·트레이드오프가 출처로 확인되지 않으면 **interview** → `omnibus-decision-interview`. 모두 출처로 확인되면 `interview.status: "skipped"` 와 근거를 쓴다.
3. **spec** — WHAT / WHY 만 쓴다.
   - 행위자·용어·엣지 케이스는 `omnibus-domain-context` 를 따른다. 실패 결과가 기존 에러와 겹치면 `exception-handling`, 기존 API 동작이 바뀌면 `api-design` 을 부른다.
   - 스토리는 P1/P2/P3 로 나누고 각 스토리는 독립 검증 가능해야 한다 (P1 만으로 MVP). 인수 기준은 Given/When/Then.
   - `FR-NNN` 은 테스트 가능하게, `SC-NNN` 은 사용자 관점에서 측정 가능하게 쓴다. 구현 방법(클래스·테이블)은 쓰지 않는다.
   - 애매하면 합리적 기본값을 `assumptions` 에 쓴다. 꼭 물어야 할 것만 `needs_clarification` 에 넣는다 (최대 3개, 범위 > 보안·개인정보 > UX 순).
4. **clarify** — 최대 5문항, 한 번에 하나씩 묻는다.
   - 기능 범위 · 도메인·데이터 · UX 흐름 · 비기능(소유 검증·차단·개인정보) · 외부 연동 · 엣지 케이스 · 작업 범위 · 용어 · 완료 신호마다 Clear / Partial / Missing 을 판정한다.
   - 질문은 영향 × 불확실성 순으로 고르고 객관식(2~5개) 또는 5단어 이내 단답으로 묻는다. `**Recommended:** X — 이유` 를 먼저 보이고, 답이 "yes" 면 채택한다.
   - 답을 받을 때마다 `questions` 에 기록하고 해당 spec 항목을 고친다. 해소된 `needs_clarification` 과 `decisions` 는 `resolved` 로 바꾼다.
   - 물을 것이 없으면 `status: "skipped"` 와 근거를 `reason` 에 쓴다.
   - **점검 범위 (`coverage`)** — 아래 8개를 모두 `clear`(이미 충분) · `resolved`(이번에 해소) · `na`(해당 없음, note 필수) · `gap`(빈틈, note 필수) 으로 판정한다. `gap` 은 spec 을 고치거나 질문으로 풀기 전까지 판정기가 hold 한다.
     - `smaller-verification`: 기존 API·설정·데이터 확인처럼 더 작은 검증으로 끝날 일을 구현으로 키우지 않았는가
     - `failure-flows`: 오류·취소·재시도·중복·동시성 흐름이 있는가 (중복 요청, 일일 한도, 동시 소비)
     - `security-privacy`: 인증·권한·개인정보·보존·삭제 정책이 있는가 (본인 소유, 차단, 탈퇴, NICE 실명·연락처)
     - `client-contract`: 앱과 서버가 같은 상태 값과 오류 계약(`ApiEntity`, 에러 코드)을 가정하는가
     - `external-failure`: NICE · Kakao · FCM · AdMob · MinIO 의 장애·timeout·rate limit·부분 실패를 다루는가
     - `success-criteria`: `SC-NNN` 이 주관적이지 않고 실패를 판단할 수 있는가
     - `operations`: 롤백(Flyway), 운영 관측, 장애 복구(worker 재처리)가 있는가
     - `conflicts`: 기존 코드, `docs/adr/`, 정본 문서와 충돌하지 않는가
   - 질문은 **답이 없으면 구현을 시작할 수 없는 것**만 한다. 단순 선호, 변수명, 내부 구조 선택은 묻지 않고 기본값을 `assumptions` 에 쓴다.
5. **adr** → `omnibus-adr-decision`.
6. **issue** → `omnibus-github-conventions` 에서 제목·라벨·담당자를 정한다. 본문은 판정기가 템플릿 섹션 순서대로 만든다.
7. **판정**: `python harness/scripts/plan_gate.py <임시 planning.json> --pretty`
   - 종료 코드 `2` (invalid): 형태를 고치고 다시 돌린다.
   - 종료 코드 `1` (hold): `missing` 과 재개 조건만 보고하고 등록을 제안하지 않는다.
   - 종료 코드 `0` (pass): `contract_id` 와 `issue` 를 보여준다. `remote_write_authorized: false` 면 게시하지 않는다.
   - pass 결과의 `agents` 가 다음 단계 에이전트다. `omnibus-adr-writer` 는 Issue 번호가 정해지고 구현을 시작할 때, `omnibus-code-reviewer` 는 구현 뒤 PR 전에 부른다. 둘 다 이 planning.json 경로를 넘긴다.

## 게시 — `remote_write_authorized: true` 일 때만
`requested_action: publish_issue` 는 요청 의도일 뿐 쓰기 권한이 아니다. 게시는 직접 `gh` 를 치지 않고 하네스 게시기로 한다. 게시기는 같은 계약 표식(`<!-- contract:<id> -->`)의 Issue 가 있으면 재사용하고, 라벨과 담당자를 붙인다. ADR 이 필요하면 예정 경로의 `{ISSUE_NUMBER}` 도 실제 번호로 바꾼다.
- **ADR 이 필요하거나 구현 전에 Issue 번호가 필요하면** 지금 게시한다: `python harness/scripts/publish_issue.py <임시 planning.json> --pretty`
- **그 밖에는** 지금 게시하지 않는다. 구현이 끝나고 `pr-review` 의 ship gate `--publish` 가 complete 를 내면, Stop 훅이 test 를 통과시킨 뒤 Issue 를 먼저 만들고 PR 을 연결한다.
- 임시 `planning.json` 은 Stop 훅의 게시가 끝날 때까지 보관하고, 그 뒤에 지운다.

## 위임 (컨텍스트 ≥ 200k)
2단계 조사는 `omnibus-research` 의 위임 절대로 서브에이전트에 맡긴다. Clarify 질문과 판정 해석은 메인이 한다.

## 다음 단계
pass 나 게시 뒤에는 안내만 한다. 구현은 사용자가 요청할 때 시작한다. 설계 판단은 `architecture-review`, 구현 규칙은 `spring-boot-patterns`, 테스트는 `test-quality`, 마무리는 `git-commit` → `pr-review` 순이다.

## 완료 기준
- [ ] 판정기의 `status`, `contract_id`, `requested_action`, `remote_write_authorized` 를 보고했다
- [ ] Clarify 를 했는지(질문 수), 생략했는지(근거) 알렸다
- [ ] hold 면 `missing` 을, pass 면 제목·라벨·담당자·본문을 보여줬다
- [ ] 게시했다면 URL·번호와 실제 라벨·담당자 조회 결과를 보고했다
- [ ] draft 에서는 GitHub·branch·commit 을 건드리지 않았고, 임시 파일을 지웠다
