"""checks.planning · checks.schema 판정 규칙 테스트. 실행: python -m unittest discover -s harness/tests -v"""
import copy
import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

HARNESS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HARNESS))

from checks import config, planning, schema  # noqa: E402

TEMPLATE = json.loads((HARNESS / "templates" / "planning.json").read_text(encoding="utf-8"))


def plan(**patches):
    """템플릿을 복사하고 'spec.type' 같은 점 경로로 값을 바꾼다."""
    p = copy.deepcopy(TEMPLATE)
    for dotted, value in patches.items():
        *parents, last = dotted.split(".")
        node = p
        for key in parents:
            node = node[int(key)] if isinstance(node, list) else node[key]
        if isinstance(node, list):
            node[int(last)] = value
        else:
            node[last] = value
    return p


def with_adr(adr):
    """ADR 이 필요한 플랜: 팀이 검토한 대안이 인터뷰로 확인된 상태."""
    return plan(adr=adr, **{"interview.alternatives_confirmed": True})


def missing(p):
    return "\n".join(planning.validate(p)["missing"])


class TemplateTest(unittest.TestCase):
    def test_template_passes_as_draft(self):
        result = planning.validate(plan())
        self.assertEqual(result["status"], "pass", result["missing"])
        self.assertEqual(result["requested_action"], "render_draft")
        self.assertFalse(result["remote_write_authorized"])

    def test_body_uses_issue_template_sections_in_order(self):
        body = planning.validate(plan())["issue"]["body"]
        headings = [line for line in body.splitlines() if line.startswith("## ")]
        self.assertEqual(headings, ["## 어떤 기능인가요?", "## 작업 상세 내용", "## 주요 작업 범위",
                                    "## 완료 기준(AC)", "## 참고/메모"])

    def test_contract_id_is_stable_and_content_sensitive(self):
        self.assertEqual(planning.validate(plan())["contract_id"], planning.validate(plan())["contract_id"])
        self.assertNotEqual(planning.validate(plan())["contract_id"],
                            planning.validate(plan(**{"request.text": "다른 요청"}))["contract_id"])


class RequestTest(unittest.TestCase):
    def test_mode_must_be_draft_or_create(self):
        self.assertIn("request.mode", missing(plan(**{"request.mode": "publish"})))

    def test_text_required(self):
        self.assertIn("request.text", missing(plan(**{"request.text": ""})))


class ChainTest(unittest.TestCase):
    def test_must_start_from_claude_md_into_intake(self):
        self.assertIn("CLAUDE.md → omnibus-issue-intake", missing(plan(**{"chain.0.from": "README.md"})))

    def test_step_must_come_from_previously_called_skill(self):
        self.assertIn("앞 단계에서 호출된 스킬이 아님", missing(plan(**{"chain.2.from": "omnibus-adr-decision"})))

    def test_unknown_skill_is_rejected(self):
        self.assertIn("SKILL.md 없음", missing(plan(**{"chain.3.skill": "no-such-skill"})))

    def test_required_skills_must_be_called(self):
        p = plan()
        p["chain"] = [s for s in p["chain"] if s["skill"] != "omnibus-adr-decision"]
        for i, step in enumerate(p["chain"]):
            step["step"] = i + 1
        self.assertIn("omnibus-adr-decision 단계 없음", missing(p))

    def test_edge_must_be_declared_in_source_document(self):
        # omnibus-research 는 앞 단계에서 호출됐지만 그 SKILL.md 는 exception-handling 을 부르지 않는다
        self.assertIn("omnibus-research 문서에 exception-handling 연결이 선언되어 있지 않음",
                      missing(plan(**{"chain.4.from": "omnibus-research"})))

    def test_template_edges_are_all_declared(self):
        self.assertNotIn("연결이 선언되어 있지 않음", missing(plan()))

    def test_purpose_required(self):
        self.assertIn("chain[2].purpose", missing(plan(**{"chain.2.purpose": ""})))

    def test_step_numbers_are_sequential(self):
        self.assertIn("2 이어야 함", missing(plan(**{"chain.1.step": 9})))


class ResearchTest(unittest.TestCase):
    def test_source_must_exist_in_repo(self):
        self.assertIn("찾을 수 없음", missing(plan(**{"research.facts.0.source": "nope/Missing.java"})))

    def test_source_may_carry_line_number(self):
        self.assertEqual(missing(plan(**{"research.facts.0.source": "CLAUDE.md:3"})), "")

    def test_source_outside_repo_is_rejected(self):
        self.assertIn("찾을 수 없음", missing(plan(**{"research.facts.0.source": ".."})))

    def test_issue_ref_and_real_commit_are_accepted(self):
        head = subprocess.run(["git", "-C", str(config.ROOT), "rev-parse", "--short", "HEAD"],
                              capture_output=True, text=True).stdout.strip()
        self.assertEqual(missing(plan(**{"research.facts.0.source": "#309", "research.facts.1.source": head})), "")

    def test_context7_source_is_accepted(self):
        self.assertEqual(missing(plan(**{"research.facts.0.source": "context7:/spring-projects/spring-boot"})), "")

    def test_malformed_context7_source_is_rejected(self):
        for bad in ("context7:", "context7: 스프링 문서에서 봤음"):
            with self.subTest(bad=bad):
                self.assertIn("찾을 수 없음", missing(plan(**{"research.facts.0.source": bad})))

    def test_fake_commit_is_rejected(self):
        self.assertIn("찾을 수 없음", missing(plan(**{"research.facts.0.source": "deadbeef"})))

    def test_no_facts_holds(self):
        self.assertIn("근거가 하나도 없음", missing(plan(**{"research.facts": []})))

    def test_open_decision_holds(self):
        self.assertIn("미결정", missing(plan(**{"research.decisions.0.status": "open"})))

    def test_duplicate_issue_holds(self):
        self.assertIn("중복 의심", missing(plan(**{"research.duplicates": ["#301"]})))


class SpecTest(unittest.TestCase):
    def test_unknown_type(self):
        self.assertIn("spec.type", missing(plan(**{"spec.type": "epic"})))

    def test_p1_story_required(self):
        self.assertIn("P1 스토리가 없음", missing(plan(**{"spec.stories.0.priority": "P2"})))

    def test_given_when_then_required(self):
        self.assertIn("Given/When/Then", missing(plan(**{"spec.stories.0.acceptance.0.then": ""})))

    def test_requirement_id_format_and_uniqueness(self):
        self.assertIn("FR-NNN 형식이 아님", missing(plan(**{"spec.requirements.0.id": "FR-1"})))
        self.assertIn("id 중복", missing(plan(**{"spec.requirements.1.id": "FR-001"})))

    def test_success_criteria_required(self):
        self.assertIn("spec.success_criteria: 하나 이상 필요", missing(plan(**{"spec.success_criteria": []})))

    def test_needs_clarification_limit_and_hold(self):
        self.assertIn("미해결", missing(plan(**{"spec.needs_clarification": ["인증 방식?"]})))
        self.assertIn("최대 3개", missing(plan(**{"spec.needs_clarification": ["a", "b", "c", "d"]})))

    def test_scope_required(self):
        self.assertIn("spec.scope", missing(plan(**{"spec.scope": []})))


class ClarifyTest(unittest.TestCase):
    def test_skipped_needs_reason(self):
        self.assertIn("reason", missing(plan(**{"clarify.status": "skipped", "clarify.reason": ""})))

    def test_skipped_with_reason_passes(self):
        self.assertEqual(missing(plan(**{"clarify.status": "skipped", "clarify.reason": "근거 충분",
                                         "clarify.questions": []})), "")

    def test_completed_needs_answers(self):
        self.assertIn("모든 질문에 답", missing(plan(**{"clarify.questions.0.a": ""})))

    def test_unknown_status(self):
        self.assertIn("clarify.status", missing(plan(**{"clarify.status": "partial"})))

    def test_question_limit(self):
        qs = [{"q": f"q{i}", "a": "a"} for i in range(6)]
        self.assertIn("최대 5개", missing(plan(**{"clarify.questions": qs})))


class CoverageTest(unittest.TestCase):
    def test_all_eight_items_required_once(self):
        p = plan()
        p["clarify"]["coverage"] = p["clarify"]["coverage"][1:]
        self.assertIn("'smaller-verification' 를 한 번 판정해야 함", missing(p))
        p = plan()
        p["clarify"]["coverage"].append(dict(p["clarify"]["coverage"][0]))
        self.assertIn("'smaller-verification' 를 한 번 판정해야 함", missing(p))

    def test_unknown_item(self):
        p = plan()
        p["clarify"]["coverage"].append({"id": "vibes", "status": "clear", "note": ""})
        self.assertIn("알 수 없는 항목 'vibes'", missing(p))

    def test_status_values(self):
        self.assertIn(".status:", missing(plan(**{"clarify.coverage.0.status": "ok"})))

    def test_na_needs_note(self):
        self.assertIn("na 이면 note 필수", missing(plan(**{"clarify.coverage.4.note": ""})))

    def test_gap_holds_even_with_note(self):
        text = missing(plan(**{"clarify.coverage.1.status": "gap", "clarify.coverage.1.note": "재시도 흐름 없음"}))
        self.assertIn("빈틈", text)
        self.assertIn("재시도 흐름 없음", text)

    def test_gap_without_note(self):
        self.assertIn("gap 이면 note 필수", missing(plan(**{"clarify.coverage.1.status": "gap"})))


class InterviewTest(unittest.TestCase):
    def test_skipped_needs_reason_and_no_open_decisions(self):
        text = missing(plan(**{"interview.status": "skipped", "interview.questions": []}))
        self.assertIn("reason", text)
        self.assertIn("research.decisions 가 있으면", text)

    def test_skipped_with_sourced_reason_passes(self):
        self.assertEqual(missing(plan(**{"interview.status": "skipped", "interview.reason": "결정 정보 모두 출처 확인",
                                         "interview.questions": [], "research.decisions": []})), "")

    def test_completed_requires_follow_up_round(self):
        self.assertIn("follow_up", missing(plan(**{"interview.questions.1.follow_up": False})))

    def test_completed_requires_questions_and_answers(self):
        self.assertIn("질문이 하나 이상", missing(plan(**{"interview.questions": []})))
        self.assertIn("질문과 답이 모두", missing(plan(**{"interview.questions.0.a": ""})))

    def test_topic_must_be_known(self):
        self.assertIn(".topic", missing(plan(**{"interview.questions.0.topic": "misc"})))

    def test_unknown_status(self):
        self.assertIn("interview.status", missing(plan(**{"interview.status": "partial"})))

    def test_alternatives_confirmed_required(self):
        p = plan()
        del p["interview"]["alternatives_confirmed"]
        self.assertIn("alternatives_confirmed", missing(p))

    def test_adr_requires_confirmed_alternatives(self):
        self.assertIn("ADR 을 만들지 않음", missing(plan(adr=dict(AdrTest.REQUIRED))))

    def test_completed_interview_must_be_in_chain(self):
        p = plan()
        p["chain"] = [s for s in p["chain"] if s["skill"] != "omnibus-decision-interview"]
        for i, step in enumerate(p["chain"]):
            step["step"] = i + 1
        self.assertIn("omnibus-decision-interview 단계 없음", missing(p))

    def test_interview_is_rendered_in_memo(self):
        body = planning.validate(plan())["issue"]["body"]
        self.assertIn("### 결정 인터뷰", body)
        self.assertIn("[flows] 차단을 해제한 직후 다시 붙이는 요청은 허용하나? → 허용한다", body)


class AdrTest(unittest.TestCase):
    REQUIRED = {"required": True, "reason": "이후 기능이 따른다", "context": "c", "decision": "d",
                "consequences": "e", "path": "docs/adr/{ISSUE_NUMBER}-reward-type.md",
                "alternatives": [{"name": "A", "source": "#315"}, {"name": "B", "source": "#315"}]}

    def test_not_required_needs_reason(self):
        self.assertIn("reason", missing(plan(**{"adr.reason": ""})))

    def test_required_complete_passes_and_is_rendered(self):
        result = planning.validate(with_adr(dict(self.REQUIRED)))
        self.assertEqual(result["missing"], [])
        self.assertIn("docs/adr/{ISSUE_NUMBER}-reward-type.md", result["issue"]["body"])

    def test_required_needs_two_sourced_alternatives(self):
        adr = dict(self.REQUIRED, alternatives=[{"name": "A", "source": "#315"}, {"name": "출처 없는 대안"}])
        self.assertIn("실제 대안 2개 이상", missing(with_adr(adr)))

    def test_path_format(self):
        self.assertIn("adr.path", missing(with_adr(dict(self.REQUIRED, path="docs/adr/Reward.md"))))
        self.assertEqual(missing(with_adr(dict(self.REQUIRED, path="docs/adr/321-reward-type.md"))), "")


class IssueAndPublishTest(unittest.TestCase):
    def test_title_prefix_and_labels_follow_type(self):
        text = missing(plan(**{"spec.type": "bug"}))
        self.assertIn("'[Bug] '", text)
        self.assertIn("🐛 bug 🐛", text)

    def test_title_needs_text_after_prefix(self):
        self.assertIn("issue.title", missing(plan(**{"issue.title": "[Feature] "})))

    def test_create_requires_assignee(self):
        self.assertIn("담당자 필수", missing(plan(**{"request.mode": "create"})))

    def test_create_without_permission_is_not_authorized(self):
        result = planning.validate(plan(**{"request.mode": "create", "issue.assignees": ["NCSUAL"]}))
        self.assertEqual((result["status"], result["requested_action"]), ("pass", "publish_issue"))
        self.assertFalse(result["remote_write_authorized"])

    def test_create_with_permission_is_authorized(self):
        result = planning.validate(plan(**{"request.mode": "create", "request.publish_authorized": True,
                                     "issue.assignees": ["NCSUAL"]}))
        self.assertTrue(result["remote_write_authorized"])

    def test_only_literal_true_authorizes(self):
        result = planning.validate(plan(**{"request.mode": "create", "request.publish_authorized": "yes",
                                     "issue.assignees": ["NCSUAL"]}))
        self.assertFalse(result["remote_write_authorized"])

    def test_draft_is_never_authorized(self):
        self.assertFalse(planning.validate(plan(**{"request.publish_authorized": True}))["remote_write_authorized"])

    def test_hold_is_never_authorized(self):
        result = planning.validate(plan(**{"request.mode": "create", "request.publish_authorized": True}))
        self.assertEqual(result["status"], "hold")
        self.assertFalse(result["remote_write_authorized"])
        self.assertNotIn("issue", result)


class AgentHandoffTest(unittest.TestCase):
    def names(self, p):
        return [a["name"] for a in planning.validate(p)["agents"]]

    def test_pass_without_adr_hands_off_to_reviewer_only(self):
        self.assertEqual(self.names(plan()), ["omnibus-code-reviewer"])

    def test_pass_with_adr_hands_off_to_writer_then_reviewer(self):
        self.assertEqual(self.names(with_adr(dict(AdrTest.REQUIRED))),
                         ["omnibus-adr-writer", "omnibus-code-reviewer"])

    def test_handoff_agents_are_defined(self):
        for agent in planning.validate(with_adr(dict(AdrTest.REQUIRED)))["agents"]:
            self.assertTrue(agent["defined"], agent["name"])

    def test_hold_has_no_handoff(self):
        self.assertNotIn("agents", planning.validate(plan(**{"spec.type": "epic"})))


LIGHT = json.loads((HARNESS / "templates" / "planning.lightweight.json").read_text(encoding="utf-8"))


def light(**patches):
    p = copy.deepcopy(LIGHT)
    for dotted, value in patches.items():
        *parents, last = dotted.split(".")
        node = p
        for key in parents:
            node = node[int(key)] if isinstance(node, list) else node[key]
        node[int(last) if isinstance(node, list) else last] = value
    return p


class LightweightTest(unittest.TestCase):
    def test_template_passes_with_reduced_contract(self):
        result = planning.validate(light())
        self.assertEqual((result["status"], result["tier"]), ("pass", "lightweight"))
        self.assertEqual([a["name"] for a in result["agents"]], ["omnibus-code-reviewer"])
        self.assertEqual(schema.check_shape(light()), [])

    def test_clarify_interview_adr_blocks_are_optional(self):
        for block in ("clarify", "interview", "adr"):
            self.assertNotIn(block, LIGHT)
        harnessed = {k: v for k, v in plan().items() if k != "clarify"}
        self.assertIn("clarify: 없음", schema.check_shape(harnessed))

    def test_only_bug_fix_chore(self):
        text = missing(light(**{"spec.type": "feature", "issue.title": "[Feature] x", "issue.labels": ["⭐ feature ⭐"]}))
        self.assertIn("lightweight 는", text)

    def test_scope_size_limit(self):
        self.assertIn("영향 범위는 3개 이하", missing(light(**{"spec.scope": ["app-service", "door", "postit", "room"]})))

    def test_schema_change_is_not_lightweight(self):
        self.assertIn("'domain-rdb' 변경(스키마)", missing(light(**{"spec.scope": ["app-service", "domain-rdb"]})))

    def test_reduced_chain_still_requires_research_and_conventions(self):
        p = light()
        p["chain"] = p["chain"][:2]
        self.assertIn("omnibus-github-conventions 단계 없음", missing(p))
        self.assertNotIn("omnibus-adr-decision", missing(p))

    def test_success_criteria_optional_but_checked_when_present(self):
        self.assertEqual(missing(light()), "")
        self.assertIn("SC-NNN 형식", missing(light(**{"spec.success_criteria": [{"id": "SC-1", "text": "x"}]})))

    def test_core_rules_still_apply(self):
        self.assertIn("P1 스토리가 없음", missing(light(**{"spec.stories.0.priority": "P2"})))
        self.assertIn("FR-NNN", missing(light(**{"spec.requirements.0.id": "FR-1"})))
        self.assertIn("찾을 수 없음", missing(light(**{"research.facts.0.source": "nope.java"})))
        self.assertIn("issue.labels", missing(light(**{"issue.labels": ["⭐ feature ⭐"]})))

    def test_body_renders_without_optional_blocks(self):
        body = planning.validate(light())["issue"]["body"]
        self.assertTrue(body.startswith("## 어떤 부분을 수정하시나요?"))
        self.assertNotIn("### ADR", body)

    def test_lightweight_still_requires_core_blocks(self):
        for block in ("request", "chain", "research", "spec", "issue"):
            p = light()
            del p[block]
            with self.subTest(block=block):
                self.assertIn(f"{block}: 없음", schema.check_shape(p))

    def test_tier_is_required_and_known(self):
        p = plan()
        del p["tier"]
        self.assertIn("tier:", schema.check_shape(p)[0])
        self.assertIn("tier:", schema.check_shape(plan(tier="medium"))[0])

    def test_lightweight_fields_with_wrong_types_never_crash(self):
        def paths(node, path=()):
            if path:
                yield path
            children = node.items() if isinstance(node, dict) else enumerate(node) if isinstance(node, list) else []
            for key, child in children:
                yield from paths(child, path + (key,))

        for path in list(paths(LIGHT)):
            for bad in (None, 1, "", [], {}, True, KeyError):
                p = copy.deepcopy(LIGHT)
                node = p
                for key in path[:-1]:
                    node = node[key]
                if bad is KeyError:
                    node.pop(path[-1])
                else:
                    node[path[-1]] = bad
                with self.subTest(path=path, bad=bad):
                    if not schema.check_shape(p):
                        planning.validate(p)


class ShapeTest(unittest.TestCase):
    def test_non_object_root(self):
        self.assertTrue(schema.check_shape([]))

    def test_wrong_types_are_reported_not_crashed(self):
        self.assertIn("chain: 배열이어야 함", schema.check_shape(plan(chain={})))
        self.assertIn("spec.edge_cases: 배열이어야 함", schema.check_shape(plan(**{"spec.edge_cases": "x"})))
        self.assertIn("spec.stories[0].acceptance[0]: 객체여야 함",
                      schema.check_shape(plan(**{"spec.stories.0.acceptance": ["x"]})))
        self.assertIn("issue: 객체여야 함", schema.check_shape(plan(issue=None)))

    def test_missing_block_and_scalar_types(self):
        p = plan()
        del p["clarify"]
        self.assertIn("clarify: 없음", schema.check_shape(p))
        self.assertIn("chain[0].skill: str 이어야 함", schema.check_shape(plan(**{"chain.0.skill": None})))
        self.assertIn("chain[0].step: int 이어야 함", schema.check_shape(plan(**{"chain.0.step": True})))
        self.assertIn("request.publish_authorized: bool 이어야 함",
                      schema.check_shape(plan(**{"request.publish_authorized": "true"})))

    def test_every_field_with_wrong_type_never_crashes(self):
        """모든 위치에 잘못된 값·삭제를 넣어도 예외 없이 invalid 또는 hold 가 된다."""
        base = with_adr(dict(AdrTest.REQUIRED))

        def paths(node, path=()):
            if path:
                yield path
            children = node.items() if isinstance(node, dict) else enumerate(node) if isinstance(node, list) else []
            for k, v in children:
                yield from paths(v, path + (k,))

        for path in list(paths(base)):
            for bad in (None, 1, "", [], {}, True, [None], {"a": 1}, KeyError):
                p = copy.deepcopy(base)
                node = p
                for key in path[:-1]:
                    node = node[key]
                if bad is KeyError:
                    node.pop(path[-1])
                else:
                    node[path[-1]] = bad
                with self.subTest(path=path, bad=bad):
                    if not schema.check_shape(p):
                        planning.validate(p)

    def test_template_shape_is_valid(self):
        self.assertEqual(schema.check_shape(plan()), [])


class CliTest(unittest.TestCase):
    SCRIPT = HARNESS / "scripts" / "plan_gate.py"

    def run_cli(self, *args):
        return subprocess.run([sys.executable, str(self.SCRIPT), *args], capture_output=True,
                              text=True, encoding="utf-8")

    def write(self, content):
        f = tempfile.NamedTemporaryFile("w", suffix=".json", delete=False, encoding="utf-8")
        f.write(content)
        f.close()
        self.addCleanup(Path(f.name).unlink)
        return f.name

    def test_exit_codes(self):
        self.assertEqual(self.run_cli(str(HARNESS / "templates" / "planning.json")).returncode, 0)
        self.assertEqual(self.run_cli(self.write(json.dumps(plan(**{"spec.type": "epic"})))).returncode, 1)
        self.assertEqual(self.run_cli(self.write("{not json")).returncode, 2)
        self.assertEqual(self.run_cli(self.write("[]")).returncode, 2)
        self.assertEqual(self.run_cli().returncode, 2)

    def test_output_is_json_with_korean_intact(self):
        out = json.loads(self.run_cli(str(HARNESS / "templates" / "planning.json")).stdout)
        self.assertIn("포스트잇", out["issue"]["title"])


if __name__ == "__main__":
    unittest.main()
