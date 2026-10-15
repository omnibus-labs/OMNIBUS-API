"""publish (Issue·PR 자동 생성) 테스트. 가짜 gh·git 으로만 돌리고 GitHub 에는 아무것도 보내지 않는다."""
import copy
import json
import sys
import unittest
from pathlib import Path

HARNESS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HARNESS))

from checks import planning  # noqa: E402
from publish import issue, pull_request, ship  # noqa: E402
from publish.github import Failure  # noqa: E402

PLAN = json.loads((HARNESS / "templates" / "planning.json").read_text(encoding="utf-8"))
ADR_PLAN = json.loads((HARNESS / "tests" / "fixtures" / "planning_adr.json").read_text(encoding="utf-8"))


def authorized(plan=PLAN):
    p = copy.deepcopy(plan)
    p["request"].update(mode="create", publish_authorized=True)
    p["issue"]["assignees"] = ["NCSUAL"]
    return p


class Fake:
    """명령 앞부분 → (code, stdout) 응답표. 받은 명령과 --body-file 내용을 기록한다."""

    def __init__(self, replies):
        self.replies, self.calls, self.bodies, self.files = replies, [], [], []

    def __call__(self, args):
        self.calls.append(args)
        if "--body-file" in args:
            self.files.append(Path(args[args.index("--body-file") + 1]))
            self.bodies.append(self.files[-1].read_text(encoding="utf-8"))
        for prefix, reply in self.replies.items():
            if tuple(args[:len(prefix)]) == prefix:
                return reply[0], reply[1], "boom" if reply[0] else ""
        return 0, "", ""

    def called(self, *prefix):
        return [c for c in self.calls if tuple(c[:len(prefix)]) == prefix]


ISSUE_URL = "https://github.com/aunai-dev/OMNIBUS-API/issues/412"
PR_URL = "https://github.com/aunai-dev/OMNIBUS-API/pull/413"


def record(plan, **extra):
    contract = planning.validate(plan)["contract_id"]
    rec = {"contract_id": contract, "issue_number": 0, "adr": {"path": ""}, "publish": {"pr": True},
           "review": {"requirements": [{"id": r["id"], "implementation": "A.java:3", "test": "ATest.java:9"}
                                       for r in plan["spec"]["requirements"]],
                      "coverage": [{"id": "external-failure", "status": "na", "note": "외부 연동 없음"}]}}
    rec.update(extra)
    return rec


class IssueTest(unittest.TestCase):
    def test_requires_authorization(self):
        gh = Fake({})
        with self.assertRaises(Failure):
            issue.publish(copy.deepcopy(PLAN), gh)
        self.assertEqual(gh.calls, [])

    def test_creates_with_labels_assignee_and_contract_marker(self):
        plan = authorized()
        gh = Fake({("issue", "list"): (0, "[]"), ("issue", "create"): (0, ISSUE_URL)})
        result = issue.publish(plan, gh)
        self.assertEqual(result, {"action": "create_issue", "number": 412, "url": ISSUE_URL})
        create = gh.called("issue", "create")[0]
        self.assertIn("⭐ feature ⭐", create)
        self.assertIn("NCSUAL", create)
        self.assertIn(planning.validate(plan)["issue"]["title"], create)
        self.assertIn(f"<!-- contract:{planning.validate(plan)['contract_id']} -->", gh.bodies[0])
        self.assertTrue(gh.bodies[0].startswith("## 어떤 기능인가요?"))

    def test_temporary_body_files_are_removed(self):
        gh = Fake({("issue", "list"): (0, "[]"), ("issue", "create"): (0, ISSUE_URL)})
        issue.publish(authorized(ADR_PLAN), gh)
        self.assertTrue(gh.files)
        self.assertFalse(any(f.exists() for f in gh.files))
        gh = Fake({("pr", "list"): (0, "[]"), ("pr", "create"): (0, PR_URL)})
        pull_request.publish(PLAN, record(PLAN), 412, gh, Fake({("rev-parse",): (0, "feature/x")}))
        self.assertFalse(any(f.exists() for f in gh.files))

    def test_reuses_existing_issue(self):
        gh = Fake({("issue", "list"): (0, json.dumps([{"number": 7, "url": "u7"}]))})
        self.assertEqual(issue.publish(authorized(), gh), {"action": "reuse_issue", "number": 7, "url": "u7"})
        self.assertEqual(gh.called("issue", "create"), [])

    def test_duplicate_contract_issues_fail(self):
        gh = Fake({("issue", "list"): (0, json.dumps([{"number": 7, "url": "a"}, {"number": 8, "url": "b"}]))})
        with self.assertRaises(Failure):
            issue.publish(authorized(), gh)

    def test_adr_path_is_fixed_to_real_number(self):
        gh = Fake({("issue", "list"): (0, "[]"), ("issue", "create"): (0, ISSUE_URL)})
        issue.publish(authorized(ADR_PLAN), gh)
        self.assertIn("{ISSUE_NUMBER}", gh.bodies[0])
        self.assertEqual(len(gh.called("issue", "edit", "412")), 1)
        self.assertIn("docs/adr/412-reward-purchase-type.md", gh.bodies[1])

    def test_unreadable_url_and_gh_failure(self):
        with self.assertRaises(Failure):
            issue.publish(authorized(), Fake({("issue", "list"): (0, "[]"), ("issue", "create"): (0, "created")}))
        with self.assertRaises(Failure):
            issue.publish(authorized(), Fake({("issue", "list"): (1, "")}))


class PullRequestTest(unittest.TestCase):
    def git(self, branch="feature/postit-block", diff=""):
        return Fake({("rev-parse",): (0, branch), ("diff",): (0, diff)})

    def test_title_follows_conventional_commits(self):
        self.assertEqual(pull_request.title(PLAN), "feat(postit): 차단된 방문자의 포스트잇 부착 거부")
        bug = copy.deepcopy(PLAN)
        bug["spec"]["type"], bug["issue"]["title"], bug["spec"]["scope"] = "bug", "[Bug] " + "가" * 100, ["app-service"]
        title = pull_request.title(bug)
        self.assertTrue(title.startswith("fix: "))
        self.assertLessEqual(len(title), 70)

    def test_creates_draft_pr_with_template_body(self):
        gh, git = Fake({("pr", "list"): (0, "[]"), ("pr", "create"): (0, PR_URL)}), self.git()
        result = pull_request.publish(PLAN, record(PLAN), 412, gh, git)
        self.assertEqual(result, {"action": "create_pr", "url": PR_URL})
        self.assertEqual(git.called("push"), [["push", "-u", "origin", "feature/postit-block"]])
        create = gh.called("pr", "create")[0]
        for expected in ("--draft", "main", "⭐ feature ⭐", "NCSUAL" if PLAN["issue"]["assignees"] else "--title"):
            self.assertIn(expected, create)
        body = gh.bodies[0]
        self.assertIn("Closes #412", body)
        self.assertIn("FR-001", body)
        self.assertIn("구현 `A.java:3` · 테스트 `ATest.java:9`", body)
        self.assertIn("- [x] PR 제목이 Conventional Commits", body)
        self.assertIn("Flyway 마이그레이션 스크립트를 포함했다** (`db/migration/V*.sql`) — N/A", body)
        self.assertIn("Breaking change가 있는 경우 팀에 사전 공유했다 — N/A", body)
        self.assertIn(f"<!-- contract:{record(PLAN)['contract_id']} -->", body)

    def test_migration_changes_need_human_checks(self):
        gh = Fake({("pr", "list"): (0, "[]"), ("pr", "create"): (0, PR_URL)})
        pull_request.publish(PLAN, record(PLAN), 412, gh, self.git(diff="domain/domain-rdb/src/main/resources/db/migration/V2026.10.03__x.sql"))
        body = gh.bodies[0]
        self.assertIn("- [x] **엔티티 필드를", body)
        self.assertIn("빈 DB와 기존 DB 양쪽에서 검증했다 — 사람 확인 필요", body)

    def test_reuses_open_pr_without_pushing(self):
        gh, git = Fake({("pr", "list"): (0, json.dumps([{"number": 5, "url": "u5"}]))}), self.git()
        self.assertEqual(pull_request.publish(PLAN, record(PLAN), 412, gh, git), {"action": "reuse_pr", "url": "u5"})
        self.assertEqual(git.called("push"), [])

    def test_refuses_protected_branch(self):
        for branch in ("main", "master", "HEAD"):
            with self.subTest(branch=branch), self.assertRaises(Failure):
                pull_request.publish(PLAN, record(PLAN), 412, Fake({}), self.git(branch))

    def test_push_failure_stops_before_pr(self):
        gh = Fake({("pr", "list"): (0, "[]")})
        git = Fake({("rev-parse",): (0, "feature/x"), ("push",): (1, "")})
        with self.assertRaises(Failure):
            pull_request.publish(PLAN, record(PLAN), 412, gh, git)
        self.assertEqual(gh.called("pr", "create"), [])


class ShipTest(unittest.TestCase):
    def test_creates_issue_then_pr_linked_to_it(self):
        plan = authorized()
        gh = Fake({("issue", "list"): (0, "[]"), ("issue", "create"): (0, ISSUE_URL),
                   ("pr", "list"): (0, "[]"), ("pr", "create"): (0, PR_URL)})
        git = Fake({("rev-parse",): (0, "feature/x")})
        result = ship.publish_all(record(plan), plan, gh, git)
        self.assertEqual((result["issue"]["action"], result["pr"]["action"]), ("create_issue", "create_pr"))
        self.assertIn("Closes #412", gh.bodies[-1])

    def test_existing_issue_and_pr_not_authorized(self):
        gh = Fake({})
        result = ship.publish_all(record(PLAN, issue_number=301, publish={"pr": False}), PLAN, gh, Fake({}))
        self.assertEqual(result["issue"], {"action": "existing_issue", "number": 301})
        self.assertEqual(result["pr"]["action"], "skipped")
        self.assertEqual(gh.calls, [])

    def test_missing_publish_block_means_no_pr(self):
        rec = record(PLAN, issue_number=301)
        del rec["publish"]
        self.assertEqual(ship.publish_all(rec, PLAN, Fake({}), Fake({}))["pr"]["action"], "skipped")


if __name__ == "__main__":
    unittest.main()
