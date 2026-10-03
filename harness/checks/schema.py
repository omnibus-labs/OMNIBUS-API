"""planning.json 의 형태(타입) 검사. 형태가 틀리면 규칙 판정을 하지 않는다."""
S, B, I = str, bool, int

SCHEMA = {
    "version": I,
    "tier": S,
    "request": {"text": S, "mode": S, "publish_authorized": B},
    "chain": [{"step": I, "from": S, "skill": S, "purpose": S}],
    "research": {"facts": [{"claim": S, "source": S}],
                 "decisions": [{"question": S, "status": S, "answer": S}],
                 "duplicates": [S]},
    "spec": {"type": S, "actors": [S], "edge_cases": [S], "assumptions": [S], "scope": [S],
             "out_of_scope": [S], "needs_clarification": [S],
             "stories": [{"id": S, "priority": S, "title": S,
                          "acceptance": [{"given": S, "when": S, "then": S}]}],
             "requirements": [{"id": S, "text": S}],
             "success_criteria": [{"id": S, "text": S}]},
    "clarify": {"status": S, "reason": S, "questions": [{"q": S, "a": S}],
                "coverage": [{"id": S, "status": S, "note": S}]},
    "interview": {"status": S, "reason": S, "alternatives_confirmed": B,
                  "questions": [{"topic": S, "q": S, "a": S, "follow_up": B}]},
    "adr": {"required": B, "reason": S, "context": S, "decision": S, "consequences": S, "path": S,
            "alternatives": [{"name": S, "source": S}]},
    "issue": {"title": S, "labels": [S], "assignees": [S]},
}
REQUIRED_BLOCKS = {
    "harnessed": ("tier", "request", "chain", "research", "spec", "clarify", "interview", "adr", "issue"),
    "lightweight": ("tier", "request", "chain", "research", "spec", "issue"),  # clarify·interview·adr 생략
}


def type_errors(value, schema, path=""):
    """schema 와 타입이 다른 위치를 모두 돌려준다. 빠진 키는 규칙 검사가 다룬다."""
    if isinstance(schema, dict):
        if not isinstance(value, dict):
            return [f"{path}: 객체여야 함"]
        return [error for key, child in value.items() if key in schema
                for error in type_errors(child, schema[key], f"{path}.{key}" if path else key)]
    if isinstance(schema, list):
        if not isinstance(value, list):
            return [f"{path}: 배열이어야 함"]
        return [error for i, child in enumerate(value) for error in type_errors(child, schema[0], f"{path}[{i}]")]
    ok = isinstance(value, schema) and (schema is B or not isinstance(value, bool))
    return [] if ok else [f"{path}: {schema.__name__} 이어야 함"]


def check_shape(plan):
    if not isinstance(plan, dict):
        return ["planning.json 최상위는 객체여야 함"]
    tier = plan.get("tier")
    if not isinstance(tier, str) or tier not in REQUIRED_BLOCKS:
        return [f"tier: {tuple(REQUIRED_BLOCKS)} 중 하나여야 함"] + type_errors(plan, SCHEMA)
    return [f"{block}: 없음" for block in REQUIRED_BLOCKS[tier] if block not in plan] + type_errors(plan, SCHEMA)
