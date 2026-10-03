"""ship gate complete 뒤의 게시 순서: Issue(없을 때만) → PR(허가가 있을 때만)."""
from . import issue, pull_request


def publish_all(record, plan, gh, git):
    published = {}
    number = record["issue_number"]
    if number == 0:
        published["issue"] = issue.publish(plan, gh)
        number = published["issue"]["number"]
    else:
        published["issue"] = {"action": "existing_issue", "number": number}
    if record.get("publish", {}).get("pr") is True:
        published["pr"] = pull_request.publish(plan, record, number, gh, git)
    else:
        published["pr"] = {"action": "skipped", "reason": "completion.publish.pr 가 true 가 아님 — 사용자 PR 허가 없음"}
    return published
