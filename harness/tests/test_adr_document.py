"""checks.adr_document 판정 규칙 테스트. 실행: python -m unittest discover -s harness/tests -v"""
import copy
import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

HARNESS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HARNESS))

from checks import adr_document, config  # noqa: E402

FIXTURES = HARNESS / "tests" / "fixtures"
ADR_PATH = FIXTURES / "sample_adr" / "321-reward-purchase-type.md"  # 테스트용 표본. 실제 ADR 은 <저장소>/docs/adr
ADR = ADR_PATH.read_text(encoding="utf-8")
PLAN = json.loads((FIXTURES / "planning_adr.json").read_text(encoding="utf-8"))
TEMPLATE = (HARNESS / "templates" / "adr.md").read_text(encoding="utf-8")


def check(text=ADR, path=ADR_PATH, plan=None, new=True):
    return adr_document.validate(path, text, plan, new, adr_dir=ADR_PATH.parent)


def missing(text=ADR, **kw):
    return "\n".join(check(text, **kw)["missing"])


class DocumentTest(unittest.TestCase):
    def test_fixture_passes_with_planning(self):
        result = check(plan=copy.deepcopy(PLAN))
        self.assertEqual(result["missing"], [])
        self.assertEqual(result["issue_number"], "321")

    def test_unfilled_template_holds_on_placeholders(self):
        text = TEMPLATE.replace("{ISSUE_NUMBER}", "321")
        self.assertIn("자리표시자가 남아 있음", missing(text))

    def test_file_name_and_location(self):
        adr_dir = ADR_PATH.parent
        for bad in (adr_dir / "reward.md", adr_dir / "321_Reward.md", FIXTURES / "321-reward.md"):
            with self.subTest(path=bad):
                self.assertIn("<Issue 번호>-<kebab-slug>.md 에 있어야 함", missing(path=bad))

    def test_cli_default_dir_is_repository_docs_adr(self):
        self.assertEqual(config.ADR_DIR, config.ROOT / "docs" / "adr")
        self.assertIn("에 있어야 함", "\n".join(adr_document.validate(ADR_PATH, ADR, new=True)["missing"]))

    def test_title_number_must_match_file(self):
        self.assertIn("# ADR-321:", missing(ADR.replace("# ADR-321:", "# ADR-999:")))

    def test_related_issue_must_match_file(self):
        self.assertIn("#321", missing(ADR.replace("| 관련 Issue | #321 |", "| 관련 Issue | #1 |")))

    def test_new_adr_must_be_proposed(self):
        self.assertIn("Proposed", missing(ADR.replace("| 상태 | Proposed |", "| 상태 | Accepted |")))
        self.assertEqual(missing(ADR.replace("| 상태 | Proposed |", "| 상태 | Accepted |"), new=False), "")

    def test_unknown_status(self):
        self.assertIn("상태는", missing(ADR.replace("| 상태 | Proposed |", "| 상태 | Draft |"), new=False))

    def test_date_format(self):
        self.assertIn("YYYY-MM-DD", missing(ADR.replace("| 작성일 | 2026-10-03 |", "| 작성일 | 10/03 |")))

    def test_empty_metadata(self):
        self.assertIn("'결정권자' 가 비었음", missing(ADR.replace("| 결정권자 | NCSUAL |", "| 결정권자 |  |")))

    def test_sections_order_and_names(self):
        swapped = ADR.replace("## 1. 배경 (Context)", "## TMP").replace(
            "## 2. 문제 정의 (Problem Statement)", "## 1. 배경 (Context)").replace(
            "## TMP", "## 2. 문제 정의 (Problem Statement)")
        self.assertIn("순서와 이름", missing(swapped))
        self.assertIn("순서와 이름", missing(ADR.replace("## 9. 관련 결정 (Related Decisions)\n\n- 없음\n\n", "")))

    def test_empty_section(self):
        text = ADR.replace("보상형 광고 시청 결과를 어떤 유료 기능에 소비할지 서버가 어떻게 구분할 것인가?\n", "")
        self.assertIn("'2. 문제 정의 (Problem Statement)': 비었음", missing(text))

    def test_two_options_required(self):
        start = ADR.index("### 대안 2")
        end = ADR.index("## 5. 결정")
        self.assertIn("2개 이상", missing(ADR[:start] + ADR[end:]))

    def test_option_fields_required(self):
        self.assertIn("'- 단점:' 가 비었음", missing(ADR.replace("- 단점: 기능마다 콘솔 설정이 필요하다", "- 단점:")))

    def test_implementation_fields_required(self):
        text = ADR.replace("- 재논의 조건: 유료 기능이 10종을 넘거나 기능별 검증 규칙이 달라질 때", "- 재논의 조건:")
        self.assertIn("'- 재논의 조건:' 가 비었음", missing(text))

    def test_consequences_need_positive_and_negative(self):
        self.assertIn("### 부정", missing(ADR.replace("### 부정", "### 기타")))

    def test_risk_and_history_tables_need_rows(self):
        risk = "| 알 수 없는 purchase_type | 중간 | 중간 | 서명 검증 후 enum 매핑 실패 시 거부 |\n"
        self.assertIn("위험이 한 줄 이상", missing(ADR.replace(risk, "")))
        self.assertIn("최초 작성 행", missing(ADR.replace("| 2026-10-03 | Proposed | 최초 작성 | NCSUAL |\n", "")))

    def test_braces_inside_code_are_not_placeholders(self):
        text = ADR.replace("- 이행: app-service 의 ad 도메인", "- 이행: `umonaz.omnibus.{feature}` 패키지")
        self.assertEqual(missing(text), "")


class RobustnessTest(unittest.TestCase):
    def test_damaged_documents_never_crash(self):
        """줄을 지우거나 엉뚱한 줄로 바꿔도 예외 없이 hold 또는 pass 를 낸다."""
        lines = ADR.splitlines()
        for i in range(len(lines)):
            for replacement in ([], [""], ["|"], ["| 상태 |"], ["### "], ["## "], ["- 출처:"], ["{x}"]):
                with self.subTest(line=i, replacement=replacement):
                    check("\n".join(lines[:i] + replacement + lines[i + 1:]), plan=copy.deepcopy(PLAN))


class PlanningMatchTest(unittest.TestCase):
    def plan(self, **adr):
        p = copy.deepcopy(PLAN)
        p["adr"].update(adr)
        return p

    def test_adr_not_required_in_planning(self):
        self.assertIn("required 가 true 가 아닌데", missing(plan=self.plan(required=False)))

    def test_path_must_match_planning(self):
        self.assertIn("adr.path 와 다름", missing(plan=self.plan(path="docs/adr/{ISSUE_NUMBER}-other-slug.md")))

    def test_decision_must_appear(self):
        self.assertIn("adr.decision", missing(plan=self.plan(decision="기능별 별도 콜백 URL 로 간다")))

    def test_alternatives_and_sources_must_appear(self):
        alts = [{"name": "기능별 별도 콜백 URL", "source": "#999"}, {"name": "새 대안", "source": "#315"}]
        text = missing(plan=self.plan(alternatives=alts))
        self.assertIn("출처 '#999'", text)
        self.assertIn("대안 '새 대안'", text)

    def test_invented_option_is_rejected(self):
        extra = "### 대안 3 — 지어낸 대안\n\n- 출처: #315\n- 장점: a\n- 단점: b\n- 비용·위험: c\n\n## 5. 결정"
        self.assertIn("planning.json 에 없는 대안", missing(ADR.replace("## 5. 결정", extra, 1), plan=self.plan()))

    def test_invalid_planning_adr_block_is_reported(self):
        self.assertIn("planning: adr.alternatives", missing(plan=self.plan(alternatives=[])))

    def test_malformed_planning_shape(self):
        p = copy.deepcopy(PLAN)
        p["adr"] = []
        self.assertIn("planning: adr: 객체여야 함", missing(plan=p))


class CliTest(unittest.TestCase):
    SCRIPT = HARNESS / "scripts" / "validate_adr.py"

    def run_cli(self, *args):
        return subprocess.run([sys.executable, str(self.SCRIPT), *map(str, args)], capture_output=True,
                              text=True, encoding="utf-8")

    def test_exit_codes(self):
        plan = FIXTURES / "planning_adr.json"
        self.assertEqual(self.run_cli(ADR_PATH, "--planning", plan, "--new").returncode, 1)  # docs/adr 밖
        self.assertEqual(self.run_cli(HARNESS / "templates" / "adr.md").returncode, 1)
        self.assertEqual(self.run_cli("docs/adr/0-missing.md").returncode, 2)
        self.assertEqual(self.run_cli(ADR_PATH, "--planning").returncode, 2)
        self.assertEqual(self.run_cli().returncode, 2)

    def test_broken_planning_json(self):
        with tempfile.NamedTemporaryFile("w", suffix=".json", delete=False, encoding="utf-8") as f:
            f.write("{oops")
        self.addCleanup(Path(f.name).unlink)
        self.assertEqual(self.run_cli(ADR_PATH, "--planning", f.name).returncode, 2)

    def test_planning_fixture_itself_passes_planning_validator(self):
        script = HARNESS / "scripts" / "plan_gate.py"
        result = subprocess.run([sys.executable, str(script), str(FIXTURES / "planning_adr.json")],
                                capture_output=True, text=True, encoding="utf-8")
        self.assertEqual(result.returncode, 0, result.stdout)


if __name__ == "__main__":
    unittest.main()
