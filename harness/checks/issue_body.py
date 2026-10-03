"""pass 한 planning.json 을 Issue 템플릿 섹션 순서대로 본문으로 만든다."""
from .config import ISSUE_TYPES


def bullets(items):
    return "\n".join(f"- {item}" for item in items) or "- 없음"


def acceptance_lines(spec):
    lines = [f"- **Given** {a['given']}, **When** {a['when']}, **Then** {a['then']}"
             for story in spec["stories"] for a in story["acceptance"]]
    lines += [f"- {r['id']}: {r['text']}" for r in spec["requirements"]]
    lines += [f"- {c['id']}: {c['text']}" for c in spec.get("success_criteria", [])]
    return lines


def memo_sections(plan):
    spec, adr = plan["spec"], plan.get("adr", {})
    memo = ["### 엣지 케이스", bullets(spec.get("edge_cases", [])),
            "### 가정", bullets(spec.get("assumptions", [])),
            "### 범위 밖", bullets(spec.get("out_of_scope", [])),
            "### Clarifications", bullets(f"Q: {q['q']} → A: {q['a']}" for q in plan.get("clarify", {}).get("questions", [])),
            "### 결정 인터뷰", bullets(f"[{q['topic']}] {q['q']} → {q['a']}" for q in plan.get("interview", {}).get("questions", [])),
            "### 근거", bullets(f"{f['claim']} (`{f['source']}`)" for f in plan["research"]["facts"])]
    if adr.get("required") is True:
        memo += ["### ADR", f"- {adr['decision']} → `{adr['path']}`"]
    return memo


def render(plan):
    spec = plan["spec"]
    heading = ISSUE_TYPES[spec["type"]][2]
    stories = "\n".join(f"- [ ] ({s['priority']}) {s['title']}" for s in spec["stories"])
    return "\n\n".join([
        f"## {heading}\n\n> {plan['request']['text']}\n\n행위자: {', '.join(spec.get('actors', []))}",
        f"## 작업 상세 내용\n\n{stories}",
        f"## 주요 작업 범위\n\n{bullets(spec['scope'])}",
        "## 완료 기준(AC)\n\n" + "\n".join(acceptance_lines(spec)),
        "## 참고/메모\n\n" + "\n\n".join(memo_sections(plan)),
    ]) + "\n"
