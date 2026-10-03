"""gh · git 실행기. 테스트는 같은 모양(args → (code, stdout, stderr))의 가짜 실행기를 넘긴다."""
import subprocess
import tempfile
from pathlib import Path

from checks.config import ROOT


def run(program):
    def call(args):
        result = subprocess.run([program, *args], cwd=str(ROOT), capture_output=True, text=True,
                                encoding="utf-8", errors="replace")
        return result.returncode, result.stdout.strip(), result.stderr.strip()
    return call


gh = run("gh")
git = run("git")


class Failure(Exception):
    """원격 호출 실패. 메시지에 실패한 명령과 stderr 를 담는다."""


def check(runner, args):
    code, out, err = runner(args)
    if code != 0:
        raise Failure(f"{' '.join(args[:3])} 실패 (exit {code}): {err or out}")
    return out


def body_file(text):
    """본문은 임시 파일로 넘긴다. 호출한 쪽이 다 쓰고 지운다."""
    handle = tempfile.NamedTemporaryFile("w", suffix=".md", delete=False, encoding="utf-8")
    handle.write(text)
    handle.close()
    return Path(handle.name)
