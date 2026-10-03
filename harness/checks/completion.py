"""ship gate — 완료 게이트. plan gate 가 요구한 필수 검증이 현재 커밋 기준으로 모두 끝났는지 판정한다.

게이트마다 pass/fail 과 사유를 낸다. 하나라도 fail 이면 incomplete 이며 PR 을 만들지 않는다.
"""
from pathlib import Path

from . import adr_document, planning
from .config import (ADR_DIR, ADR_FINAL_STATUSES, ADR_WRITER, CLARIFY_COVERAGE, CODE_REVIEWER, ROOT)
from .schema import B, I, S, check_shape, type_errors
from .sources import source_exists

COMPLETION_SCHEMA = {
    "version": I,
    "planning": S,
    "contract_id": S,
    "issue_number": I,
    "head": S,
    "adr": {"path": S},
    "review": {"agent": S, "head": S, "contract_id": S,
               "critical": [{"location": S, "summary": S, "resolved": B}],
               "requirements": [{"id": S, "implementation": S, "test": S}],
               "coverage": [{"id": S, "status": S, "note": S}]},
    "publish": {"pr": B},  # 선택: 사용자가 이번 요청에서 PR 생성을 허가했을 때만 true
}
COMPLETION_BLOCKS = ("planning", "contract_id", "issue_number", "head", "adr", "review")
REVIEW_STATUSES = ("ok", "na", "gap")


def check_completion_shape(record):
    if not isinstance(record, dict):
        return ["completion.json 최상위는 객체여야 함"]
    return [f"{block}: 없음" for block in COMPLETION_BLOCKS if block not in record] + \
        type_errors(record, COMPLETION_SCHEMA)


def plan_gate(plan, record):
    """플랜이 지금도 plan gate 를 통과하고, 승인된 계약에서 바뀌지 않았는가."""
    errors = check_shape(plan)
    if errors:
        return [f"planning.json 형태 오류: {e}" for e in errors]
    result = planning.validate(plan)
    missing = [f"plan gate hold: {m}" for m in result["missing"]]
    if result["contract_id"] != record.get("contract_id"):
        missing.append(f"contract_id 불일치: 기록 {record.get('contract_id')} ≠ 현재 플랜 {result['contract_id']} "
                       "(승인 뒤 플랜이 바뀜)")
    return missing


def tree_gate(record, git):
    """검증 기록이 지금 작업 트리와 같은 커밋을 가리키는가."""
    missing = []
    if not git.head or record.get("head") != git.head:
        missing.append(f"head 불일치: 기록 {record.get('head')} ≠ 현재 HEAD {git.head}")
    if not git.clean:
        missing.append("커밋되지 않은 변경이 있음 — 검증 기록이 코드와 일치한다고 볼 수 없음")
    return missing


def adr_gate(plan, record, adr_dir, required):
    """ADR 이 필요하면 docs/adr 에 있고 validate_adr 를 통과하는가. 필요 없으면 기록하지 않았는가."""
    path_text = record.get("adr", {}).get("path", "")
    if not required:
        return [f"ADR 이 필요 없는 플랜인데 ADR 이 기록됨: {path_text}"] if path_text else []
    if not path_text:
        return ["ADR 필요: adr.path 기록 없음 (omnibus-adr-writer 미실행)"]
    expected = plan.get("adr", {}).get("path", "").replace("{ISSUE_NUMBER}", str(record.get("issue_number")))
    path = Path(path_text) if Path(path_text).is_absolute() else ROOT / path_text
    if Path(expected).name != path.name:
        return [f"ADR 파일 이름이 플랜과 다름: 기대 {expected}, 기록 {path_text}"]
    if not path.is_file():
        return [f"ADR 파일 없음: {path_text}"]
    text = path.read_text(encoding="utf-8")
    result = adr_document.validate(path, text, plan, new=False, adr_dir=adr_dir)
    missing = [f"validate_adr hold: {m}" for m in result["missing"]]
    status = adr_document.metadata(text).get("상태")
    if status not in ADR_FINAL_STATUSES:
        missing.append(f"ADR 상태가 {ADR_FINAL_STATUSES} 가 아님: {status}")
    return missing


def check_review_requirements(plan, review, missing):
    expected = [r["id"] for r in plan["spec"].get("requirements", [])]
    reported = [r.get("id") for r in review.get("requirements", [])]
    for fr in expected:
        if reported.count(fr) != 1:
            missing.append(f"리뷰: {fr} 의 구현·테스트 대응이 한 번 기록되어야 함")
    for extra in sorted({r for r in reported if r not in expected}, key=str):
        missing.append(f"리뷰: 플랜에 없는 요구사항 '{extra}'")
    for item in review.get("requirements", []):
        for key in ("implementation", "test"):
            location = item.get(key, "")
            if not location:
                missing.append(f"리뷰: {item.get('id')} 의 {key} 위치가 비었음")
            elif not source_exists(location):
                missing.append(f"리뷰: {item.get('id')} 의 {key} 위치 '{location}' 를 찾을 수 없음")


def check_review_coverage(review, missing):
    ids = [c.get("id") for c in review.get("coverage", [])]
    for coverage_id in CLARIFY_COVERAGE:
        if ids.count(coverage_id) != 1:
            missing.append(f"리뷰 점검 범위: '{coverage_id}' 를 한 번 판정해야 함")
    for unknown in sorted({i for i in ids if i not in CLARIFY_COVERAGE}, key=str):
        missing.append(f"리뷰 점검 범위: 알 수 없는 항목 '{unknown}'")
    for item in review.get("coverage", []):
        status, where = item.get("status"), f"리뷰 점검 범위[{item.get('id')}]"
        if status not in REVIEW_STATUSES:
            missing.append(f"{where}: {REVIEW_STATUSES} 중 하나")
        elif status in ("na", "gap") and not item.get("note"):
            missing.append(f"{where}: {status} 이면 note 필수")
        if status == "gap":
            missing.append(f"{where}: 구현에 빈틈 — {item.get('note', '')}")


def review_gate(plan, record, git):
    """omnibus-code-reviewer 가 현재 커밋과 이 계약으로 리뷰했고, Critical·누락·빈틈이 남지 않았는가."""
    review, missing = record.get("review", {}), []
    if review.get("agent") != CODE_REVIEWER:
        return [f"리뷰 기록 없음: agent 가 {CODE_REVIEWER} 여야 함"]
    if review.get("head") != git.head:
        missing.append(f"리뷰가 현재 HEAD 가 아닌 {review.get('head')} 기준 — 다시 리뷰해야 함")
    if review.get("contract_id") != record.get("contract_id"):
        missing.append("리뷰가 다른 계약(contract_id)으로 수행됨")
    for item in review.get("critical", []):
        if item.get("resolved") is not True:
            missing.append(f"해결되지 않은 Critical: {item.get('location')} — {item.get('summary')}")
    check_review_requirements(plan, review, missing)
    if not planning.is_lightweight(plan):  # Lightweight 는 점검 범위를 생략한다
        check_review_coverage(review, missing)
    return missing


def issue_gate(plan, record):
    """Issue 가 이미 있거나(번호 > 0), 아직 없으면 ship gate --publish 가 만들 수 있어야 한다."""
    number = record.get("issue_number")
    if not isinstance(number, int) or isinstance(number, bool) or number < 0:
        return ["issue_number: 0 이상의 정수여야 함"]
    if number > 0:
        return []
    if plan.get("adr", {}).get("required") is True:
        return ["issue_number: ADR 이 필요한 플랜은 ADR 작성 전에 Issue 가 있어야 함 (publish_issue.py)"]
    if not planning.validate(plan)["remote_write_authorized"]:
        return ["issue_number: Issue 가 없고, 플랜에 Issue 생성 허가(create + publish_authorized)도 없음"]
    return []


def required_agents(plan):
    """plan gate 가 pass 결과로 지정한 에이전트가 곧 ship gate 가 요구하는 증거다."""
    return {agent["name"] for agent in planning.next_agents(plan)}


def validate(record, plan, git, adr_dir=ADR_DIR):
    gates = [("plan", plan_gate(plan, record)), ("tree", tree_gate(record, git))]
    if check_shape(plan):
        return summarize(gates)
    gates.append(("issue", issue_gate(plan, record)))
    agents = required_agents(plan)
    gates.append(("adr", adr_gate(plan, record, adr_dir, ADR_WRITER in agents)))
    if CODE_REVIEWER in agents:
        gates.append(("review", review_gate(plan, record, git)))
    return summarize(gates)


def summarize(gates):
    missing = [f"[{name}] {item}" for name, items in gates for item in items]
    return {
        "status": "incomplete" if missing else "complete",
        "gates": [{"name": name, "status": "fail" if items else "pass"} for name, items in gates],
        "missing": missing,
    }
