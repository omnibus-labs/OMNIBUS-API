"""checks.completion (ship gate 완료 게이트) 테스트. 실행: python -m unittest discover -s harness/tests -v"""
import copy
import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

HARNESS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HARNESS))

from checks import completion, config, planning  # noqa: E402
from checks.git_state import GitState  # noqa: E402

FIXTURES = HARNESS / "tests" / "fixtures"
ADR_DIR = FIXTURES / "sample_adr"  # 테스트용 표본. 실제 ADR 은 <저장소>/docs/adr
HEAD = "a" * 40
GIT = GitState(head=HEAD, clean=True)
PLAN = json.loads((HARNESS / "templates" / "planning.json").read_text(encoding="utf-8"))
ADR_PLAN = json.loads((FIXTURES / "planning_adr.json").read_text(encoding="utf-8"))
IMPL = "domain/domain-rdb/src/main/java/umonaz/omnibus/postit/exception/PostItBlockedException.java"
TEST = "service/app-service/src/test/java/umonaz/omnibus/postit/usecase/DeletePostItUseCaseTest.java"
COVERAGE = [{"id": c, "status": "ok", "note": ""} for c in config.CLARIFY_COVERAGE]


def record_for(plan, **changes):
    contract = planning.validate(plan)["contract_id"]
    record = {
        "version": 1,
        "planning": "planning.json",
        "contract_id": contract,
        "issue_number": 321,
        "head": HEAD,
        "adr": {"path": ""},
        "review": {
            "agent": "omnibus-code-reviewer", "head": HEAD, "contract_id": contract, "critical": [],
            "requirements": [{"id": r["id"], "implementation": f"{IMPL}:3", "test": TEST}
                             for r in plan["spec"]["requirements"]],
            "coverage": copy.deepcopy(COVERAGE),
        },
    }
    for dotted, value in changes.items():
        *parents, last = dotted.split(".")
        node = record
        for key in parents:
            node = node[int(key)] if isinstance(node, list) else node[key]
        if isinstance(node, list):
            node[int(last)] = value
        else:
            node[last] = value
    return record


def adr_record(**changes):
    return record_for(ADR_PLAN, **{"adr.path": str(ADR_DIR / "321-reward-purchase-type.md"), **changes})


def judge(record, plan=PLAN, git=GIT):
    return completion.validate(record, plan, git, adr_dir=ADR_DIR)


def missing(record, plan=PLAN, git=GIT):
    return "\n".join(judge(record, plan, git)["missing"])


def failed(record, plan=PLAN, git=GIT):
    return [g["name"] for g in judge(record, plan, git)["gates"] if g["status"] == "fail"]


class CompleteTest(unittest.TestCase):
    def test_plan_without_adr_is_complete(self):
        result = judge(record_for(PLAN))
        self.assertEqual(result["missing"], [])
        self.assertEqual(result["status"], "complete")
        self.assertEqual([g["name"] for g in result["gates"]], ["plan", "tree", "issue", "adr", "review"])

    def test_plan_with_adr_is_complete(self):
        self.assertEqual(missing(adr_record(), ADR_PLAN), "")


class PlanGateTest(unittest.TestCase):
    def test_plan_changed_after_approval(self):
        changed = copy.deepcopy(PLAN)
        changed["request"]["text"] = "승인 뒤 바뀐 요청"
        self.assertIn("contract_id 불일치", missing(record_for(PLAN), changed))
        self.assertEqual(failed(record_for(PLAN), changed), ["plan"])

    def test_plan_no_longer_passes_harness_1(self):
        broken = copy.deepcopy(PLAN)
        broken["spec"]["type"] = "epic"
        self.assertIn("plan gate hold", missing(record_for(broken), broken))

    def test_malformed_plan_stops_after_plan_gate(self):
        result = judge(record_for(PLAN), {"request": []})
        self.assertEqual(result["status"], "incomplete")
        self.assertIn("planning.json 형태 오류", "\n".join(result["missing"]))
        self.assertEqual([g["name"] for g in result["gates"]], ["plan", "tree"])


class TreeGateTest(unittest.TestCase):
    def test_head_must_match(self):
        self.assertIn("head 불일치", missing(record_for(PLAN, head="b" * 40)))

    def test_unknown_head_on_both_sides(self):
        self.assertIn("head 불일치", missing(record_for(PLAN, head=""), git=GitState(head="", clean=True)))

    def test_dirty_tree(self):
        self.assertIn("커밋되지 않은 변경", missing(record_for(PLAN), git=GitState(head=HEAD, clean=False)))

    def test_unknown_head(self):
        self.assertIn("head 불일치", missing(record_for(PLAN), git=GitState(head="", clean=True)))


class IssueGateTest(unittest.TestCase):
    def test_zero_allowed_when_plan_authorizes_issue_creation(self):
        plan = copy.deepcopy(PLAN)
        plan["request"].update(mode="create", publish_authorized=True)
        plan["issue"]["assignees"] = ["NCSUAL"]
        self.assertEqual(missing(record_for(plan, issue_number=0), plan), "")

    def test_zero_without_authorization(self):
        self.assertIn("생성 허가", missing(record_for(PLAN, issue_number=0)))

    def test_zero_with_adr_needs_issue_first(self):
        self.assertIn("ADR 작성 전에 Issue", missing(adr_record(issue_number=0), ADR_PLAN))

    def test_negative_or_bool(self):
        self.assertIn("0 이상의 정수", missing(record_for(PLAN, issue_number=-1)))
        self.assertIn("0 이상의 정수", missing(record_for(PLAN, issue_number=True)))



class AdrGateTest(unittest.TestCase):
    def test_required_adr_missing(self):
        self.assertIn("omnibus-adr-writer 미실행", missing(adr_record(**{"adr.path": ""}), ADR_PLAN))

    def test_adr_recorded_when_not_needed(self):
        self.assertIn("ADR 이 필요 없는", missing(record_for(PLAN, **{"adr.path": "docs/adr/1-x.md"})))

    def test_adr_file_name_must_follow_plan_and_issue(self):
        self.assertIn("파일 이름이 플랜과 다름", missing(adr_record(issue_number=999), ADR_PLAN))

    def test_adr_file_must_exist(self):
        plan = copy.deepcopy(ADR_PLAN)
        plan["adr"]["path"] = "docs/adr/{ISSUE_NUMBER}-missing-file.md"
        record = record_for(plan, **{"adr.path": str(ADR_DIR / "321-missing-file.md")})
        self.assertIn("ADR 파일 없음", missing(record, plan))

    def test_adr_must_pass_validate_adr(self):
        with tempfile.TemporaryDirectory() as tmp:
            adr_dir = Path(tmp) / "sample_adr"
            adr_dir.mkdir(parents=True)
            text = (ADR_DIR / "321-reward-purchase-type.md").read_text(encoding="utf-8")
            target = adr_dir / "321-reward-purchase-type.md"
            target.write_text(text.replace("### 부정", "### 기타"), encoding="utf-8")
            result = completion.validate(adr_record(**{"adr.path": str(target)}), ADR_PLAN, GIT, adr_dir=adr_dir)
            self.assertIn("validate_adr hold", "\n".join(result["missing"]))

    def test_adr_status_must_be_proposed_or_accepted(self):
        with tempfile.TemporaryDirectory() as tmp:
            adr_dir = Path(tmp) / "sample_adr"
            adr_dir.mkdir(parents=True)
            text = (ADR_DIR / "321-reward-purchase-type.md").read_text(encoding="utf-8")
            target = adr_dir / "321-reward-purchase-type.md"
            target.write_text(text.replace("| 상태 | Proposed |", "| 상태 | Deprecated |"), encoding="utf-8")
            result = completion.validate(adr_record(**{"adr.path": str(target)}), ADR_PLAN, GIT, adr_dir=adr_dir)
            self.assertIn("ADR 상태가", "\n".join(result["missing"]))


class ReviewGateTest(unittest.TestCase):
    def test_reviewer_must_be_the_agent(self):
        self.assertIn("리뷰 기록 없음", missing(record_for(PLAN, **{"review.agent": ""})))

    def test_review_must_be_on_current_head(self):
        self.assertIn("다시 리뷰해야 함", missing(record_for(PLAN, **{"review.head": "c" * 40})))

    def test_review_must_use_same_contract(self):
        self.assertIn("다른 계약", missing(record_for(PLAN, **{"review.contract_id": "000000000000"})))

    def test_unresolved_critical(self):
        critical = [{"location": "A.java:1", "summary": "권한 검증 누락", "resolved": False}]
        self.assertIn("해결되지 않은 Critical", missing(record_for(PLAN, **{"review.critical": critical})))
        critical[0]["resolved"] = True
        self.assertEqual(missing(record_for(PLAN, **{"review.critical": critical})), "")

    def test_every_requirement_needs_implementation_and_test(self):
        self.assertIn("FR-002 의 구현·테스트 대응", missing(record_for(PLAN, **{"review.requirements":
                                                                         [{"id": "FR-001", "implementation": IMPL,
                                                                           "test": TEST}]})))
        self.assertIn("test 위치가 비었음", missing(record_for(PLAN, **{"review.requirements.0.test": ""})))
        self.assertIn("찾을 수 없음", missing(record_for(PLAN, **{"review.requirements.0.test": "nope/X.java"})))

    def test_duplicate_requirement(self):
        record = record_for(PLAN)
        record["review"]["requirements"].append(dict(record["review"]["requirements"][0]))
        self.assertIn("FR-001 의 구현·테스트 대응이 한 번", missing(record))

    def test_only_literal_true_resolves_critical(self):
        critical = [{"location": "A.java:1", "summary": "권한 검증 누락", "resolved": "yes"}]
        self.assertIn("해결되지 않은 Critical", missing(record_for(PLAN, **{"review.critical": critical})))

    def test_unknown_requirement(self):
        record = record_for(PLAN)
        record["review"]["requirements"].append({"id": "FR-099", "implementation": IMPL, "test": TEST})
        self.assertIn("플랜에 없는 요구사항 'FR-099'", missing(record))

    def test_coverage_all_eight_once(self):
        record = record_for(PLAN)
        record["review"]["coverage"] = record["review"]["coverage"][1:]
        self.assertIn("'smaller-verification' 를 한 번", missing(record))

    def test_coverage_unknown_status_gap_and_note(self):
        self.assertIn("중 하나", missing(record_for(PLAN, **{"review.coverage.0.status": "clear"})))
        self.assertIn("na 이면 note", missing(record_for(PLAN, **{"review.coverage.0.status": "na"})))
        text = missing(record_for(PLAN, **{"review.coverage.1.status": "gap", "review.coverage.1.note": "재시도 없음"}))
        self.assertIn("구현에 빈틈", text)

    def test_coverage_unknown_item(self):
        record = record_for(PLAN)
        record["review"]["coverage"].append({"id": "vibes", "status": "ok", "note": ""})
        self.assertIn("알 수 없는 항목 'vibes'", missing(record))


class LightweightCompletionTest(unittest.TestCase):
    LIGHT = json.loads((HARNESS / "templates" / "planning.lightweight.json").read_text(encoding="utf-8"))

    def test_review_coverage_is_not_required(self):
        record = record_for(self.LIGHT, **{"review.coverage": []})
        self.assertEqual(missing(record, self.LIGHT), "")

    def test_requirements_mapping_still_required(self):
        record = record_for(self.LIGHT, **{"review.requirements": []})
        self.assertIn("FR-001 의 구현·테스트 대응", missing(record, self.LIGHT))


class ShapeTest(unittest.TestCase):
    def test_template_shape_is_valid(self):
        template = json.loads((HARNESS / "templates" / "completion.json").read_text(encoding="utf-8"))
        self.assertEqual(completion.check_completion_shape(template), [])

    def test_wrong_shapes(self):
        self.assertTrue(completion.check_completion_shape([]))
        record = record_for(PLAN)
        del record["review"]
        self.assertIn("review: 없음", completion.check_completion_shape(record))
        self.assertIn("issue_number: int 이어야 함",
                      completion.check_completion_shape(record_for(PLAN, issue_number=True)))
        self.assertIn("review.critical[0].resolved: bool 이어야 함", completion.check_completion_shape(
            record_for(PLAN, **{"review.critical": [{"location": "", "summary": "", "resolved": "yes"}]})))

    def test_every_field_with_wrong_type_never_crashes(self):
        base = adr_record()

        def paths(node, path=()):
            if path:
                yield path
            children = node.items() if isinstance(node, dict) else enumerate(node) if isinstance(node, list) else []
            for key, child in children:
                yield from paths(child, path + (key,))

        for path in list(paths(base)):
            for bad in (None, 1, "", [], {}, True, [None], KeyError):
                record = copy.deepcopy(base)
                node = record
                for key in path[:-1]:
                    node = node[key]
                if bad is KeyError:
                    node.pop(path[-1])
                else:
                    node[path[-1]] = bad
                with self.subTest(path=path, bad=bad):
                    if not completion.check_completion_shape(record):
                        judge(record, ADR_PLAN)


class CliTest(unittest.TestCase):
    SCRIPT = HARNESS / "scripts" / "ship_gate.py"

    def run_cli(self, *args):
        return subprocess.run([sys.executable, str(self.SCRIPT), *map(str, args)], capture_output=True,
                              text=True, encoding="utf-8")

    def write(self, content):
        with tempfile.NamedTemporaryFile("w", suffix=".json", delete=False, encoding="utf-8") as f:
            f.write(content)
        self.addCleanup(Path(f.name).unlink)
        return f.name

    def test_input_errors_exit_2(self):
        self.assertEqual(self.run_cli().returncode, 2)
        self.assertEqual(self.run_cli(self.write("{bad")).returncode, 2)
        self.assertEqual(self.run_cli(self.write("[]")).returncode, 2)
        record = record_for(PLAN, planning="no/such/planning.json")
        self.assertEqual(self.run_cli(self.write(json.dumps(record))).returncode, 2)

    def test_real_repository_state_is_judged(self):
        plan_file = self.write(json.dumps(PLAN, ensure_ascii=False))
        result = self.run_cli(self.write(json.dumps(record_for(PLAN, planning=plan_file), ensure_ascii=False)))
        self.assertEqual(result.returncode, 1)  # 가짜 HEAD 이므로 incomplete
        self.assertIn("head 불일치", json.loads(result.stdout)["missing"][0])


if __name__ == "__main__":
    unittest.main()
