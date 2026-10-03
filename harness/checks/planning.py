"""planning.json 규칙 판정. 각 check_* 는 블록 하나만 보고 missing 에 사유를 더한다."""
import hashlib
import json
import re

from . import issue_body
from .interview import check_interview
from .config import (ADR_PLAN_PATH, ADR_WRITER, AGENTS, CLARIFY_COVERAGE, CODE_REVIEWER, COVERAGE_STATUSES, ENTRY_DOC,
                     ENTRY_SKILL, INTERVIEW_SKILL, ISSUE_TYPES, LIGHT_BLOCKED_SCOPE, LIGHT_MAX_SCOPE,
                     LIGHT_REQUIRED_SKILLS, LIGHT_TYPES, MAX_NEEDS_CLARIFICATION, MAX_QUESTIONS, REQUIRED_SKILLS)
from .sources import document_of, skill_exists, source_exists


def check_request(request, missing):
    if request.get("mode") not in ("draft", "create"):
        missing.append("request.mode: draft 또는 create")
    if not request.get("text"):
        missing.append("request.text: 요청 원문이 비었음")


def is_lightweight(plan):
    return plan.get("tier") == "lightweight"


def check_tier(plan, missing):
    """Lightweight 는 작은 bug·fix·chore 에만 허용한다. 조건을 벗어나면 Harnessed 로 다시 기획해야 한다."""
    if not is_lightweight(plan):
        return
    spec, scope = plan.get("spec", {}), plan.get("spec", {}).get("scope", [])
    if spec.get("type") not in LIGHT_TYPES:
        missing.append(f"tier: lightweight 는 {sorted(LIGHT_TYPES)} 만 — 이 요청은 harnessed 로 기획")
    if len(scope) > LIGHT_MAX_SCOPE:
        missing.append(f"tier: lightweight 영향 범위는 {LIGHT_MAX_SCOPE}개 이하 — 현재 {len(scope)}개, harnessed 로 기획")
    for blocked in sorted(LIGHT_BLOCKED_SCOPE & set(scope)):
        missing.append(f"tier: '{blocked}' 변경(스키마)은 lightweight 불가 — harnessed 로 기획")


def check_chain(chain, missing, interviewed=False, lightweight=False):
    """.md → skill → skill: CLAUDE.md 에서 시작하고, 이후 단계는 앞서 부른 스킬이 문서에 선언한 연결이어야 한다."""
    if not chain:
        missing.append("chain: 비어 있음")
        return
    called = set()
    for i, step in enumerate(chain):
        skill, origin, where = step.get("skill", ""), step.get("from", ""), f"chain[{i}]"
        if step.get("step") != i + 1:
            missing.append(f"{where}.step: {i + 1} 이어야 함")
        if not skill_exists(skill):
            missing.append(f"{where}.skill: .claude/skills/{skill}/SKILL.md 없음")
        if i == 0 and (origin != ENTRY_DOC or skill != ENTRY_SKILL):
            missing.append(f"{where}: {ENTRY_DOC} → {ENTRY_SKILL} 로 시작해야 함")
        if i > 0 and origin not in called:
            missing.append(f"{where}.from: '{origin}' 은 앞 단계에서 호출된 스킬이 아님")
        if skill and skill not in document_of(origin):
            missing.append(f"{where}: {origin} 문서에 {skill} 연결이 선언되어 있지 않음")
        if not step.get("purpose"):
            missing.append(f"{where}.purpose: 비어 있음")
        called.add(skill)
    required = LIGHT_REQUIRED_SKILLS if lightweight else REQUIRED_SKILLS | ({INTERVIEW_SKILL} if interviewed else set())
    for skill in sorted(required - called):
        missing.append(f"chain: {skill} 단계 없음")


def check_research(research, missing):
    facts = research.get("facts", [])
    if not facts:
        missing.append("research.facts: 근거가 하나도 없음")
    for i, fact in enumerate(facts):
        source = fact.get("source", "")
        if not fact.get("claim") or not source:
            missing.append(f"research.facts[{i}]: claim·source 필수")
        elif not source_exists(source):
            missing.append(f"research.facts[{i}].source: '{source}' 를 저장소에서 찾을 수 없음")
    for i, decision in enumerate(research.get("decisions", [])):
        if decision.get("status") != "resolved" or not decision.get("answer"):
            missing.append(f"research.decisions[{i}]: 미결정 — {decision.get('question', '')}")
    if research.get("duplicates"):
        missing.append(f"research.duplicates: 중복 의심 {research['duplicates']} 정리 필요")


def check_numbered(items, prefix, field, missing):
    pattern = re.compile(rf"^{prefix}-\d{{3}}$")
    ids = [item.get("id", "") for item in items]
    if not items:
        missing.append(f"spec.{field}: 하나 이상 필요")
    for bad in [i for i in ids if not pattern.match(i)]:
        missing.append(f"spec.{field}: '{bad}' 는 {prefix}-NNN 형식이 아님")
    if len(ids) != len(set(ids)):
        missing.append(f"spec.{field}: id 중복")
    for item in items:
        if not item.get("text"):
            missing.append(f"spec.{field}[{item.get('id')}]: text 가 비었음")


def check_stories(stories, missing):
    if not any(story.get("priority") == "P1" for story in stories):
        missing.append("spec.stories: P1 스토리가 없음")
    for story in stories:
        if not story.get("title") or not story.get("priority"):
            missing.append(f"spec.stories[{story.get('id')}]: title·priority 필수")
        acceptance = story.get("acceptance", [])
        if not acceptance or any(not all(a.get(k) for k in ("given", "when", "then")) for a in acceptance):
            missing.append(f"spec.stories[{story.get('id')}]: Given/When/Then 이 비었음")


def check_spec(spec, missing, lightweight=False):
    if spec.get("type") not in ISSUE_TYPES:
        missing.append(f"spec.type: {sorted(ISSUE_TYPES)} 중 하나여야 함")
    check_stories(spec.get("stories", []), missing)
    check_numbered(spec.get("requirements", []), "FR", "requirements", missing)
    if not lightweight or spec.get("success_criteria"):
        check_numbered(spec.get("success_criteria", []), "SC", "success_criteria", missing)
    needs = spec.get("needs_clarification", [])
    if len(needs) > MAX_NEEDS_CLARIFICATION:
        missing.append(f"spec.needs_clarification: 최대 {MAX_NEEDS_CLARIFICATION}개")
    for need in needs:
        missing.append(f"spec.needs_clarification: 미해결 — {need}")
    if not spec.get("scope"):
        missing.append("spec.scope: 영향 실행 단위·도메인이 비었음")


def check_clarify(clarify, missing):
    status, questions = clarify.get("status"), clarify.get("questions", [])
    if status == "skipped" and not clarify.get("reason"):
        missing.append("clarify: skipped 이면 reason(근거 충분 이유) 필수")
    elif status == "completed" and (not questions or any(not (q.get("q") and q.get("a")) for q in questions)):
        missing.append("clarify: completed 이면 모든 질문에 답 필요")
    elif status not in ("skipped", "completed"):
        missing.append("clarify.status: skipped 또는 completed")
    if len(questions) > MAX_QUESTIONS:
        missing.append(f"clarify.questions: 최대 {MAX_QUESTIONS}개")
    check_coverage(clarify.get("coverage", []), missing)


def check_coverage(coverage, missing):
    """8개 점검 범위가 한 번씩 판정되고 gap 이 남지 않았는지. gap 은 spec 수정이나 질문으로 풀어야 한다."""
    ids = [item.get("id") for item in coverage]
    for coverage_id in CLARIFY_COVERAGE:
        if ids.count(coverage_id) != 1:
            missing.append(f"clarify.coverage: '{coverage_id}' 를 한 번 판정해야 함")
    for unknown in sorted({i for i in ids if i not in CLARIFY_COVERAGE}, key=str):
        missing.append(f"clarify.coverage: 알 수 없는 항목 '{unknown}'")
    for item in coverage:
        status, where = item.get("status"), f"clarify.coverage[{item.get('id')}]"
        if status not in COVERAGE_STATUSES:
            missing.append(f"{where}.status: {COVERAGE_STATUSES} 중 하나")
        elif status in ("na", "gap") and not item.get("note"):
            missing.append(f"{where}: {status} 이면 note 필수")
        if status == "gap":
            missing.append(f"{where}: 빈틈 — spec 을 고치거나 Clarify 질문으로 풀어야 함 ({item.get('note', '')})")


def check_adr(adr, missing):
    if not isinstance(adr.get("required"), bool) or not adr.get("reason"):
        missing.append("adr: required(bool) 와 reason 필수")
        return
    if not adr["required"]:
        return
    alternatives = adr.get("alternatives", [])
    if len(alternatives) < 2 or any(not alt.get("source") for alt in alternatives):
        missing.append("adr.alternatives: 출처 있는 실제 대안 2개 이상 필요")
    for key in ("context", "decision", "consequences"):
        if not adr.get(key):
            missing.append(f"adr.{key}: 비어 있음")
    if not ADR_PLAN_PATH.match(adr.get("path", "")):
        missing.append("adr.path: docs/adr/{ISSUE_NUMBER}-<slug>.md 형식이어야 함")


def check_issue(issue, spec_type, mode, missing):
    prefix, labels, _ = ISSUE_TYPES.get(spec_type, ("", [], ""))
    title = issue.get("title", "")
    if not title.startswith(prefix) or len(title) <= len(prefix):
        missing.append(f"issue.title: '{prefix}' 로 시작하는 제목 필요")
    if sorted(issue.get("labels", [])) != sorted(labels):
        missing.append(f"issue.labels: {labels} 이어야 함")
    if mode == "create" and not issue.get("assignees"):
        missing.append("issue.assignees: create 에는 사용자가 지정한 담당자 필수")


def next_agents(plan):
    """pass 뒤에 이어질 에이전트. ADR 이 필요하면 작성자, 구현 뒤에는 항상 리뷰어."""
    names = ([ADR_WRITER] if plan.get("adr", {}).get("required") is True else []) + [CODE_REVIEWER]
    return [{"name": name, "defined": (AGENTS / f"{name}.md").is_file()} for name in names]


def contract_id(plan):
    canonical = json.dumps(plan, ensure_ascii=False, sort_keys=True).encode()
    return hashlib.sha256(canonical).hexdigest()[:12]


def validate(plan):
    """형태 검사(schema.check_shape)를 통과한 plan 을 판정한다."""
    missing = []
    request = plan.get("request", {})
    mode = request.get("mode")
    light = is_lightweight(plan)
    check_request(request, missing)
    check_tier(plan, missing)
    check_chain(plan.get("chain", []), missing, plan.get("interview", {}).get("status") == "completed", light)
    check_research(plan.get("research", {}), missing)
    check_spec(plan.get("spec", {}), missing, light)
    if not light:  # Lightweight 는 clarify·interview·adr 를 생략한다
        check_clarify(plan.get("clarify", {}), missing)
        check_interview(plan.get("interview", {}), plan.get("research", {}), plan.get("adr", {}), missing)
        check_adr(plan.get("adr", {}), missing)
    check_issue(plan.get("issue", {}), plan.get("spec", {}).get("type"), mode, missing)

    status = "hold" if missing else "pass"
    result = {
        "status": status,
        "tier": plan.get("tier"),
        "mode": mode,
        "contract_id": contract_id(plan),
        "requested_action": "publish_issue" if mode == "create" else "render_draft",
        "remote_write_authorized": status == "pass" and mode == "create" and request.get("publish_authorized") is True,
        "missing": missing,
    }
    if status == "pass":
        result["issue"] = {**plan["issue"], "body": issue_body.render(plan)}
        result["agents"] = next_agents(plan)
    return result
