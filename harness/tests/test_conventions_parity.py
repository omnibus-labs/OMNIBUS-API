"""정본 일치 테스트 — 같은 규칙이 스킬 문서와 checks/config.py 두 곳에 있으면, 한쪽만 고쳤을 때 여기서 실패한다."""
import re
import sys
import unittest
from pathlib import Path

HARNESS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HARNESS))

from checks import config  # noqa: E402


def skill(name):
    return (config.SKILLS / name / "SKILL.md").read_text(encoding="utf-8")


def issue_table():
    """omnibus-github-conventions 의 Issue 표: 유형 → (제목 접두어, 라벨, 첫 섹션 헤딩)."""
    rows = {}
    section = skill("omnibus-github-conventions").split("## Issue", 1)[1].split("\n## ", 1)[0]
    for line in section.splitlines():
        cells = [c.strip() for c in line.strip().strip("|").split("|")]
        if len(cells) == 4 and cells[0] in config.ISSUE_TYPES:
            prefix = cells[1].strip("`")
            labels = re.findall(r"`([^`]+)`", cells[2])
            heading = cells[3].split(" → ")[0]
            rows[cells[0]] = (prefix, labels, heading)
    return rows


class ConventionsParityTest(unittest.TestCase):
    def test_issue_types_prefixes_labels_headings(self):
        self.assertEqual(issue_table(), config.ISSUE_TYPES)

    def test_issue_templates_use_the_same_labels_and_prefixes(self):
        for kind, (prefix, labels, heading) in config.ISSUE_TYPES.items():
            template = (config.ROOT / ".github" / "ISSUE_TEMPLATE" / f"{kind}-template.md").read_text(encoding="utf-8")
            with self.subTest(kind=kind):
                self.assertIn(f'title: "{prefix.strip()}', template)
                self.assertIn(heading, template)  # chore 템플릿은 첫 질문을 헤딩 없이 쓴다
                for label in labels:
                    self.assertIn(label.split()[1], template)  # 템플릿 frontmatter 는 이모지를 \U 로 적는다

    def test_clarify_coverage_ids(self):
        ids = re.findall(r"^\s+- `([a-z-]+)`:", skill("omnibus-issue-intake"), flags=re.MULTILINE)
        self.assertEqual(tuple(ids), config.CLARIFY_COVERAGE)

    def test_interview_topics(self):
        topics = re.findall(r"^\d+\. `([a-z-]+)` —", skill("omnibus-decision-interview"), flags=re.MULTILINE)
        self.assertEqual(tuple(topics), config.INTERVIEW_TOPICS)

    def test_commit_types_exist_in_git_commit_skill(self):
        types = set(re.findall(r"^\| `([a-z]+)` \|", skill("git-commit"), flags=re.MULTILINE))
        self.assertLessEqual(set(config.COMMIT_TYPES.values()), types)

    def test_lightweight_rules_are_stated_in_intake(self):
        text = skill("omnibus-issue-intake")
        for kind in config.LIGHT_TYPES:
            self.assertIn(kind, text)
        self.assertIn(f"{config.LIGHT_MAX_SCOPE}개 이하", text)
        for blocked in config.LIGHT_BLOCKED_SCOPE:
            self.assertIn(blocked, text)


if __name__ == "__main__":
    unittest.main()
