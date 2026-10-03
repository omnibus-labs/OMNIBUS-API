"""근거 출처와 chain 문서를 저장소에서 확인한다."""
import re
import subprocess

from .config import ENTRY_DOC, ROOT, SKILLS

REFERENCE = re.compile(r"^(#\d+|context7:/?[\w.-]+(/[\w.-]+)*)$")
COMMIT = re.compile(r"^[0-9a-f]{7,40}$")
LINE_SUFFIX = re.compile(r":\d+(-\d+)?$")


def source_exists(source):
    """저장소 상대 경로(path 또는 path:line), Issue/PR 번호(#N), 커밋 해시, context7 문서 id 만 근거로 인정한다."""
    if REFERENCE.match(source):
        return True
    if COMMIT.match(source):
        result = subprocess.run(["git", "-C", str(ROOT), "cat-file", "-e", f"{source}^{{commit}}"],
                                capture_output=True)
        return result.returncode == 0
    path = (ROOT / LINE_SUFFIX.sub("", source)).resolve()
    return path.is_relative_to(ROOT) and path.exists()


def document_of(name):
    """chain 의 from 이 가리키는 문서 본문. CLAUDE.md 또는 스킬 이름."""
    path = ROOT / ENTRY_DOC if name == ENTRY_DOC else SKILLS / name / "SKILL.md"
    return path.read_text(encoding="utf-8") if path.is_file() else ""


def skill_exists(name):
    return (SKILLS / name / "SKILL.md").is_file()
