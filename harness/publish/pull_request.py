"""ship gate complete 기록으로 PR 을 만든다. 제목·본문·라벨은 omnibus-github-conventions 와 PR 템플릿을 따른다."""
import json
import re

from checks.config import (BASE_BRANCH, COMMIT_TYPES, CONTRACT_MARKER, DEPLOY_UNITS, ISSUE_TYPES, PR_TITLE_MAX, REPO,
                           ROOT)

from .github import Failure, body_file, check

TEMPLATE = ROOT / ".github" / "PULL_REQUEST_TEMPLATE.md"
PROTECTED = {BASE_BRANCH, "master", "HEAD", ""}


def title(plan):
    """{타입}({스코프}): {설명} — 설명은 Issue 제목의 접두어와 ' — ' 뒤 부연을 뺀 핵심 결과."""
    spec = plan["spec"]
    prefix = ISSUE_TYPES[spec["type"]][0]
    summary = plan["issue"]["title"][len(prefix):].split(" — ")[0].strip()
    scope = next((s for s in spec.get("scope", []) if s not in DEPLOY_UNITS), "")
    head = f"{COMMIT_TYPES[spec['type']]}({scope}): " if scope else f"{COMMIT_TYPES[spec['type']]}: "
    room = PR_TITLE_MAX - len(head)
    return head + (summary if len(summary) <= room else summary[:room - 1] + "…")


def checklist(migration_changed):
    """템플릿 체크리스트를 증거에 맞춰 채운다. 증거가 없는 항목은 체크하지 않고, 해당 없으면 N/A."""
    lines, section = [], ""
    for line in TEMPLATE.read_text(encoding="utf-8").split("## ✅체크리스트", 1)[1].splitlines():
        if line.startswith("### "):
            section = line
        if not line.startswith("- [ ] "):
            if not line.startswith(">"):
                lines.append(line)
            continue
        item = line[len("- [ ] "):]
        if "데이터베이스" in section:
            if not migration_changed:
                lines.append(f"- [ ] {item} — N/A")
            elif "Flyway" in item:
                lines.append(f"- [x] {item}")
            else:
                lines.append(f"- [ ] {item} — 사람 확인 필요")
        elif "Breaking change" in item:
            lines.append(f"- [ ] {item} — N/A")
        else:  # ship gate 가 build·리뷰·점검 범위를 이미 확인했다
            lines.append(f"- [x] {item}")
    return "\n".join(lines).strip()


def body(plan, record, issue_number, migration_changed, contract):
    review = record["review"]
    stories = [f"- ({s['priority']}) {s['title']}" for s in plan["spec"]["stories"]]
    mapping = {r["id"]: r for r in review["requirements"]}
    requirements = [f"- {r['id']}: {r['text']} — 구현 `{mapping[r['id']]['implementation']}` · "
                    f"테스트 `{mapping[r['id']]['test']}`" for r in plan["spec"]["requirements"]]
    notes = [f"- {c['id']}: {c['note']}" for c in review["coverage"] if c["status"] == "na"]
    adr = record.get("adr", {}).get("path", "")
    asks = [f"- ADR `{adr}` (Proposed) 결정 검토 부탁드립니다"] if adr else []
    return "\n\n".join([
        f"## #️⃣연관된 이슈\n\nCloses #{issue_number}",
        "## 📝작업 내용\n\n" + "\n".join(stories + [""] + requirements),
        "### 스크린샷 (선택)\n\n없음",
        "## 💬리뷰 요구사항(선택)\n\n" + "\n".join(asks + (["- 해당 없음으로 판정한 점검 범위"] + notes if notes else []) or ["없음"]),
        "## ✅체크리스트\n\n" + checklist(migration_changed),
    ]) + "\n\n" + CONTRACT_MARKER.format(contract) + "\n"


def migration_changed(git):
    out = check(git, ["diff", "--name-only", f"origin/{BASE_BRANCH}...HEAD"])
    return any(re.search(r"db/migration/V[^/]*\.sql$", line) for line in out.splitlines())


def publish(plan, record, issue_number, gh, git):
    """결과: {action: create_pr | reuse_pr, url}. 보호 브랜치이거나 원격 호출이 실패하면 Failure."""
    branch = check(git, ["rev-parse", "--abbrev-ref", "HEAD"])
    if branch in PROTECTED:
        raise Failure(f"'{branch}' 브랜치에서는 PR 을 만들지 않음 — 작업 브랜치로 옮겨야 함")
    existing = json.loads(check(gh, ["pr", "list", "--repo", REPO, "--head", branch, "--state", "open",
                                     "--json", "number,url"]) or "[]")
    if existing:
        return {"action": "reuse_pr", "url": existing[0]["url"]}
    check(git, ["push", "-u", "origin", branch])
    args = ["pr", "create", "--repo", REPO, "--base", BASE_BRANCH, "--head", branch, "--draft",
            "--title", title(plan)]
    for label in plan["issue"]["labels"]:
        args += ["--label", label]
    for assignee in plan["issue"]["assignees"]:
        args += ["--assignee", assignee]
    path = body_file(body(plan, record, issue_number, migration_changed(git), record["contract_id"]))
    try:
        url = check(gh, args + ["--body-file", str(path)])
    finally:
        path.unlink(missing_ok=True)
    return {"action": "create_pr", "url": url}
