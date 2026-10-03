"""ADR 문서가 harness/templates/adr.md 형식과 planning.json 의 adr 결정을 지키는지 판정한다."""
import re
from pathlib import Path

from .config import ADR_DIR
from .planning import check_adr
from .schema import check_shape

FILE_NAME = re.compile(r"^(\d+)-[a-z0-9]+(-[a-z0-9]+)*\.md$")
STATUSES = ("Proposed", "Accepted", "Deprecated", "Superseded")
SECTIONS = (
    "1. 배경 (Context)",
    "2. 문제 정의 (Problem Statement)",
    "3. 결정 동인 (Decision Drivers)",
    "4. 검토한 대안 (Considered Options)",
    "5. 결정 (Decision)",
    "6. 결과 (Consequences)",
    "7. 위험과 완화 (Risks & Mitigations)",
    "8. 이행 및 검증 (Implementation & Validation)",
    "9. 관련 결정 (Related Decisions)",
    "10. 변경 이력 (Revision History)",
)
OPTIONS, DECISION, CONSEQUENCES, RISKS, IMPLEMENTATION, HISTORY = (SECTIONS[3], SECTIONS[4], SECTIONS[5], SECTIONS[6],
                                                                  SECTIONS[7], SECTIONS[9])
METADATA = ("상태", "작성일", "결정권자", "협의", "공유 대상", "관련 Issue", "대체")
OPTION_FIELDS = ("출처", "장점", "단점", "비용·위험")
IMPLEMENTATION_FIELDS = ("이행", "검증", "재논의 조건")
PLACEHOLDER = re.compile(r"\{[^{}\n]+\}|…")
DATE = re.compile(r"^\d{4}-\d{2}-\d{2}$")


def split_sections(text):
    """'## ' 헤딩 → 본문 목록 (문서 순서 유지)."""
    parts = re.split(r"^## (.+)$", text, flags=re.MULTILINE)
    return [(parts[i].strip(), parts[i + 1].strip()) for i in range(1, len(parts), 2)]


def metadata(text):
    rows = {}
    for line in text.splitlines():
        cells = [cell.strip() for cell in line.strip().strip("|").split("|")]
        if line.startswith("|") and len(cells) == 2 and cells[0] in METADATA:
            rows[cells[0]] = cells[1]
    return rows


def table_rows(body):
    return [line for line in body.splitlines() if line.startswith("|")][2:]  # 헤더·구분선 제외


def bullet_value(block, label):
    match = re.search(rf"^- {label}:[ \t]*(.*)$", block, flags=re.MULTILINE)
    return match.group(1).strip() if match else ""


def options_of(bodies):
    return re.split(r"^### ", bodies.get(OPTIONS, ""), flags=re.MULTILINE)[1:]


def check_metadata(text, number, new, missing):
    meta = metadata(text)
    for key in METADATA:
        if not meta.get(key):
            missing.append(f"메타데이터: '{key}' 가 비었음")
    if meta.get("상태") and meta["상태"] not in STATUSES:
        missing.append(f"메타데이터: 상태는 {STATUSES} 중 하나")
    if new and meta.get("상태") != "Proposed":
        missing.append("메타데이터: 새 ADR 의 상태는 Proposed (승인은 팀 리뷰 후)")
    if meta.get("작성일") and not DATE.match(meta["작성일"]):
        missing.append("메타데이터: 작성일은 YYYY-MM-DD")
    if meta.get("관련 Issue") and meta["관련 Issue"] != f"#{number}":
        missing.append(f"메타데이터: 관련 Issue 는 파일 번호와 같은 #{number}")


def check_sections(sections, missing):
    if [heading for heading, _ in sections] != list(SECTIONS):
        missing.append(f"섹션: 순서와 이름이 템플릿과 같아야 함 — {list(SECTIONS)}")
    for heading, body in sections:
        if heading in SECTIONS and not body:
            missing.append(f"섹션 '{heading}': 비었음")
    bodies = dict(sections)
    options = options_of(bodies)
    if len(options) < 2:
        missing.append("검토한 대안: '### 대안' 이 2개 이상 필요")
    for option in options:
        title = option.splitlines()[0]
        for label in OPTION_FIELDS:
            if not bullet_value(option, label):
                missing.append(f"검토한 대안 '{title}': '- {label}:' 가 비었음")
    for sub in ("긍정", "부정"):
        if f"### {sub}" not in bodies.get(CONSEQUENCES, ""):
            missing.append(f"결과: '### {sub}' 필요")
    for label in IMPLEMENTATION_FIELDS:
        if not bullet_value(bodies.get(IMPLEMENTATION, ""), label):
            missing.append(f"이행 및 검증: '- {label}:' 가 비었음")
    if not table_rows(bodies.get(RISKS, "")):
        missing.append("위험과 완화: 표에 위험이 한 줄 이상 필요")
    if not table_rows(bodies.get(HISTORY, "")):
        missing.append("변경 이력: 최초 작성 행이 필요")


def check_document(path, text, new, adr_dir, missing):
    """문서 자체 형식. 파일 이름에서 읽은 Issue 번호를 돌려준다."""
    name = FILE_NAME.match(path.name)
    if not name or path.resolve().parent != adr_dir.resolve():
        missing.append(f"파일: {adr_dir.as_posix()}/<Issue 번호>-<kebab-slug>.md 에 있어야 함")
        return None
    number = name.group(1)
    for placeholder in sorted(set(PLACEHOLDER.findall(re.sub(r"`[^`\n]*`", "", text)))):
        missing.append(f"자리표시자가 남아 있음: {placeholder}")
    if not re.search(rf"^# ADR-{number}: \S", text, flags=re.MULTILINE):
        missing.append(f"제목: '# ADR-{number}: <제목>' 이어야 함")
    check_metadata(text, number, new, missing)
    check_sections(split_sections(text), missing)
    return number


def check_against_planning(plan, path, text, number, missing):
    """ADR 이 planning.json 의 결정·대안·경로를 그대로 옮겼는지. 대안을 지어내면 hold."""
    errors = check_shape(plan)
    if errors:
        missing.extend(f"planning: {error}" for error in errors)
        return
    adr, plan_missing = plan.get("adr", {}), []
    check_adr(adr, plan_missing)
    missing.extend(f"planning: {item}" for item in plan_missing)
    if adr.get("required") is not True:
        missing.append("planning: adr.required 가 true 가 아닌데 ADR 을 만들었음")
        return
    expected = adr.get("path", "").replace("{ISSUE_NUMBER}", number or "")
    if Path(expected).name != path.name:
        missing.append(f"planning: 파일 이름이 adr.path 와 다름 — 기대 {expected}")
    bodies = dict(split_sections(text))
    if adr.get("decision") and adr["decision"] not in bodies.get(DECISION, ""):
        missing.append("planning: 결정 섹션에 adr.decision 문장이 없음")
    options_text = bodies.get(OPTIONS, "")
    for alt in adr.get("alternatives", []):
        if alt.get("name") and alt["name"] not in options_text:
            missing.append(f"planning: 대안 '{alt['name']}' 이 검토한 대안에 없음")
        if alt.get("source") and alt["source"] not in options_text:
            missing.append(f"planning: 대안 출처 '{alt['source']}' 가 검토한 대안에 없음")
    if len(options_of(bodies)) > len(adr.get("alternatives", [])):
        missing.append("planning: planning.json 에 없는 대안이 추가됨 (대안을 지어내지 않는다)")


def validate(path, text, plan=None, new=False, adr_dir=ADR_DIR):
    missing = []
    number = check_document(path, text, new, adr_dir, missing)
    if plan is not None:
        check_against_planning(plan, path, text, number, missing)
    return {"status": "hold" if missing else "pass", "issue_number": number, "missing": missing}
