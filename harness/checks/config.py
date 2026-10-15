"""저장소 경로와 규약 값. 규약이 바뀌면 이 파일과 해당 스킬만 고친다."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SKILLS = ROOT / ".claude" / "skills"
AGENTS = ROOT / ".claude" / "agents"
ADR_DIR = ROOT / "docs" / "adr"  # ADR 은 이 폴더에만 저장하고 이 폴더에서만 읽는다

RECEIPT = ROOT / ".claude" / "state" / "ship-gate.json"  # ship gate complete 영수증 — Stop 훅이 읽고 지운 뒤 test → 게시

REPO = "aunai-dev/OMNIBUS-API"
BASE_BRANCH = "main"
CONTRACT_MARKER = "<!-- contract:{} -->"  # Issue·PR 본문 끝 표식 — 재실행 시 중복 생성 방지
# omnibus-github-conventions: Issue 유형 → PR 제목의 Conventional Commits 타입
COMMIT_TYPES = {"feature": "feat", "bug": "fix", "fix": "fix", "refactor": "refactor", "test": "test", "chore": "chore"}
# PR 스코프로 쓰지 않는 실행 단위 이름 (스코프는 도메인 이름을 쓴다)
DEPLOY_UNITS = {"app-service", "account-service-webflux", "worker", "seed-service", "domain-rdb", "domain-redis"}
PR_TITLE_MAX = 70

ENTRY_DOC = "CLAUDE.md"
ENTRY_SKILL = "omnibus-issue-intake"
REQUIRED_SKILLS = {"omnibus-research", "omnibus-github-conventions", "omnibus-adr-decision"}
INTERVIEW_SKILL = "omnibus-decision-interview"
ADR_WRITER = "omnibus-adr-writer"
CODE_REVIEWER = "omnibus-code-reviewer"

# omnibus-github-conventions 의 Issue 표: 유형 → (제목 접두어, 라벨, 첫 섹션 헤딩)
ISSUE_TYPES = {
    "feature": ("[Feature] ", ["⭐ feature ⭐"], "어떤 기능인가요?"),
    "bug": ("[Bug] ", ["🐛 bug 🐛", "🤔 test 🤔"], "어떤 버그인가요?"),
    "fix": ("[Fix] ", ["🔧 fix 🔧"], "어떤 부분을 수정하시나요?"),
    "refactor": ("[Refactor] ", ["♻️ refactor ♻️"], "어떤 기능을 리팩터링 하시나요?"),
    "test": ("[Test] ", ["🤔 test 🤔"], "어떤 기능을 테스트 하시나요?"),
    "chore": ("[Chore] ", ["🛠 chore 🛠"], "어떤 작업을 하나요?"),
}
MAX_NEEDS_CLARIFICATION = 3
MAX_QUESTIONS = 5

# omnibus-decision-interview 의 질문 우선순위 키
INTERVIEW_TOPICS = ("context", "incident", "why-now", "alternatives", "decision", "trade-off", "revisit",
                    "outcome", "scope", "flows", "contract-change", "criteria", "ownership")
# omnibus-issue-intake Clarify 의 점검 범위 — 8개 모두 판정해야 한다
CLARIFY_COVERAGE = ("smaller-verification", "failure-flows", "security-privacy", "client-contract",
                    "external-failure", "success-criteria", "operations", "conflicts")
COVERAGE_STATUSES = ("clear", "resolved", "na", "gap")
# 위험도 분기 — Lightweight 는 작은 bug·fix·chore 만. 나머지는 Harnessed (전체 절차)
TIERS = ("lightweight", "harnessed")
LIGHT_TYPES = {"bug", "fix", "chore"}
LIGHT_MAX_SCOPE = 3  # 영향 실행 단위 + 도메인 개수
LIGHT_BLOCKED_SCOPE = {"domain-rdb"}  # 스키마 변경은 Lightweight 로 처리하지 않는다
LIGHT_REQUIRED_SKILLS = {"omnibus-research", "omnibus-github-conventions"}
ADR_FINAL_STATUSES = ("Proposed", "Accepted")
ADR_PLAN_PATH = re.compile(r"^docs/adr/(\{ISSUE_NUMBER\}|\d+)-[a-z0-9-]+\.md$")
