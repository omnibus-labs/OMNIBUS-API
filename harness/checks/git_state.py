"""완료 게이트가 비교할 현재 작업 트리 상태. 테스트에서는 GitState 를 직접 만들어 넘긴다."""
import hashlib
import subprocess
from dataclasses import dataclass

from .config import ROOT


@dataclass(frozen=True)
class GitState:
    head: str
    clean: bool  # 추적 중인 파일에 커밋 안 된 변경이 없음


def fingerprint():
    """작업 트리 내용의 지문. spotlessApply 전후 비교용 — 원래 더러운 트리에서도 '바뀐 것' 만 잡는다."""
    def git(*args):
        return subprocess.run(["git", "-C", str(ROOT), *args], capture_output=True).stdout

    return hashlib.sha256(git("diff", "HEAD") + git("status", "--porcelain")).hexdigest()


def current():
    def git(*args):
        return subprocess.run(["git", "-C", str(ROOT), *args], capture_output=True, text=True)

    head = git("rev-parse", "HEAD").stdout.strip()
    clean = git("diff", "--quiet", "HEAD").returncode == 0
    return GitState(head=head, clean=clean)
