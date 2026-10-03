"""plan gate 가 pass 하고 사용자가 등록을 허가한 플랜으로 GitHub Issue 를 만든다. 같은 계약의 Issue 가 있으면 재사용한다."""
import json
import re

from checks import planning
from checks.config import CONTRACT_MARKER, REPO

from .github import Failure, body_file, check

ISSUE_URL = re.compile(r"/issues/(\d+)\s*$")


def find_existing(gh, contract):
    out = check(gh, ["issue", "list", "--repo", REPO, "--state", "all", "--search", f"contract:{contract} in:body",
                     "--json", "number,url"])
    return json.loads(out or "[]")


def publish(plan, gh):
    """결과: {action: create_issue | reuse_issue, number, url}. 허가·판정이 없으면 Failure."""
    result = planning.validate(plan)
    if not result["remote_write_authorized"]:
        raise Failure(f"Issue 를 만들 수 없음 — plan gate {result['status']}, "
                      f"remote_write_authorized={result['remote_write_authorized']}")
    contract = result["contract_id"]
    existing = find_existing(gh, contract)
    if len(existing) > 1:
        raise Failure(f"같은 계약({contract})의 Issue 가 여러 개 — {[i['number'] for i in existing]} 정리 필요")
    if existing:
        return {"action": "reuse_issue", "number": existing[0]["number"], "url": existing[0]["url"]}

    issue = result["issue"]
    body = issue["body"] + "\n" + CONTRACT_MARKER.format(contract) + "\n"
    args = ["issue", "create", "--repo", REPO, "--title", issue["title"]]
    for label in issue["labels"]:
        args += ["--label", label]
    for assignee in issue["assignees"]:
        args += ["--assignee", assignee]
    path = body_file(body)
    try:
        url = check(gh, args + ["--body-file", str(path)])
        match = ISSUE_URL.search(url)
        if not match:
            raise Failure(f"Issue 를 만들었지만 번호를 읽지 못함: {url}")
        number = int(match.group(1))
        if "{ISSUE_NUMBER}" in body:  # ADR 예정 경로를 실제 번호로 확정
            path.write_text(body.replace("{ISSUE_NUMBER}", str(number)), encoding="utf-8")
            check(gh, ["issue", "edit", str(number), "--repo", REPO, "--body-file", str(path)])
    finally:
        path.unlink(missing_ok=True)
    return {"action": "create_issue", "number": number, "url": url}
