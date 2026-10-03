# CLAUDE.md

omnibus-api 의 작업은 요구사항 → 이 문서 → 진입 스킬 → 협력 스킬 → plan gate (플랜 검증) → agent → 커밋 (spotlessApply 포함) → ship gate (완료 검증) → Stop hook (spotlessCheck → test → Issue·PR 게시) 순서로 흐른다. 되돌리기 어려운 게시는 실제 test 가 통과한 뒤에만 한다. 이 문서는 어느 스킬로 들어갈지만 정하고, 판단 규칙은 스킬이, 판정은 harness 가, 산출물 작성과 리뷰는 agent 가, 마무리는 .claude/hooks 의 Stop 훅이 맡는다.

새 요청을 GitHub Issue 로 만들 때는 /omnibus-issue-intake 를 사용하며, 작은 bug·fix·chore 는 Lightweight, 그 밖은 Harnessed 경로로 기획한다. 이 스킬은 근거 조사를 /omnibus-research 에, 출처로 확인되지 않는 맥락·대안·트레이드오프·제품 정책의 인터뷰를 /omnibus-decision-interview 에, ADR 필요 판단을 /omnibus-adr-decision 에 맡긴다. 행위자·도메인 용어·엣지 케이스는 /omnibus-domain-context 에서, Issue·브랜치·PR 형식은 /omnibus-github-conventions 에서 가져온다. 실패 결과는 /exception-handling 으로, API 동작 변경은 /api-design 으로 확인한다. 코드의 위치·의존 방향·설계 판단에는 /architecture-review 를 사용하고, 세부 판정은 /spring-boot-patterns, /jpa-patterns, /exception-handling 으로 넘긴다. 코드 리뷰는 /java-code-review 로 시작해 구조 문제는 /architecture-review 로, 테스트는 /test-quality 로 넘긴다. 커밋에는 /git-commit, PR 에는 /pr-review 를 사용한다.

harness/ 는 스킬과 별개인 관문 폴더이며 plan gate 와 ship gate 두 관문을 둔다. 관문은 판정만 하고, 원격 쓰기는 Stop 훅이 test 를 통과시킨 뒤 기록된 사용자 허가가 있을 때 harness/publish 로만 한다. Issue 기획에서 스킬을 부른 순서는 planning.json 의 chain 에 남기고, plan gate 인 python harness/scripts/plan_gate.py <planning.json> --pretty 가 지금까지의 플랜을 판정한다. plan gate 는 chain 의 각 연결이 이 문서와 SKILL.md 에 실제로 선언되어 있는지, 근거 출처가 실제로 있는지, 요구사항·Clarify·ADR·Issue 형식이 계약을 만족하는지를 보고 pass 또는 hold 를 낸다. ADR 문서는 python harness/scripts/validate_adr.py 가 harness/templates/adr.md 형식과 planning.json 의 결정에 맞는지 판정한다. 판정기를 고쳤다면 python -m unittest discover -s harness/tests 를 통과시킨다.

판정이 pass 이면 결과의 agents 가 다음 단계다. ADR 이 필요하면 Issue 번호가 정해진 뒤 omnibus-adr-writer 에이전트가 docs/adr/ 에 ADR 을 Proposed 로 작성하고 validate_adr 로 검증한다. ADR 은 docs/adr/ 에만 저장하고 거기서만 읽는다. 구현 뒤 PR 전에는 omnibus-code-reviewer 에이전트가 diff 를 스킬 기준과 planning.json 의 계약에 대조해 검증된 발견 사항만 돌려준다. 두 에이전트 모두 commit, push, PR 을 하지 않는다. 에이전트 작업이 끝나면 /git-commit 으로 spotlessApply 를 포함해 커밋하고, /pr-review 의 절차로 python harness/scripts/ship_gate.py <completion.json> --publish 가 필수 검증(플랜 불변, 현재 커밋, Issue, ADR, 리뷰)이 모두 끝났는지 판정한다. complete 이면 영수증만 남긴다. Claude 가 응답을 마칠 때 Stop 훅이 영수증을 확인해 spotlessCheck → test 를 실제로 돌리고, 통과하면 Issue 가 없을 때 먼저 만들고 사용자가 허가한 PR 을 push 와 함께 draft 로 만든다. 실패하면 Claude 를 멈추지 않고 고치게 한다.

판정이 pass 이고 requested_action 이 publish_issue 여도 그것만으로는 원격 쓰기 권한이 아니다. 판정 결과의 remote_write_authorized 가 true 일 때만, 즉 현재 사용자가 생성을 명시하고 계약이 통과했을 때만 /omnibus-issue-intake 의 절차로 GitHub 에 Issue 를 게시한다.

.claude/skills 와 .claude/agents 는 Claude Code 용 진입점이자 판단 규칙의 정본이다. 코드 구조·계층·컨벤션 같은 코드 정보는 이 문서에 두지 않고 해당 스킬에만 둔다. 같은 규칙을 이 문서나 다른 스킬에 복사하지 않으며, 규칙이 바뀌면 그 규칙을 가진 스킬 하나만 고친다. AGENTS.md 와 .agents/ 는 Codex 용으로 별도로 두며, Claude 작업에서 읽거나 고치지 않는다.

컨텍스트 사용량이 100k 미만이면 메인이 직접 읽고 고친다. 100k 에서 200k 사이에는 규칙을 다시 읽지 않고 해당 스킬을 불러 참조하며, 파일은 필요한 범위만 읽는다. 200k 이상이면 탐색·리뷰·검증을 각 스킬의 "위임" 절이 지정한 서브에이전트나 에이전트에 맡기고, 메인은 결과만 받아 판단한다.
